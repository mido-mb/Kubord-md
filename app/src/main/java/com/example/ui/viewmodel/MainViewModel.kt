package com.example.ui.viewmodel

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import com.example.audio.HapticHelper
import com.example.audio.TypewriterSoundEngine
import com.example.data.AccentStyle
import com.example.data.AppLocale
import com.example.data.ClipboardEntry
import com.example.data.KeycapStyle
import com.example.data.KeyboardLanguage
import com.example.data.KeyboardPreferences
import com.example.data.KeyboardSettings
import com.example.data.SpacebarSwipeAction
import com.example.data.ThemeMode
import com.example.ime.ImeSetupStatus
import com.example.ime.ImeStatusHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PlaygroundState(
    val text: String = "",
    val cursor: Int = 0
) {
    val currentWord: String
        get() {
            val safeCursor = cursor.coerceIn(0, text.length)
            return text.substring(0, safeCursor)
                .takeLastWhile { !it.isWhitespace() && it !in ".,!?;:،؛؟()[]{}\"«»" }
        }
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = KeyboardPreferences.getInstance(application)
    val soundEngine = TypewriterSoundEngine()
    val hapticHelper = HapticHelper(application)

    val settings: StateFlow<KeyboardSettings> = prefs.settings
    val recentEmojis: StateFlow<List<String>> = prefs.recentEmojis
    val clipboardHistory: StateFlow<List<ClipboardEntry>> = prefs.clipboardHistory
    val learnedWords: StateFlow<Map<String, Int>> = prefs.learnedWords

    private val _imeStatus = MutableStateFlow(ImeStatusHelper.checkStatus(application))
    val imeStatus: StateFlow<ImeSetupStatus> = _imeStatus.asStateFlow()

    private val _playground = MutableStateFlow(PlaygroundState())
    val playground: StateFlow<PlaygroundState> = _playground.asStateFlow()

    init {
        refreshClipboardFromSystem()
    }

    fun refreshImeStatus() {
        _imeStatus.value = ImeStatusHelper.checkStatus(getApplication())
    }

    fun refreshClipboardFromSystem() {
        val cm = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            ?: return
        runCatching {
            val clip = cm.primaryClip ?: return
            if (clip.itemCount > 0) {
                val text = clip.getItemAt(0).coerceToText(getApplication())?.toString().orEmpty()
                if (text.isNotBlank()) prefs.addClipboardText(text)
            }
        }
    }

    fun commitPlaygroundText(inserted: String) {
        val cur = _playground.value
        val pos = cur.cursor.coerceIn(0, cur.text.length)
        val updated = cur.text.substring(0, pos) + inserted + cur.text.substring(pos)
        _playground.value = PlaygroundState(text = updated, cursor = pos + inserted.length)
    }

    fun replacePlaygroundCurrentWord(replacement: String) {
        val cur = _playground.value
        val pos = cur.cursor.coerceIn(0, cur.text.length)
        val word = cur.currentWord
        val start = (pos - word.length).coerceAtLeast(0)
        val updated = cur.text.substring(0, start) + replacement + cur.text.substring(pos)
        _playground.value = PlaygroundState(text = updated, cursor = start + replacement.length)
    }

    fun deletePlaygroundBackward() {
        val cur = _playground.value
        val pos = cur.cursor.coerceIn(0, cur.text.length)
        if (pos <= 0) return
        val deleteCount = if (pos >= 2 && Character.isSurrogatePair(cur.text[pos - 2], cur.text[pos - 1])) 2 else 1
        val updated = cur.text.substring(0, pos - deleteCount) + cur.text.substring(pos)
        _playground.value = PlaygroundState(text = updated, cursor = pos - deleteCount)
    }

    fun movePlaygroundCursor(delta: Int) {
        val cur = _playground.value
        val next = (cur.cursor + delta).coerceIn(0, cur.text.length)
        _playground.value = cur.copy(cursor = next)
    }

    fun clearPlayground() {
        _playground.value = PlaygroundState()
    }

    fun copyPlaygroundToClipboard(): Boolean {
        val text = _playground.value.text
        if (text.isBlank()) return false
        val cm = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            ?: return false
        cm.setPrimaryClip(ClipData.newPlainText("RetroType", text))
        prefs.addClipboardText(text)
        return true
    }

    fun toggleDarkLightQuick() = prefs.toggleDarkLightQuick()
    fun cycleLanguage() = prefs.cycleLanguage()
    fun setThemeMode(mode: ThemeMode) = prefs.updateSettings { it.copy(themeMode = mode) }
    fun setAccentStyle(style: AccentStyle) = prefs.updateSettings { it.copy(accentStyle = style) }
    fun setKeycapStyle(style: KeycapStyle) = prefs.updateSettings { it.copy(keycapStyle = style) }
    fun setActiveLanguage(lang: KeyboardLanguage) = prefs.updateSettings { it.copy(activeLanguage = lang) }
    fun setAppLocale(locale: AppLocale) = prefs.updateSettings { it.copy(appLocale = locale) }
    fun setShowLevers(show: Boolean) = prefs.updateSettings { it.copy(showMechanicalLevers = show) }
    fun setShowNumberRow(show: Boolean) = prefs.updateSettings { it.copy(showNumberRow = show) }
    fun setShowSuggestions(show: Boolean) = prefs.updateSettings { it.copy(showSuggestions = show) }
    fun setShowKeyPopup(show: Boolean) = prefs.updateSettings { it.copy(showKeyPopup = show) }
    fun setKeySoundEnabled(enabled: Boolean) = prefs.updateSettings { it.copy(keySoundEnabled = enabled) }
    fun setCarriageBellEnabled(enabled: Boolean) = prefs.updateSettings { it.copy(carriageBellEnabled = enabled) }
    fun setSoundVolume(vol: Float) = prefs.updateSettings { it.copy(soundVolume = vol.coerceIn(0f, 1f)) }
    fun setHapticEnabled(enabled: Boolean) = prefs.updateSettings { it.copy(hapticEnabled = enabled) }
    fun setHapticStrength(strength: Float) = prefs.updateSettings { it.copy(hapticStrength = strength.coerceIn(0.1f, 1f)) }
    fun setAutoCapitalize(enabled: Boolean) = prefs.updateSettings { it.copy(autoCapitalize = enabled) }
    fun setDoubleSpacePeriod(enabled: Boolean) = prefs.updateSettings { it.copy(doubleSpacePeriod = enabled) }
    fun setSpacebarSwipeAction(action: SpacebarSwipeAction) = prefs.updateSettings { it.copy(spacebarSwipeAction = action) }
    fun setKeyboardHeightScale(scale: Float) = prefs.updateSettings { it.copy(keyboardHeightScale = scale.coerceIn(0.85f, 1.25f)) }
    fun setTypewriterTextEnabled(enabled: Boolean) = prefs.updateSettings { it.copy(typewriterTextEnabled = enabled) }
    fun toggleTypewriterText() = prefs.toggleTypewriterText()

    fun setEnglishEnabled(enabled: Boolean) = prefs.updateSettings { current ->
        if (!enabled && !current.arabicEnabled) current
        else current.copy(
            englishEnabled = enabled,
            activeLanguage = if (!enabled && current.activeLanguage == KeyboardLanguage.ENGLISH) KeyboardLanguage.ARABIC else current.activeLanguage
        )
    }

    fun setArabicEnabled(enabled: Boolean) = prefs.updateSettings { current ->
        if (!enabled && !current.englishEnabled) current
        else current.copy(
            arabicEnabled = enabled,
            activeLanguage = if (!enabled && current.activeLanguage == KeyboardLanguage.ARABIC) KeyboardLanguage.ENGLISH else current.activeLanguage
        )
    }

    fun recordEmoji(emoji: String) = prefs.recordEmoji(emoji)
    fun togglePinClipboard(id: String) = prefs.togglePinClipboard(id)
    fun deleteClipboard(id: String) = prefs.deleteClipboard(id)
    fun clearUnpinnedClipboard() = prefs.clearUnpinnedClipboard()
    fun learnWord(word: String) = prefs.learnWord(word)

    fun testCarriageBell() {
        soundEngine.playEnter(settings.value.soundVolume.coerceAtLeast(0.45f), true)
    }
}
