package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLocale
import com.example.data.KeyboardSettings
import com.example.data.SpacebarSwipeAction
import com.example.ui.theme.CourierPrimeFamily
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    settings: KeyboardSettings,
    onToggleEnglish: (Boolean) -> Unit,
    onToggleArabic: (Boolean) -> Unit,
    onSetAppLocale: (AppLocale) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleBell: (Boolean) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onTestBell: () -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onHapticStrengthChange: (Float) -> Unit,
    onToggleSuggestions: (Boolean) -> Unit,
    onTogglePopup: (Boolean) -> Unit,
    onToggleTypewriterText: (Boolean) -> Unit,
    onToggleAutoCap: (Boolean) -> Unit,
    onToggleDoubleSpace: (Boolean) -> Unit,
    onSetSpacebarSwipe: (SpacebarSwipeAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val isAr = settings.appLocale == AppLocale.ARABIC

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Section 1: Languages
        SectionHeader(if (isAr) "اللغات" else "Languages")
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ToggleRow(
                    title = if (isAr) "العربية" else "Arabic",
                    subtitle = if (isAr) "تخطيط ٣٣ حرفاً مع التشكيل والهمزات" else "Full 33-letter layout with harakat & hamza",
                    checked = settings.arabicEnabled,
                    onCheckedChange = onToggleArabic
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                ToggleRow(
                    title = "English (QWERTY)",
                    subtitle = if (isAr) "يدعم الأحرف الكبيرة والأحرف اللاتينية المطولة" else "Full QWERTY with Caps Lock & accents",
                    checked = settings.englishEnabled,
                    onCheckedChange = onToggleEnglish
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isAr) "لغة واجهة التطبيق" else "App UI Language",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(AppLocale.ARABIC to "العربية", AppLocale.ENGLISH to "English").forEach { (loc, label) ->
                            val selected = settings.appLocale == loc
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(
                                        1.dp,
                                        if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onSetAppLocale(loc) }
                                    .padding(horizontal = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section 2: Mechanical Sound & Haptics
        SectionHeader(if (isAr) "الصوت والاهتزاز الميكانيكي" else "Typewriter Sound & Haptics")
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ToggleRow(
                    title = if (isAr) "صوت الآلة الكاتبة الكلاسيكي" else "Mechanical Key Clack",
                    subtitle = if (isAr) "صوت نقر معدني واقعي لكل زر" else "Authentic synthesized metal key strikes",
                    checked = settings.keySoundEnabled,
                    onCheckedChange = onToggleSound
                )
                ToggleRow(
                    title = if (isAr) "جرس زر الإدخال (Ding!)" else "Carriage Return Bell",
                    subtitle = if (isAr) "رنة الجرس النحاسي عند الضغط على Enter" else "Classic brass bell chime on Enter",
                    checked = settings.carriageBellEnabled,
                    onCheckedChange = onToggleBell
                )
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isAr) "مستوى الصوت" else "Sound Volume",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "${(settings.soundVolume * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            fontFamily = CourierPrimeFamily,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Slider(
                        value = settings.soundVolume,
                        onValueChange = onVolumeChange,
                        valueRange = 0.05f..1f
                    )
                }

                Button(
                    onClick = onTestBell,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (isAr) "اختبار رنة الجرس" else "Test Carriage Bell")
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                ToggleRow(
                    title = if (isAr) "الاهتزاز عند الضغط" else "Haptic Feedback",
                    subtitle = if (isAr) "نبضة لمسية خفيفة مع كل نقرة" else "Tactile vibration impulse on keypress",
                    checked = settings.hapticEnabled,
                    onCheckedChange = onToggleHaptics
                )
                if (settings.hapticEnabled) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isAr) "قوة الاهتزاز" else "Vibration Strength",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${(settings.hapticStrength * 100).roundToInt()}%",
                                style = MaterialTheme.typography.labelLarge,
                                fontFamily = CourierPrimeFamily,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Slider(
                            value = settings.hapticStrength,
                            onValueChange = onHapticStrengthChange,
                            valueRange = 0.1f..1f
                        )
                    }
                }
            }
        }

        // Section 3: Typing Preferences
        SectionHeader(if (isAr) "الكتابة الذكية" else "Smart Typing")
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ToggleRow(
                    title = if (isAr) "شريط اقتراح الكلمات" else "Word Suggestions",
                    subtitle = if (isAr) "توقعات ذكية للعربية والإنجليزية" else "Smart bilingual predictions bar",
                    checked = settings.showSuggestions,
                    onCheckedChange = onToggleSuggestions
                )
                ToggleRow(
                    title = if (isAr) "إخفاء الدائرة عند الضغط" else "Hide Press Circle",
                    subtitle = if (isAr) "عند التفعيل تختفي الدائرة التي تظهر فوق الزر عند الضغط" else "Turn on to hide the floating circle above pressed keys",
                    checked = !settings.showKeyPopup,
                    onCheckedChange = { hide -> onTogglePopup(!hide) },
                    switchTestTag = "hide_key_popup_switch"
                )
                ToggleRow(
                    title = if (isAr) "الكتابة بزخرفة الآلة الكاتبة" else "Typewriter Stylized Text",
                    subtitle = if (isAr) "مثال: 𝙷𝚎𝚕𝚕𝚘 • مـرحـبـا (يعمل في جميع التطبيقات)" else "Example: 𝙷𝚎𝚕𝚕𝚘 • مـرحـبـا (works everywhere)",
                    checked = settings.typewriterTextEnabled,
                    onCheckedChange = onToggleTypewriterText,
                    switchTestTag = "settings_typewriter_text_switch"
                )
                ToggleRow(
                    title = if (isAr) "تكبير أول حرف بالإنجليزية" else "Auto-Capitalize",
                    subtitle = if (isAr) "تكبير تلقائي في بداية الجمل" else "Capitalize start of sentences",
                    checked = settings.autoCapitalize,
                    onCheckedChange = onToggleAutoCap
                )
                ToggleRow(
                    title = if (isAr) "نقطة عند الضغط المزدوج على المسافة" else "Double-Space Period",
                    subtitle = if (isAr) "إدراج نقطة ومسافة تلقائياً" else "Insert period on quick double space",
                    checked = settings.doubleSpacePeriod,
                    onCheckedChange = onToggleDoubleSpace
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text(
                    text = if (isAr) "السحب على زر المسافة" else "Spacebar Swipe Action",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val actions = listOf(
                        SpacebarSwipeAction.MOVE_CURSOR to if (isAr) "تحريك المؤشر" else "Move Cursor",
                        SpacebarSwipeAction.SWITCH_LANGUAGE to if (isAr) "تبديل اللغة" else "Switch Lang"
                    )
                    actions.forEach { (action, label) ->
                        val selected = settings.spacebarSwipeAction == action
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    1.dp,
                                    if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { onSetSpacebarSwipe(action) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Offline Privacy Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF0F766E).copy(alpha = 0.10f),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFF14B8A6).copy(alpha = 0.35f), RoundedCornerShape(16.dp))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = Color(0xFF0D9488),
                    modifier = Modifier.size(24.dp)
                )
                Column {
                    Text(
                        text = if (isAr) "خصوصية كاملة دون إنترنت" else "100% On-Device Privacy",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isAr) "لا يتم إرسال أي حرف أو نص أو بيانات حافظة إلى أي خادم خارجي." else "No keystrokes, dictionary words, or clipboard items ever leave your phone.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))
    }
}
