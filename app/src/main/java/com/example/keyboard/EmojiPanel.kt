package com.example.keyboard

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EmojiRepository
import com.example.data.KeycapStyle
import com.example.data.KeyboardLanguage
import com.example.ui.theme.CourierPrimeFamily
import com.example.ui.theme.IbmPlexArabicFamily
import com.example.ui.theme.TypewriterKeyboardPalette

@Composable
fun EmojiPanel(
    recentEmojis: List<String>,
    language: KeyboardLanguage,
    palette: TypewriterKeyboardPalette,
    keycapStyle: KeycapStyle = KeycapStyle.CLASSIC_CONCAVE,
    showMechanicalLevers: Boolean = true,
    onEmojiSelected: (String) -> Unit,
    onBackspace: () -> Unit,
    onBackToKeys: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Index 0 = Recent, 1..N = EmojiRepository.categories
    var selectedTab by remember { mutableIntStateOf(1) }
    val categories = EmojiRepository.categories

    val currentEmojis = if (selectedTab == 0) {
        recentEmojis
    } else {
        categories.getOrNull(selectedTab - 1)?.emojis.orEmpty()
    }

    val outerRimWidth = when (keycapStyle) {
        KeycapStyle.CLASSIC_CONCAVE -> 1.8.dp
        KeycapStyle.BOLD_RIM -> 2.5.dp
        KeycapStyle.FLAT_MODERN -> 1.0.dp
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.chassisTop)
    ) {
        // Category Tab Bar with miniature circular typewriter keycaps
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(palette.toolbarBackground)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item {
                val isSelected = selectedTab == 0
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .shadow(if (isSelected) 2.dp else 3.dp, CircleShape, ambientColor = palette.keyShadow)
                        .clip(CircleShape)
                        .background(if (isSelected) palette.accent else palette.keyRimOuter)
                        .padding(1.8.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                if (isSelected) listOf(palette.keyFacePressedTop, palette.keyFacePressedBottom)
                                else listOf(palette.specialKeyFaceTop, palette.specialKeyFaceBottom)
                            )
                        )
                        .clickable { selectedTab = 0 },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = "Recent",
                        tint = if (isSelected) palette.accent else palette.toolbarIcon,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            itemsIndexed(categories) { index, category ->
                val isSelected = selectedTab == index + 1
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .shadow(if (isSelected) 2.dp else 3.dp, CircleShape, ambientColor = palette.keyShadow)
                        .clip(CircleShape)
                        .background(if (isSelected) palette.accent else palette.keyRimOuter)
                        .padding(1.8.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                if (isSelected) listOf(palette.keyFacePressedTop, palette.keyFacePressedBottom)
                                else listOf(palette.specialKeyFaceTop, palette.specialKeyFaceBottom)
                            )
                        )
                        .clickable { selectedTab = index + 1 },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = category.icon, fontSize = 16.sp)
                }
            }
        }

        // Brushed steel chassis + subtle machined guide columns behind circular Emoji keycaps
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (showMechanicalLevers) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(palette.chassisTop, palette.chassisBottom, palette.chassisTop)
                        )
                    )
                    // Subtle vertical steel columns running behind each emoji column
                    val cols = (size.width / 46.dp.toPx()).toInt().coerceAtLeast(5)
                    val colW = size.width / cols
                    for (c in 0 until cols) {
                        val cx = (c + 0.5f) * colW
                        drawLine(
                            color = palette.leverShadow.copy(alpha = if (palette.isDark) 0.55f else 0.25f),
                            start = Offset(cx + 1.2.dp.toPx(), 0f),
                            end = Offset(cx + 1.2.dp.toPx(), size.height),
                            strokeWidth = 3.2.dp.toPx(),
                            cap = StrokeCap.Butt
                        )
                        drawLine(
                            color = palette.leverEdge.copy(alpha = 0.72f),
                            start = Offset(cx, 0f),
                            end = Offset(cx, size.height),
                            strokeWidth = 2.6.dp.toPx(),
                            cap = StrokeCap.Butt
                        )
                        drawLine(
                            color = palette.leverBase.copy(alpha = 0.85f),
                            start = Offset(cx, 0f),
                            end = Offset(cx, size.height),
                            strokeWidth = 1.6.dp.toPx(),
                            cap = StrokeCap.Butt
                        )
                        drawLine(
                            color = palette.leverHighlight.copy(alpha = 0.55f),
                            start = Offset(cx - 0.4.dp.toPx(), 0f),
                            end = Offset(cx - 0.4.dp.toPx(), size.height),
                            strokeWidth = 0.65.dp.toPx(),
                            cap = StrokeCap.Butt
                        )
                    }
                }
            }

            // Grid where EVERY emoji sits inside its own vintage circular metallic typewriter keycap!
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 44.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(currentEmojis) { emoji ->
                    EmojiTypewriterKeycap(
                        emoji = emoji,
                        palette = palette,
                        outerRimWidth = outerRimWidth,
                        isClassicConcave = keycapStyle == KeycapStyle.CLASSIC_CONCAVE,
                        onClick = { onEmojiSelected(emoji) }
                    )
                }
            }
        }

        // Bottom control row matching main keyboard (ABC pill + iconic Red Backspace pill)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .background(palette.toolbarBackground)
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .height(34.dp)
                    .shadow(3.dp, RoundedCornerShape(17.dp), ambientColor = palette.keyShadow)
                    .clip(RoundedCornerShape(17.dp))
                    .background(palette.keyRimOuter)
                    .padding(1.6.dp)
                    .clip(RoundedCornerShape(17.dp))
                    .background(Brush.verticalGradient(listOf(palette.specialKeyFaceTop, palette.specialKeyFaceBottom)))
                    .clickable(onClick = onBackToKeys)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (language == KeyboardLanguage.ARABIC) "أبج" else "ABC",
                    fontSize = 13.sp,
                    fontFamily = if (language == KeyboardLanguage.ARABIC) IbmPlexArabicFamily else CourierPrimeFamily,
                    fontWeight = FontWeight.Bold,
                    color = palette.keyLabel
                )
            }

            Box(
                modifier = Modifier
                    .size(width = 50.dp, height = 34.dp)
                    .shadow(3.dp, RoundedCornerShape(17.dp), ambientColor = palette.backspaceBottom)
                    .clip(RoundedCornerShape(17.dp))
                    .background(palette.backspaceRim)
                    .padding(1.6.dp)
                    .clip(RoundedCornerShape(17.dp))
                    .background(Brush.verticalGradient(listOf(palette.backspaceTop, palette.backspaceBottom)))
                    .clickable(onClick = onBackspace),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                    contentDescription = "Backspace",
                    tint = palette.backspaceIcon,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun EmojiTypewriterKeycap(
    emoji: String,
    palette: TypewriterKeyboardPalette,
    outerRimWidth: androidx.compose.ui.unit.Dp,
    isClassicConcave: Boolean,
    onClick: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val latestOnClick by rememberUpdatedState(onClick)
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.89f else 1f,
        animationSpec = spring(stiffness = 1400f, dampingRatio = 0.68f),
        label = "emojiKeyScale"
    )
    val elevation by animateDpAsState(
        targetValue = if (pressed) 1.dp else 3.5.dp,
        animationSpec = spring(stiffness = 1200f),
        label = "emojiKeyElev"
    )

    Box(
        modifier = Modifier
            .size(44.dp)
            .pointerInput(emoji) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        val released = tryAwaitRelease()
                        pressed = false
                        if (released) latestOnClick()
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .scale(scale)
                .shadow(
                    elevation = elevation,
                    shape = CircleShape,
                    ambientColor = palette.keyShadow,
                    spotColor = palette.keyShadow
                )
                .clip(CircleShape)
                .background(palette.keyRimOuter)
                .padding(outerRimWidth)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        if (pressed) listOf(palette.keyFacePressedTop, palette.keyFacePressedBottom)
                        else listOf(palette.keyFaceTop, palette.keyFaceBottom)
                    )
                )
                .border(
                    width = 0.9.dp,
                    brush = Brush.verticalGradient(
                        listOf(palette.keyRimInner.copy(alpha = if (palette.isDark) 0.35f else 0.9f), Color.Transparent)
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isClassicConcave) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(1.5.dp)
                        .drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        palette.keyShadow.copy(alpha = if (palette.isDark) 0.25f else 0.08f)
                                    ),
                                    center = Offset(size.width * 0.5f, size.height * 0.45f),
                                    radius = size.minDimension * 0.56f
                                )
                            )
                        }
                )
            }
            Text(text = emoji, fontSize = 21.sp)
        }
    }
}
