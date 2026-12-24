package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AccentStyle
import com.example.data.AppLocale
import com.example.data.KeycapStyle
import com.example.data.KeyboardSettings
import com.example.data.ThemeMode
import com.example.ui.theme.CourierPrimeFamily
import com.example.ui.theme.typewriterPalette
import kotlin.math.roundToInt

@Composable
fun ThemeStudioScreen(
    settings: KeyboardSettings,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSelectAccentStyle: (AccentStyle) -> Unit,
    onSelectKeycapStyle: (KeycapStyle) -> Unit,
    onToggleLevers: (Boolean) -> Unit,
    onToggleNumberRow: (Boolean) -> Unit,
    onTogglePopup: (Boolean) -> Unit,
    onToggleTypewriterText: (Boolean) -> Unit,
    onHeightScaleChange: (Float) -> Unit,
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
        // Section 1: Automatic System Appearance Info
        SectionHeader(if (isAr) "الوضع والمظهر" else "Appearance Mode")
        val isDarkNow = com.example.ui.theme.resolveDarkTheme(settings.themeMode)
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BrightnessAuto,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isAr) "يتبع وضع الهاتف تلقائياً" else "Follows Phone Theme Automatically",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isAr) {
                            if (isDarkNow) "الوضع الحالي: داكن فحمي (حسب إعدادات هاتفك)" else "الوضع الحالي: فاتح فضي (حسب إعدادات هاتفك)"
                        } else {
                            if (isDarkNow) "Currently Obsidian Dark (matching your phone)" else "Currently Silver Light (matching your phone)"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Section 2: Iconic Backspace Accent Color
        SectionHeader(if (isAr) "لون زر الحذف والتمييز" else "Backspace & Accent Finish")
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                val options = listOf(
                    Triple(AccentStyle.CRIMSON, if (isAr) "أحمر" else "Crimson", Color(0xFFE53935)),
                    Triple(AccentStyle.BRASS, if (isAr) "نحاسي" else "Brass", Color(0xFFC8922E)),
                    Triple(AccentStyle.COBALT, if (isAr) "أزرق" else "Cobalt", Color(0xFF2563EB)),
                    Triple(AccentStyle.EMERALD, if (isAr) "زمردي" else "Emerald", Color(0xFF0D9488))
                )
                options.forEach { (style, label, color) ->
                    val selected = settings.accentStyle == style
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectAccentStyle(style) }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.onSurface else Color.White.copy(alpha = 0.4f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Section 3: Keycap Rim Style
        SectionHeader(if (isAr) "شكل الأزرار الدائرية" else "Keycap Rim Style")
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val styles = listOf(
                    KeycapStyle.CLASSIC_CONCAVE to if (isAr) "كلاسيكي" else "Classic",
                    KeycapStyle.BOLD_RIM to if (isAr) "إطار بارز" else "Bold Rim",
                    KeycapStyle.FLAT_MODERN to if (isAr) "عصري" else "Modern"
                )
                styles.forEach { (style, label) ->
                    val selected = settings.keycapStyle == style
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                            .border(
                                width = 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { onSelectKeycapStyle(style) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Section 4: Mechanical Details & Height
        SectionHeader(if (isAr) "التفاصيل الميكانيكية والحجم" else "Mechanical Details & Size")
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ToggleRow(
                    title = if (isAr) "إظهار أذرع الآلة الكاتبة المعدنية" else "Mechanical Steel Levers",
                    subtitle = if (isAr) "عرض القضبان المعدنية المنحنية خلف الأزرار" else "Render curved steel typebar arms behind keys",
                    checked = settings.showMechanicalLevers,
                    onCheckedChange = onToggleLevers
                )
                ToggleRow(
                    title = if (isAr) "صف الأرقام الدائم" else "Dedicated Number Row",
                    subtitle = if (isAr) "إظهار صف 1–0 أعلى الحروف دائماً" else "Keep digits row visible above letters",
                    checked = settings.showNumberRow,
                    onCheckedChange = onToggleNumberRow
                )
                ToggleRow(
                    title = if (isAr) "إخفاء الدائرة عند الضغط" else "Hide Press Circle",
                    subtitle = if (isAr) "عند التفعيل تختفي الدائرة التي تظهر فوق الزر عند الضغط" else "Turn on to hide the floating circle above pressed keys",
                    checked = !settings.showKeyPopup,
                    onCheckedChange = { hide -> onTogglePopup(!hide) },
                    switchTestTag = "theme_hide_popup_switch"
                )
                ToggleRow(
                    title = if (isAr) "الكتابة بزخرفة الآلة الكاتبة" else "Typewriter Stylized Text",
                    subtitle = if (isAr) "مثال: 𝙷𝚎𝚕𝚕𝚘 • مـرحـبـا (يعمل في جميع التطبيقات)" else "Example: 𝙷𝚎𝚕𝚕𝚘 • مـرحـبـا (works everywhere)",
                    checked = settings.typewriterTextEnabled,
                    onCheckedChange = onToggleTypewriterText,
                    switchTestTag = "theme_typewriter_text_switch"
                )
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isAr) "ارتفاع الكيبورد" else "Keyboard Height",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "${(settings.keyboardHeightScale * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            fontFamily = CourierPrimeFamily,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Slider(
                        value = settings.keyboardHeightScale,
                        onValueChange = onHeightScaleChange,
                        valueRange = 0.85f..1.25f,
                        steps = 7
                    )
                }
            }
        }

        // Live preview mini bar showing selected accent & system mode
        val previewPalette = typewriterPalette(
            isDark = isDarkNow,
            accentStyle = settings.accentStyle
        )
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = previewPalette.chassisTop,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("ق", "R", "ة", "T").forEach { glyph ->
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(previewPalette.keyRimOuter)
                            .padding(if (settings.keycapStyle == KeycapStyle.BOLD_RIM) 2.8.dp else 1.8.dp)
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(listOf(previewPalette.keyFaceTop, previewPalette.keyFaceBottom))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(glyph, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = previewPalette.keyLabel)
                    }
                }
                Box(
                    modifier = Modifier
                        .width(56.dp)
                        .height(34.dp)
                        .clip(RoundedCornerShape(17.dp))
                        .background(Brush.verticalGradient(listOf(previewPalette.backspaceTop, previewPalette.backspaceBottom))),
                    contentAlignment = Alignment.Center
                ) {
                    Text("⌫", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun ThemePreviewCard(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    previewTop: Color,
    previewBottom: Color,
    previewKeyFace: Color,
    previewKeyRim: Color,
    previewAccent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Brush.verticalGradient(listOf(previewTop, previewBottom)))
                    .padding(6.dp)
            ) {
                Row(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(3) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(previewKeyRim)
                                .padding(1.2.dp)
                                .clip(CircleShape)
                                .background(previewKeyFace)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(width = 22.dp, height = 14.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(previewAccent)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}

@Composable
fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    switchTestTag: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = if (switchTestTag != null) Modifier.testTag(switchTestTag) else Modifier
        )
    }
}
