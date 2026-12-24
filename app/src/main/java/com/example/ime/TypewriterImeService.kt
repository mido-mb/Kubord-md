package com.example.ime

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.MainActivity
import com.example.audio.HapticHelper
import com.example.audio.TypewriterSoundEngine
import com.example.data.KeyboardPreferences
import com.example.keyboard.TypewriterKeyboardView
import com.example.ui.theme.RetroTypeTheme

/**
 * Real Android System InputMethodService rendering our Jetpack Compose
 * mechanical vintage typewriter keyboard across all apps on the device.
 */
class TypewriterImeService : InputMethodService(),
    LifecycleOwner,
    ViewModelStoreOwner,
    SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateRegistryController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val viewModelStore: ViewModelStore get() = store
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry

    private lateinit var preferences: KeyboardPreferences
    private lateinit var soundEngine: TypewriterSoundEngine
    private lateinit var hapticHelper: HapticHelper
    private lateinit var clipboardManager: ClipboardManager

    private val currentWordState = mutableStateOf("")

    private val clipboardListener = ClipboardManager.OnPrimaryClipChangedListener {
        syncSystemClipboard()
    }

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        preferences = KeyboardPreferences.getInstance(this)
        soundEngine = TypewriterSoundEngine()
        hapticHelper = HapticHelper(this)
        clipboardManager = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        runCatching { clipboardManager.addPrimaryClipChangedListener(clipboardListener) }
        syncSystemClipboard()
    }

    override fun onCreateInputView(): View {
        val decorView = window?.window?.decorView
        decorView?.setViewTreeLifecycleOwner(this)
        decorView?.setViewTreeViewModelStoreOwner(this)
        decorView?.setViewTreeSavedStateRegistryOwner(this)

        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)

        return ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@TypewriterImeService)
            setViewTreeViewModelStoreOwner(this@TypewriterImeService)
            setViewTreeSavedStateRegistryOwner(this@TypewriterImeService)

            setContent {
                val settings by preferences.settings.collectAsState()
                val recentEmojis by preferences.recentEmojis.collectAsState()
                val clipboardEntries by preferences.clipboardHistory.collectAsState()
                val learnedWords by preferences.learnedWords.collectAsState()

                RetroTypeTheme(themeMode = settings.themeMode) {
                    TypewriterKeyboardView(
                        settings = settings,
                        currentWord = currentWordState.value,
                        learnedWords = learnedWords,
                        recentEmojis = recentEmojis,
                        clipboardEntries = clipboardEntries,
                        soundEngine = soundEngine,
                        hapticHelper = hapticHelper,
                        applyNavigationBarInsets = true,
                        showCollapseButton = true,
                        onCommitText = { text -> commitKeyText(text) },
                        onReplaceCurrentWord = { replacement -> replaceCurrentWord(replacement) },
                        onDeleteBackward = { deleteBackward() },
                        onEnter = { handleEnterAction() },
                        onMoveCursor = { delta -> moveCursor(delta) },
                        onSwitchLanguage = { preferences.cycleLanguage() },
                        onToggleDarkLight = { preferences.toggleDarkLightQuick() },
                        onToggleTypewriterText = { preferences.toggleTypewriterText() },
                        onOpenSettings = { openCompanionApp() },
                        onCollapse = { requestHideSelf(InputMethodManager.HIDE_NOT_ALWAYS) },
                        onEmojiRecorded = { preferences.recordEmoji(it) },
                        onTogglePinClipboard = { preferences.togglePinClipboard(it) },
                        onDeleteClipboard = { preferences.deleteClipboard(it) },
                        onClearUnpinnedClipboard = { preferences.clearUnpinnedClipboard() },
                        onRefreshClipboard = { syncSystemClipboard() },
                        onLearnWord = { preferences.learnWord(it) }
                    )
                }
            }
        }
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        syncSystemClipboard()
        updateCurrentWordFromCursor()
        if (lifecycleRegistry.currentState != Lifecycle.State.RESUMED) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        }
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        currentWordState.value = ""
    }

    override fun onDestroy() {
        runCatching { clipboardManager.removePrimaryClipChangedListener(clipboardListener) }
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        store.clear()
        super.onDestroy()
    }

    private fun commitKeyText(text: String) {
        currentInputConnection?.commitText(text, 1)
        updateCurrentWordFromCursor()
    }

    private fun replaceCurrentWord(replacement: String) {
        val ic = currentInputConnection ?: return
        val word = currentWordState.value
        if (word.isNotEmpty()) {
            ic.deleteSurroundingText(word.length, 0)
        }
        ic.commitText(replacement, 1)
        currentWordState.value = ""
    }

    private fun deleteBackward() {
        val ic = currentInputConnection ?: return
        val selected = ic.getSelectedText(0)
        if (!selected.isNullOrEmpty()) {
            ic.commitText("", 1)
        } else {
            val before = ic.getTextBeforeCursor(2, 0)
            if (before != null && before.length >= 2 && Character.isSurrogatePair(before[before.length - 2], before[before.length - 1])) {
                ic.deleteSurroundingText(2, 0)
            } else {
                ic.deleteSurroundingText(1, 0)
            }
        }
        updateCurrentWordFromCursor()
    }

    private fun handleEnterAction() {
        val ic = currentInputConnection ?: return
        val info = currentInputEditorInfo
        val actionId = info?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_UNSPECIFIED
        val multiLine = info != null && (info.inputType and EditorInfo.TYPE_TEXT_FLAG_MULTI_LINE) != 0

        if (!multiLine && actionId in setOf(
                EditorInfo.IME_ACTION_GO,
                EditorInfo.IME_ACTION_SEARCH,
                EditorInfo.IME_ACTION_SEND,
                EditorInfo.IME_ACTION_NEXT,
                EditorInfo.IME_ACTION_DONE
            )
        ) {
            ic.performEditorAction(actionId)
        } else {
            ic.commitText("\n", 1)
        }
        currentWordState.value = ""
    }

    private fun moveCursor(delta: Int) {
        val ic = currentInputConnection ?: return
        val extracted = ic.getExtractedText(android.view.inputmethod.ExtractedTextRequest(), 0) ?: return
        val target = (extracted.selectionStart + delta).coerceIn(0, extracted.text.length)
        ic.setSelection(target, target)
        updateCurrentWordFromCursor()
    }

    private fun updateCurrentWordFromCursor() {
        val before = currentInputConnection?.getTextBeforeCursor(48, 0)?.toString().orEmpty()
        val token = before.takeLastWhile { !it.isWhitespace() && it !in ".,!?;:،؛؟()[]{}\"«»" }
        currentWordState.value = token
    }

    private fun syncSystemClipboard() {
        runCatching {
            val clip = clipboardManager.primaryClip ?: return
            if (clip.itemCount > 0) {
                val text = clip.getItemAt(0).coerceToText(this)?.toString().orEmpty()
                if (text.isNotBlank()) {
                    preferences.addClipboardText(text)
                }
            }
        }
    }

    private fun openCompanionApp() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        startActivity(intent)
    }
}
