package com.example.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ClipboardEntry
import com.example.data.KeyboardLanguage
import com.example.ui.theme.CourierPrimeFamily
import com.example.ui.theme.IbmPlexArabicFamily
import com.example.ui.theme.TypewriterKeyboardPalette

@Composable
fun ClipboardPanel(
    entries: List<ClipboardEntry>,
    language: KeyboardLanguage,
    palette: TypewriterKeyboardPalette,
    onPaste: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    onDelete: (String) -> Unit,
    onClearUnpinned: () -> Unit,
    onBackToKeys: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isArabic = language == KeyboardLanguage.ARABIC
    val fontFamily = if (isArabic) IbmPlexArabicFamily else CourierPrimeFamily
    val pinnedCount = entries.count { it.pinned }
    val pinnedEntries = entries.filter { it.pinned }
    val recentEntries = entries.filter { !it.pinned }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.panelSurface)
    ) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .background(palette.toolbarBackground)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.ContentPaste,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isArabic) "الحافظة" else "Clipboard",
                    fontSize = 14.sp,
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    color = palette.keyLabel
                )
                if (pinnedCount > 0) {
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.accentSubtle)
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (isArabic) "مثبّت: $pinnedCount" else "Pinned: $pinnedCount",
                            fontSize = 10.sp,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.accent
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (recentEntries.isNotEmpty()) {
                    Text(
                        text = if (isArabic) "مسح المؤقت" else "Clear",
                        fontSize = 12.sp,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.accent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onClearUnpinned)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.panelCard)
                        .border(1.dp, palette.keyRimOuter.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                        .clickable(onClick = onBackToKeys)
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (isArabic) "رجوع" else "Keys",
                        fontSize = 12.sp,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        color = palette.keyLabel
                    )
                }
            }
        }

        if (entries.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.ContentPaste,
                        contentDescription = null,
                        tint = palette.keySubLabel.copy(alpha = 0.55f),
                        modifier = Modifier.size(34.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (isArabic) "الحافظة فارغة حالياً" else "Your clipboard is empty",
                        fontSize = 14.sp,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.keyLabel
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (isArabic) "انسخ أي نص ويمكنك تثبيته ليبقى محفوظاً دائماً" else "Copy any text and pin it to keep it saved permanently",
                        fontSize = 12.sp,
                        fontFamily = fontFamily,
                        color = palette.keySubLabel
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (pinnedEntries.isNotEmpty()) {
                    item(key = "section_pinned") {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PushPin,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (isArabic) "المثبّتة" else "Pinned",
                                fontSize = 11.sp,
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                color = palette.accent
                            )
                        }
                    }
                    items(pinnedEntries, key = { it.id }) { entry ->
                        ClipboardItemRow(
                            entry = entry,
                            isArabic = isArabic,
                            fontFamily = fontFamily,
                            palette = palette,
                            onPaste = onPaste,
                            onTogglePin = onTogglePin,
                            onDelete = onDelete
                        )
                    }
                }

                if (recentEntries.isNotEmpty()) {
                    if (pinnedEntries.isNotEmpty()) {
                        item(key = "section_recent") {
                            Text(
                                text = if (isArabic) "المنسوخة حديثاً" else "Recent",
                                fontSize = 11.sp,
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.keySubLabel,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }
                    items(recentEntries, key = { it.id }) { entry ->
                        ClipboardItemRow(
                            entry = entry,
                            isArabic = isArabic,
                            fontFamily = fontFamily,
                            palette = palette,
                            onPaste = onPaste,
                            onTogglePin = onTogglePin,
                            onDelete = onDelete
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ClipboardItemRow(
    entry: ClipboardEntry,
    isArabic: Boolean,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    palette: TypewriterKeyboardPalette,
    onPaste: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (entry.pinned) palette.accentSubtle.copy(alpha = if (palette.isDark) 0.35f else 0.65f) else palette.panelCard)
            .border(
                width = if (entry.pinned) 1.3.dp else 1.dp,
                color = if (entry.pinned) palette.accent.copy(alpha = 0.65f) else palette.toolbarDivider,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onPaste(entry.text) }
            .padding(start = 12.dp, end = 4.dp, top = 7.dp, bottom = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = entry.text,
            fontSize = 13.sp,
            fontFamily = if (entry.text.any { it in '\u0600'..'\u06FF' }) IbmPlexArabicFamily else CourierPrimeFamily,
            color = palette.keyLabel,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(6.dp))
        // Prominent Pin / Unpin pill button
        Row(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .height(32.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (entry.pinned) palette.accent else Color.Transparent)
                .border(
                    width = 1.dp,
                    color = if (entry.pinned) palette.accent else palette.toolbarDivider,
                    shape = RoundedCornerShape(10.dp)
                )
                .clickable { onTogglePin(entry.id) }
                .padding(horizontal = 8.dp)
                .testTag("clipboard_pin_button"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = if (entry.pinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                contentDescription = if (isArabic) "تثبيت" else "Pin",
                tint = if (entry.pinned) Color.White else palette.keySubLabel,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = if (isArabic) {
                    if (entry.pinned) "مثبّت" else "تثبيت"
                } else {
                    if (entry.pinned) "Pinned" else "Pin"
                },
                fontSize = 10.sp,
                fontFamily = fontFamily,
                fontWeight = FontWeight.SemiBold,
                color = if (entry.pinned) Color.White else palette.keySubLabel
            )
        }
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable { onDelete(entry.id) },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = if (isArabic) "حذف" else "Delete",
                tint = palette.keySubLabel,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
