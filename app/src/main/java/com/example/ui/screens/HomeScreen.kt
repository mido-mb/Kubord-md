package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.HapticHelper
import com.example.audio.TypewriterSoundEngine
import com.example.data.AppLocale
import com.example.data.ClipboardEntry
import com.example.data.KeyboardLanguage
import com.example.data.KeyboardSettings
import com.example.ime.ImeSetupStatus
import com.example.ime.ImeStatusHelper
import com.example.keyboard.TypewriterKeyboardView
import com.example.ui.theme.CourierPrimeFamily
import com.example.ui.theme.IbmPlexArabicFamily
import com.example.ui.theme.resolveDarkTheme
import com.example.ui.viewmodel.PlaygroundState
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    settings: KeyboardSettings,
    imeStatus: ImeSetupStatus,
    playground: PlaygroundState,
    recentEmojis: List<String>,
    clipboardEntries: List<ClipboardEntry>,
    learnedWords: Map<String, Int>,
    soundEngine: TypewriterSoundEngine,
    hapticHelper: HapticHelper,
    onCommitText: (String) -> Unit,
    onReplaceCurrentWord: (String) -> Unit,
    onDeleteBackward: () -> Unit,
    onEnter: () -> Unit,
    onMoveCursor: (Int) -> Unit,
    onClearPlayground: () -> Unit,
    onCopyPlayground: () -> Boolean,
    onSwitchLanguage: () -> Unit,
    onToggleDarkLight: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleTypewriterText: () -> Unit,
    onOpenSettingsTab: () -> Unit,
    onEmojiRecorded: (String) -> Unit,
    onTogglePinClipboard: (String) -> Unit,
    onDeleteClipboard: (String) -> Unit,
    onClearUnpinnedClipboard: () -> Unit,
    onRefreshClipboard: () -> Unit,
    onLearnWord: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isAr = settings.appLocale == AppLocale.ARABIC
    val isDark = resolveDarkTheme(settings.themeMode)
    var copiedBanner by remember { mutableStateOf(false) }

    LaunchedEffect(copiedBanner) {
        if (copiedBanner) {
            delay(1600L)
            copiedBanner = false
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Scrollable top half: Setup status + Typewriter Paper test card + quick pills
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Live System Keyboard Setup Card
            SetupStatusCard(
                imeStatus = imeStatus,
                isAr = isAr,
                onEnableClick = { ImeStatusHelper.openInputMethodSettings(context) },
                onSelectClick = { ImeStatusHelper.showInputMethodPicker(context) }
            )

            // 2. Vintage Typewriter Paper Live Typing Canvas
            TypewriterPaperCard(
                playground = playground,
                activeLanguage = settings.activeLanguage,
                isAr = isAr,
                isDark = isDark,
                copiedBanner = copiedBanner,
                onCopy = {
                    if (onCopyPlayground()) copiedBanner = true
                },
                onClear = onClearPlayground
            )

            // 3. Quick Control Pills directly above the live keyboard
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickChip(
                    icon = Icons.Rounded.Language,
                    label = if (settings.activeLanguage == KeyboardLanguage.ARABIC) "العربية" else "English",
                    active = settings.activeLanguage == KeyboardLanguage.ARABIC,
                    onClick = onSwitchLanguage,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_lang_chip")
                )
                QuickChip(
                    icon = if (settings.keySoundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                    label = if (isAr) (if (settings.keySoundEnabled) "الصوت" else "مكتوم") else (if (settings.keySoundEnabled) "Sound" else "Muted"),
                    active = settings.keySoundEnabled,
                    onClick = onToggleSound,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_sound_chip")
                )
                QuickChip(
                    icon = Icons.Rounded.TextFields,
                    label = if (isAr) "زخرفة" else "Style",
                    active = settings.typewriterTextEnabled,
                    onClick = onToggleTypewriterText,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_style_chip")
                )
            }
        }

        // 4. Live Embedded Interactive Mechanical Typewriter Keyboard (always visible & ready!)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                ),
            shadowElevation = 10.dp,
            color = Color.Transparent
        ) {
            TypewriterKeyboardView(
                settings = settings,
                currentWord = playground.currentWord,
                learnedWords = learnedWords,
                recentEmojis = recentEmojis,
                clipboardEntries = clipboardEntries,
                soundEngine = soundEngine,
                hapticHelper = hapticHelper,
                applyNavigationBarInsets = false,
                showCollapseButton = false,
                onCommitText = onCommitText,
                onReplaceCurrentWord = onReplaceCurrentWord,
                onDeleteBackward = onDeleteBackward,
                onEnter = onEnter,
                onMoveCursor = onMoveCursor,
                onSwitchLanguage = onSwitchLanguage,
                onToggleDarkLight = onToggleDarkLight,
                onToggleTypewriterText = onToggleTypewriterText,
                onOpenSettings = onOpenSettingsTab,
                onEmojiRecorded = onEmojiRecorded,
                onTogglePinClipboard = onTogglePinClipboard,
                onDeleteClipboard = onDeleteClipboard,
                onClearUnpinnedClipboard = onClearUnpinnedClipboard,
                onRefreshClipboard = onRefreshClipboard,
                onLearnWord = onLearnWord
            )
        }
    }
}

