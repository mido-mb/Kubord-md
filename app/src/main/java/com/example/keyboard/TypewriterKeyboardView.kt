package com.example.keyboard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.example.audio.HapticHelper
import com.example.audio.TypewriterSoundEngine
import com.example.data.ClipboardEntry
import com.example.data.KeyboardLanguage
import com.example.data.KeyboardLayer
import com.example.data.KeyboardLayouts
import com.example.data.KeyboardPanel
import com.example.data.KeyboardSettings
import com.example.data.ShiftState
import com.example.data.SpacebarSwipeAction
import com.example.data.TypewriterTextStyler
import com.example.data.WordSuggestionEngine
import com.example.ui.theme.CourierPrimeFamily
import com.example.ui.theme.IbmPlexArabicFamily
import com.example.ui.theme.TypewriterKeyboardPalette
import com.example.ui.theme.resolveDarkTheme
import com.example.ui.theme.typewriterPalette

/**
 * Self-contained tactile Mechanical Vintage Typewriter Keyboard shared identically between
 * the Android system InputMethodService and the companion app's live interactive studio.
 */
@Composable
fun TypewriterKeyboardView(
    settings: KeyboardSettings,
    currentWord: String,
    learnedWords: Map<String, Int>,
    recentEmojis: List<String>,
    clipboardEntries: List<ClipboardEntry>,
    soundEngine: TypewriterSoundEngine,
    hapticHelper: HapticHelper,
    applyNavigationBarInsets: Boolean,
    showCollapseButton: Boolean = true,
    onCommitText: (String) -> Unit,
    onReplaceCurrentWord: (String) -> Unit,
    onDeleteBackward: () -> Unit,
    onEnter: () -> Unit,
    onMoveCursor: (Int) -> Unit,
    onSwitchLanguage: () -> Unit,
    onToggleDarkLight: () -> Unit,
    onToggleTypewriterText: () -> Unit = {},
    onOpenSettings: () -> Unit,
    onCollapse: () -> Unit = {},
    onEmojiRecorded: (String) -> Unit,
    onTogglePinClipboard: (String) -> Unit,
    onDeleteClipboard: (String) -> Unit,
    onClearUnpinnedClipboard: () -> Unit,
    onRefreshClipboard: () -> Unit = {},
    onLearnWord: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isDark = resolveDarkTheme(settings.themeMode)
    val palette = remember(isDark, settings.accentStyle) {
        typewriterPalette(isDark, settings.accentStyle)
    }

    val language = settings.activeLanguage
    var layer by remember(language) { mutableStateOf(KeyboardLayer.LETTERS) }
    var panel by remember { mutableStateOf(KeyboardPanel.KEYS) }
    var shiftState by remember { mutableStateOf(if (settings.autoCapitalize) ShiftState.SHIFTED else ShiftState.OFF) }
    var pressedLeverKey by remember { mutableStateOf<String?>(null) }
    var lastSpaceMs by remember { mutableLongStateOf(0L) }

    val suggestions = remember(currentWord, language, learnedWords) {
        WordSuggestionEngine.suggest(currentWord, language, learnedWords)
    }

    val keyboardBodyHeight = (224.dp * settings.keyboardHeightScale) + if (settings.showNumberRow) 38.dp else 0.dp

    fun triggerClickFeedback(isSpace: Boolean = false, isBackspace: Boolean = false, isEnter: Boolean = false) {
        if (settings.hapticEnabled) {
            hapticHelper.tick(settings.hapticStrength, heavy = isSpace || isEnter)
        }
        if (settings.keySoundEnabled) {
            when {
                isEnter -> soundEngine.playEnter(settings.soundVolume, settings.carriageBellEnabled)
                isBackspace -> soundEngine.playBackspace(settings.soundVolume)
                isSpace -> soundEngine.playSpacebar(settings.soundVolume)
                else -> soundEngine.playKeyClick(settings.soundVolume)
            }
        }
    }

    fun emitChar(raw: String) {
        triggerClickFeedback()
        val base = if (language == KeyboardLanguage.ENGLISH && layer == KeyboardLayer.LETTERS && shiftState != ShiftState.OFF) {
            raw.uppercase()
        } else {
            raw
        }
        val text = if (settings.typewriterTextEnabled) {
            TypewriterTextStyler.styleCharacter(
                raw = base,
                prevChar = currentWord.lastOrNull(),
                language = language
            )
        } else {
            base
        }
        onCommitText(text)
        if (shiftState == ShiftState.SHIFTED && layer == KeyboardLayer.LETTERS) {
            shiftState = ShiftState.OFF
        }
    }

    // Physical key matrix always uses LTR so Arabic keys and Red Backspace remain in canonical positions
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .background(palette.utilityBarBackground)
                .then(if (applyNavigationBarInsets) Modifier.navigationBarsPadding() else Modifier)
        ) {
            // 1. Top Suggestion & Action Strip
            TypewriterToolbar(
                palette = palette,
                language = language,
                showSuggestions = settings.showSuggestions,
                suggestions = suggestions,
                activePanel = panel,
                typewriterTextEnabled = settings.typewriterTextEnabled,
                onSuggestionClick = { chosen ->
                    triggerClickFeedback()
                    onLearnWord(chosen)
                    val out = if (settings.typewriterTextEnabled) {
                        TypewriterTextStyler.styleText(chosen)
                    } else {
                        chosen
                    }
                    onReplaceCurrentWord("$out ")
                    if (language == KeyboardLanguage.ENGLISH && settings.autoCapitalize) {
                        shiftState = ShiftState.OFF
                    }
                },
                onToggleTypewriterText = {
                    triggerClickFeedback()
                    onToggleTypewriterText()
                },
                onClipboardClick = {
                    triggerClickFeedback()
                    if (panel != KeyboardPanel.CLIPBOARD) {
                        onRefreshClipboard()
                        panel = KeyboardPanel.CLIPBOARD
                    } else {
                        panel = KeyboardPanel.KEYS
                    }
                }
            )

            HorizontalDivider(thickness = 0.8.dp, color = palette.toolbarDivider)

            // 2. Main Keyboard Chassis (Keys / Emoji / Clipboard)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(keyboardBodyHeight)
            ) {
                AnimatedContent(
                    targetState = panel,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "keyboardPanelTransition"
                ) { activePanel ->
                    when (activePanel) {
                        KeyboardPanel.KEYS -> {
                            MechanicalKeysGrid(
                                language = language,
                                layer = layer,
                                shiftState = shiftState,
                                settings = settings,
                                palette = palette,
                                pressedLeverKey = pressedLeverKey,
                                onPressedLeverChanged = { pressedLeverKey = it },
                                onKeyEmit = ::emitChar,
                                onShiftTap = {
                                    triggerClickFeedback()
                                    if (language == KeyboardLanguage.ARABIC && layer == KeyboardLayer.LETTERS) {
                                        layer = KeyboardLayer.ARABIC_EXTRA
                                    } else if (layer == KeyboardLayer.ARABIC_EXTRA) {
                                        layer = KeyboardLayer.LETTERS
                                    } else if (layer == KeyboardLayer.SYMBOLS_1) {
                                        layer = KeyboardLayer.SYMBOLS_2
                                    } else if (layer == KeyboardLayer.SYMBOLS_2) {
                                        layer = KeyboardLayer.SYMBOLS_1
                                    } else {
                                        shiftState = when (shiftState) {
                                            ShiftState.OFF -> ShiftState.SHIFTED
                                            ShiftState.SHIFTED -> ShiftState.OFF
                                            ShiftState.CAPS_LOCK -> ShiftState.OFF
                                        }
                                    }
                                },
                                onShiftDoubleTap = {
                                    if (language == KeyboardLanguage.ENGLISH && layer == KeyboardLayer.LETTERS) {
                                        triggerClickFeedback()
                                        shiftState = ShiftState.CAPS_LOCK
                                    }
                                },
                                onBackspace = {
                                    triggerClickFeedback(isBackspace = true)
                                    onDeleteBackward()
                                },
                                onToggleNumbers = {
                                    triggerClickFeedback()
                                    layer = if (layer == KeyboardLayer.LETTERS || layer == KeyboardLayer.ARABIC_EXTRA) {
                                        KeyboardLayer.SYMBOLS_1
                                    } else {
                                        KeyboardLayer.LETTERS
                                    }
                                },
                                onOpenEmoji = {
                                    triggerClickFeedback()
                                    panel = KeyboardPanel.EMOJI
                                },
                                onSpace = {
                                    triggerClickFeedback(isSpace = true)
                                    val now = System.currentTimeMillis()
                                    if (currentWord.isNotBlank()) {
                                        onLearnWord(currentWord)
                                    }
                                    if (settings.doubleSpacePeriod && (now - lastSpaceMs) in 100L..420L && currentWord.isEmpty()) {
                                        onDeleteBackward()
                                        onCommitText(if (language == KeyboardLanguage.ARABIC) ". " else ". ")
                                        if (language == KeyboardLanguage.ENGLISH && settings.autoCapitalize) {
                                            shiftState = ShiftState.SHIFTED
                                        }
                                        lastSpaceMs = 0L
                                    } else {
                                        onCommitText(" ")
                                        lastSpaceMs = now
                                    }
                                },
                                onSpaceSwipe = { dir ->
                                    if (settings.spacebarSwipeAction == SpacebarSwipeAction.SWITCH_LANGUAGE) {
                                        triggerClickFeedback()
                                        onSwitchLanguage()
                                    } else {
                                        onMoveCursor(dir)
                                    }
                                },
                                onEnter = {
                                    triggerClickFeedback(isEnter = true)
                                    if (currentWord.isNotBlank()) {
                                        onLearnWord(currentWord)
                                    }
                                    onEnter()
                                    if (language == KeyboardLanguage.ENGLISH && settings.autoCapitalize) {
                                        shiftState = ShiftState.SHIFTED
                                    }
                                }
                            )
                        }

                        KeyboardPanel.EMOJI -> {
                            EmojiPanel(
                                recentEmojis = recentEmojis,
                                language = language,
                                palette = palette,
                                keycapStyle = settings.keycapStyle,
                                showMechanicalLevers = settings.showMechanicalLevers,
                                onEmojiSelected = { emoji ->
                                    triggerClickFeedback()
                                    onEmojiRecorded(emoji)
                                    onCommitText(emoji)
                                },
                                onBackspace = {
                                    triggerClickFeedback(isBackspace = true)
                                    onDeleteBackward()
                                },
                                onBackToKeys = {
                                    triggerClickFeedback()
                                    panel = KeyboardPanel.KEYS
                                }
                            )
                        }

                        KeyboardPanel.CLIPBOARD -> {
                            ClipboardPanel(
                                entries = clipboardEntries,
                                language = language,
                                palette = palette,
                                onPaste = { text ->
                                    triggerClickFeedback()
                                    onCommitText(text)
                                    panel = KeyboardPanel.KEYS
                                },
                                onTogglePin = onTogglePinClipboard,
                                onDelete = onDeleteClipboard,
                                onClearUnpinned = onClearUnpinnedClipboard,
                                onBackToKeys = {
                                    triggerClickFeedback()
                                    panel = KeyboardPanel.KEYS
                                }
                            )
                        }
                    }
                }
            }

            // 3. Bottom Utility Strip (collapse arrow + language badge + globe icon)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .background(palette.utilityBarBackground)
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp, 40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(enabled = showCollapseButton) {
                            triggerClickFeedback()
                            onCollapse()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (showCollapseButton) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Hide keyboard",
                            tint = palette.utilityIcon,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                // Subtle language indicator pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            triggerClickFeedback()
                            onSwitchLanguage()
                        }
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (language == KeyboardLanguage.ARABIC) "العربية • EN" else "EN • العربية",
                        fontSize = 11.sp,
                        fontFamily = IbmPlexArabicFamily,
                        fontWeight = FontWeight.Medium,
                        color = palette.keySubLabel
                    )
                }

                Box(
                    modifier = Modifier
                        .size(48.dp, 40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            triggerClickFeedback()
                            onSwitchLanguage()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Language,
                        contentDescription = "Switch language",
                        tint = palette.utilityIcon,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TypewriterToolbar(
    palette: TypewriterKeyboardPalette,
    language: KeyboardLanguage,
    showSuggestions: Boolean,
    suggestions: List<String>,
    activePanel: KeyboardPanel,
    typewriterTextEnabled: Boolean,
    onSuggestionClick: (String) -> Unit,
    onToggleTypewriterText: () -> Unit,
    onClipboardClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .background(palette.toolbarBackground)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Center 3 word suggestions
        if (showSuggestions) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                suggestions.forEachIndexed { idx, word ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSuggestionClick(word) }
                            .padding(horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (typewriterTextEnabled) TypewriterTextStyler.styleText(word) else word,
                            fontSize = 14.sp,
                            fontFamily = if (word.any { it in '\u0600'..'\u06FF' } || language == KeyboardLanguage.ARABIC) {
                                IbmPlexArabicFamily
                            } else {
                                CourierPrimeFamily
                            },
                            fontWeight = if (idx == 0) FontWeight.Bold else FontWeight.Medium,
                            color = if (idx == 0) palette.suggestionPrimaryText else palette.suggestionText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }

        // Stylized Typewriter Unicode Font quick toggle (𝚃)
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (typewriterTextEnabled) palette.accentSubtle else Color.Transparent)
                .clickable(onClick = onToggleTypewriterText),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "𝚃",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = if (typewriterTextEnabled) palette.accent else palette.toolbarIcon
            )
        }

        // Clipboard button
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (activePanel == KeyboardPanel.CLIPBOARD) palette.accentSubtle else Color.Transparent)
                .clickable(onClick = onClipboardClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.ContentPaste,
                contentDescription = "Clipboard",
                tint = if (activePanel == KeyboardPanel.CLIPBOARD) palette.accent else palette.toolbarIcon,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun MechanicalKeysGrid(
    language: KeyboardLanguage,
    layer: KeyboardLayer,
    shiftState: ShiftState,
    settings: KeyboardSettings,
    palette: TypewriterKeyboardPalette,
    pressedLeverKey: String?,
    onPressedLeverChanged: (String?) -> Unit,
    onKeyEmit: (String) -> Unit,
    onShiftTap: () -> Unit,
    onShiftDoubleTap: () -> Unit,
    onBackspace: () -> Unit,
    onToggleNumbers: () -> Unit,
    onOpenEmoji: () -> Unit,
    onSpace: () -> Unit,
    onSpaceSwipe: (Int) -> Unit,
    onEnter: () -> Unit
) {
    val row1 = when (layer) {
        KeyboardLayer.LETTERS -> if (language == KeyboardLanguage.ARABIC) KeyboardLayouts.arabicRow1 else KeyboardLayouts.englishRow1
        KeyboardLayer.SYMBOLS_1 -> KeyboardLayouts.symbols1Row1
        KeyboardLayer.SYMBOLS_2 -> KeyboardLayouts.symbols2Row1
        KeyboardLayer.ARABIC_EXTRA -> KeyboardLayouts.arabicExtraRow1
    }
    val row2 = when (layer) {
        KeyboardLayer.LETTERS -> if (language == KeyboardLanguage.ARABIC) KeyboardLayouts.arabicRow2 else KeyboardLayouts.englishRow2
        KeyboardLayer.SYMBOLS_1 -> if (language == KeyboardLanguage.ARABIC) KeyboardLayouts.symbols1Row2Ar else KeyboardLayouts.symbols1Row2En
        KeyboardLayer.SYMBOLS_2 -> KeyboardLayouts.symbols2Row2
        KeyboardLayer.ARABIC_EXTRA -> KeyboardLayouts.arabicExtraRow2
    }
    val row3 = when (layer) {
        KeyboardLayer.LETTERS -> if (language == KeyboardLanguage.ARABIC) KeyboardLayouts.arabicRow3 else KeyboardLayouts.englishRow3
        KeyboardLayer.SYMBOLS_1 -> if (language == KeyboardLanguage.ARABIC) KeyboardLayouts.symbols1Row3Ar else KeyboardLayouts.symbols1Row3En
        KeyboardLayer.SYMBOLS_2 -> KeyboardLayouts.symbols2Row3
        KeyboardLayer.ARABIC_EXTRA -> KeyboardLayouts.arabicExtraRow3
    }

    val isArabicLetterMode = language == KeyboardLanguage.ARABIC && layer == KeyboardLayer.LETTERS
    val isShiftedEn = language == KeyboardLanguage.ENGLISH && layer == KeyboardLayer.LETTERS && shiftState != ShiftState.OFF
    val showNumberRow = settings.showNumberRow && layer == KeyboardLayer.LETTERS

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val availableWidth = maxWidth
        val horizontalPadding = 4.dp
        val innerWidth = availableWidth - (horizontalPadding * 2)
        val totalRows = if (showNumberRow) 5 else 4
        val rowHeight = (maxHeight - 8.dp) / totalRows

        val row1Cell = innerWidth / row1.size
        val row1Diameter = min(row1Cell - 2.dp, rowHeight - 5.dp)

        val row2Cell = innerWidth / (row2.size + if (row2.size <= 9) 0.7f else 0f)
        val row2Diameter = min(row2Cell - 2.dp, rowHeight - 5.dp)

        val row3MaxSlots = row3.size + 2.3f
        val row3Diameter = min((innerWidth / row3MaxSlots) - 1.5.dp, rowHeight - 5.dp)
        val actionKeyDiameter = min(38.dp, rowHeight - 6.dp)
        val bkspWidth = if (isArabicLetterMode) 44.dp else 54.dp

        // 1. Background curved steel mechanical lever arms
        if (settings.showMechanicalLevers) {
            MechanicalLeversCanvas(
                palette = palette,
                row1Count = row1.size,
                row2Count = row2.size,
                row3Count = row3.size,
                hasNumberRow = showNumberRow,
                isArabicLetterMode = isArabicLetterMode,
                pressedLeverKey = pressedLeverKey,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(palette.chassisTop)
            )
        }

        // 2. Interactive Keycap Matrix
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = horizontalPadding, vertical = 4.dp),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            // Optional Number Row
            if (showNumberRow) {
                val nums = if (language == KeyboardLanguage.ARABIC) KeyboardLayouts.numberRowArabic else KeyboardLayouts.numberRowEnglish
                val numDia = min((innerWidth / nums.size) - 3.dp, rowHeight - 6.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(rowHeight),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    nums.forEach { digit ->
                        CircularTypewriterKey(
                            label = digit,
                            language = language,
                            palette = palette,
                            keycapStyle = settings.keycapStyle,
                            diameter = numDia,
                            fontSize = 14.sp,
                            showPopup = settings.showKeyPopup,
                            variants = KeyboardLayouts.getVariants(digit, false),
                            onClick = { onKeyEmit(digit) },
                            onVariantSelected = onKeyEmit,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }

            // Row 1
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(rowHeight),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                row1.forEachIndexed { idx, raw ->
                    val display = if (isShiftedEn) raw.uppercase() else raw
                    val fontSize = when {
                        row1.size >= 12 -> 15.sp
                        language == KeyboardLanguage.ARABIC -> 16.5.sp
                        else -> 17.5.sp
                    }
                    val hint = if (layer == KeyboardLayer.LETTERS && !settings.showNumberRow && row1.size <= 11) {
                        KeyboardLayouts.primaryHintForKey(raw, language)
                    } else null
                    CircularTypewriterKey(
                        label = display,
                        language = language,
                        palette = palette,
                        keycapStyle = settings.keycapStyle,
                        diameter = row1Diameter,
                        fontSize = fontSize,
                        showPopup = settings.showKeyPopup,
                        hintLabel = hint,
                        variants = KeyboardLayouts.getVariants(raw, isShiftedEn),
                        onPressChanged = { pressed -> onPressedLeverChanged(if (pressed) "r1_$idx" else null) },
                        onClick = { onKeyEmit(raw) },
                        onVariantSelected = onKeyEmit,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }

            // Row 2
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(rowHeight)
                    .padding(horizontal = if (row2.size <= 9) 14.dp else 2.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                row2.forEachIndexed { idx, raw ->
                    val display = if (isShiftedEn) raw.uppercase() else raw
                    val fontSize = when {
                        row2.size >= 11 -> 15.5.sp
                        language == KeyboardLanguage.ARABIC -> 16.5.sp
                        else -> 17.5.sp
                    }
                    CircularTypewriterKey(
                        label = display,
                        language = language,
                        palette = palette,
                        keycapStyle = settings.keycapStyle,
                        diameter = row2Diameter,
                        fontSize = fontSize,
                        showPopup = settings.showKeyPopup,
                        variants = KeyboardLayouts.getVariants(raw, isShiftedEn),
                        onPressChanged = { pressed -> onPressedLeverChanged(if (pressed) "r2_$idx" else null) },
                        onClick = { onKeyEmit(raw) },
                        onVariantSelected = onKeyEmit,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }

            // Row 3 (Shift/Tashkeel toggle + letters + Iconic Red Backspace)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(rowHeight),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val shiftDia = if (isArabicLetterMode) min(31.dp, row3Diameter) else actionKeyDiameter
                CircularShiftKey(
                    shiftState = shiftState,
                    isArabicExtraToggle = language == KeyboardLanguage.ARABIC &&
                        (layer == KeyboardLayer.LETTERS || layer == KeyboardLayer.ARABIC_EXTRA),
                    arabicExtraActive = layer == KeyboardLayer.ARABIC_EXTRA,
                    palette = palette,
                    diameter = shiftDia,
                    onClick = onShiftTap,
                    onDoubleTap = onShiftDoubleTap,
                    modifier = Modifier
                        .width(if (isArabicLetterMode) 33.dp else 44.dp)
                        .fillMaxHeight()
                )

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    row3.forEachIndexed { idx, raw ->
                        val display = if (isShiftedEn) raw.uppercase() else raw
                        val fontSize = when {
                            row3.size >= 10 -> 15.sp
                            language == KeyboardLanguage.ARABIC -> 16.5.sp
                            else -> 17.5.sp
                        }
                        CircularTypewriterKey(
                            label = display,
                            language = language,
                            palette = palette,
                            keycapStyle = settings.keycapStyle,
                            diameter = row3Diameter,
                            fontSize = fontSize,
                            showPopup = settings.showKeyPopup,
                            variants = KeyboardLayouts.getVariants(raw, isShiftedEn),
                            onPressChanged = { pressed -> onPressedLeverChanged(if (pressed) "r3_$idx" else null) },
                            onClick = { onKeyEmit(raw) },
                            onVariantSelected = onKeyEmit,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }

                BackspacePillKey(
                    palette = palette,
                    height = if (isArabicLetterMode) min(31.dp, rowHeight - 8.dp) else min(34.dp, rowHeight - 8.dp),
                    width = bkspWidth,
                    onDelete = onBackspace,
                    modifier = Modifier
                        .width(bkspWidth + 4.dp)
                        .fillMaxHeight()
                )
            }

            // Bottom Action Row: 123 | Emoji | Spacebar Pill | Dot/Arabic Comma | Return Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(rowHeight)
                    .padding(horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val pillHeight = min(38.dp, rowHeight - 6.dp)
                val symLabel = if (layer == KeyboardLayer.SYMBOLS_1 || layer == KeyboardLayer.SYMBOLS_2) {
                    if (language == KeyboardLanguage.ARABIC) "أبج" else "ABC"
                } else {
                    "123"
                }

                CircularUtilityKey(
                    label = symLabel,
                    palette = palette,
                    diameter = actionKeyDiameter,
                    fontSize = if (symLabel == "123") 11.sp else 10.5.sp,
                    onClick = onToggleNumbers,
                    modifier = Modifier
                        .width(actionKeyDiameter + 2.dp)
                        .fillMaxHeight()
                )

                CircularUtilityKey(
                    isEmojiIcon = true,
                    palette = palette,
                    diameter = actionKeyDiameter,
                    onClick = onOpenEmoji,
                    modifier = Modifier
                        .width(actionKeyDiameter + 2.dp)
                        .fillMaxHeight()
                )

                SpacebarPillKey(
                    language = language,
                    palette = palette,
                    height = pillHeight,
                    onSpace = onSpace,
                    onSwipeLeftOrRight = onSpaceSwipe,
                    modifier = Modifier
                        .weight(1f)
                        .height(pillHeight)
                )

                val punctKey = if (language == KeyboardLanguage.ARABIC) "،" else "."
                CircularTypewriterKey(
                    label = punctKey,
                    language = language,
                    palette = palette,
                    keycapStyle = settings.keycapStyle,
                    diameter = actionKeyDiameter,
                    fontSize = 19.sp,
                    showPopup = settings.showKeyPopup,
                    variants = KeyboardLayouts.getVariants(punctKey, false),
                    onClick = { onKeyEmit(punctKey) },
                    onVariantSelected = onKeyEmit,
                    modifier = Modifier
                        .width(actionKeyDiameter + 2.dp)
                        .fillMaxHeight()
                )

                EnterPillKey(
                    palette = palette,
                    height = pillHeight,
                    onClick = onEnter,
                    modifier = Modifier
                        .width(66.dp)
                        .height(pillHeight)
                )
            }
        }
    }
}