@Composable
private fun SetupStatusCard(
    imeStatus: ImeSetupStatus,
    isAr: Boolean,
    onEnableClick: () -> Unit,
    onSelectClick: () -> Unit
) {
    val allReady = imeStatus.isEnabled && imeStatus.isSelected
    val containerBrush = if (allReady) {
        Brush.horizontalGradient(
            listOf(Color(0xFF0F766E).copy(alpha = 0.14f), Color(0xFF14B8A6).copy(alpha = 0.08f))
        )
    } else {
        Brush.horizontalGradient(
            listOf(
                MaterialTheme.colorScheme.surface,
                MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.7f)
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(containerBrush)
            .border(
                width = 1.dp,
                color = if (allReady) Color(0xFF14B8A6).copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(18.dp)
            )
            .padding(14.dp)
    ) {
        if (allReady) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF14B8A6).copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF0D9488),
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isAr) "RetroType مفعّل وجاهز!" else "RetroType is Active!",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isAr) "يعمل الآن في جميع تطبيقات هاتفك." else "Ready to use across all apps.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Keyboard,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (isAr) "تفعيل الكيبورد على هاتفك" else "Activate System Keyboard",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onEnableClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (imeStatus.isEnabled) Color(0xFF0D9488) else MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("enable_ime_button")
                    ) {
                        Icon(
                            imageVector = if (imeStatus.isEnabled) Icons.Rounded.CheckCircle else Icons.Rounded.Settings,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isAr) {
                                if (imeStatus.isEnabled) "١. مفعّل" else "١. تفعيل"
                            } else {
                                if (imeStatus.isEnabled) "1. Enabled" else "1. Enable"
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }

                    Button(
                        onClick = onSelectClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (imeStatus.isSelected) Color(0xFF0D9488) else MaterialTheme.colorScheme.secondary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("select_ime_button")
                    ) {
                        Icon(
                            imageVector = if (imeStatus.isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.Keyboard,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isAr) {
                                if (imeStatus.isSelected) "٢. مختار" else "٢. اختيار"
                            } else {
                                if (imeStatus.isSelected) "2. Selected" else "2. Select"
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TypewriterPaperCard(
    playground: PlaygroundState,
    activeLanguage: KeyboardLanguage,
    isAr: Boolean,
    isDark: Boolean,
    copiedBanner: Boolean,
    onCopy: () -> Unit,
    onClear: () -> Unit
) {
    val paperBg = if (isDark) Color(0xFF1A1D24) else Color(0xFFFCFCFA)
    val paperBorder = if (isDark) Color(0xFF333946) else Color(0xFFD6DADF)
    val inkColor = if (isDark) Color(0xFFF1F5F9) else Color(0xFF181B20)

    val cursorTransition = rememberInfiniteTransition(label = "cursorBlink")
    val cursorAlpha by cursorTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(520), RepeatMode.Reverse),
        label = "cursorAlpha"
    )

    val hasArabic = playground.text.any { it in '\u0600'..'\u06FF' } ||
        (playground.text.isEmpty() && activeLanguage == KeyboardLanguage.ARABIC)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = paperBg,
        shadowElevation = if (isDark) 2.dp else 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, paperBorder, RoundedCornerShape(18.dp))
    ) {
        Column(modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (copiedBanner) {
                        if (isAr) "تم النسخ للحافظة ✓" else "Copied to clipboard ✓"
                    } else {
                        if (isAr) "جرّب الكيبورد مباشرة هنا" else "Live Typewriter Preview"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (copiedBanner) Color(0xFF0D9488) else MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onCopy,
                        enabled = playground.text.isNotEmpty(),
                        modifier = Modifier.testTag("copy_playground_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = if (isAr) "نسخ" else "Copy",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onClear,
                        enabled = playground.text.isNotEmpty(),
                        modifier = Modifier.testTag("clear_playground_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = if (isAr) "مسح" else "Clear",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(2.dp))

            val displayText = if (playground.text.isEmpty()) {
                if (isAr) "اضغط على الأزرار بالأسفل لتجربة الصوت والكتابة..." else "Tap keys below to test the click & feel..."
            } else {
                buildString {
                    val c = playground.cursor.coerceIn(0, playground.text.length)
                    append(playground.text.substring(0, c))
                    append(if (cursorAlpha > 0.4f) "▎" else " ")
                    append(playground.text.substring(c))
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 8.dp)
                    .height(68.dp),
                contentAlignment = if (hasArabic) Alignment.TopEnd else Alignment.TopStart
            ) {
                Text(
                    text = displayText,
                    fontSize = if (playground.text.isEmpty()) 14.sp else 18.sp,
                    lineHeight = 25.sp,
                    fontFamily = if (hasArabic) IbmPlexArabicFamily else CourierPrimeFamily,
                    color = if (playground.text.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f) else inkColor,
                    textAlign = if (hasArabic) TextAlign.End else TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            AnimatedVisibility(visible = playground.text.isEmpty()) {
                Text(
                    text = if (isAr) "اضغط مطولاً على أي حرف لإظهار التشكيل والرموز" else "Long-press keys for accents • Swipe spacebar to move cursor",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier
                        .padding(top = 2.dp, end = 8.dp)
                        .alpha(0.9f)
                )
            }
        }
    }
}

@Composable
private fun QuickChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        tonalElevation = if (active) 2.dp else 0.dp,
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .border(
                width = 1.dp,
                color = if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}
