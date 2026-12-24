package com.example.keyboard

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.KeyboardCapslock
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.example.data.KeycapStyle
import com.example.data.KeyboardLanguage
import com.example.data.ShiftState
import com.example.ui.theme.CourierPrimeFamily
import com.example.ui.theme.IbmPlexArabicFamily
import com.example.ui.theme.TypewriterKeyboardPalette
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * Vintage circular concave mechanical typewriter keycap matching the screenshot:
 * crisp dark steel rim, inner glossy highlight bevel, recessed key face, subtle drop shadow,
 * optional tiny hint sub-glyph, press lens popup, and long-press variant selector.
 */
@Composable
fun CircularTypewriterKey(
    label: String,
    language: KeyboardLanguage,
    palette: TypewriterKeyboardPalette,
    keycapStyle: KeycapStyle,
    diameter: Dp,
    fontSize: TextUnit,
    showPopup: Boolean,
    hintLabel: String? = null,
    variants: List<String> = emptyList(),
    onPressChanged: (Boolean) -> Unit = {},
    onClick: () -> Unit,
    onVariantSelected: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    var showVariants by remember { mutableStateOf(false) }
    val latestOnClick by rememberUpdatedState(onClick)
    val latestOnPressChanged by rememberUpdatedState(onPressChanged)
    val latestVariants by rememberUpdatedState(variants)

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.91f else 1f,
        animationSpec = spring(stiffness = 1400f, dampingRatio = 0.68f),
        label = "keyScale"
    )
    val elevation by animateDpAsState(
        targetValue = if (isPressed) 1.dp else if (keycapStyle == KeycapStyle.FLAT_MODERN) 1.dp else 4.dp,
        animationSpec = spring(stiffness = 1200f),
        label = "keyElev"
    )

    val outerRimWidth = when (keycapStyle) {
        KeycapStyle.CLASSIC_CONCAVE -> 1.8.dp
        KeycapStyle.BOLD_RIM -> 2.7.dp
        KeycapStyle.FLAT_MODERN -> 1.0.dp
    }

    val faceBrush = if (isPressed) {
        Brush.verticalGradient(listOf(palette.keyFacePressedTop, palette.keyFacePressedBottom))
    } else {
        Brush.verticalGradient(listOf(palette.keyFaceTop, palette.keyFaceBottom))
    }

    val fontFamily = if (language == KeyboardLanguage.ARABIC && label.any { it in '\u0600'..'\u06FF' }) {
        IbmPlexArabicFamily
    } else {
        CourierPrimeFamily
    }

    Box(
        modifier = modifier
            .pointerInput(label, variants) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        latestOnPressChanged(true)
                        val released = tryAwaitRelease()
                        isPressed = false
                        latestOnPressChanged(false)
                        if (released && !showVariants) {
                            latestOnClick()
                        }
                    },
                    onLongPress = {
                        if (latestVariants.isNotEmpty()) {
                            showVariants = true
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        // Keycap circle
        Box(
            modifier = Modifier
                .size(diameter)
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
                .background(faceBrush)
                .then(
                    if (keycapStyle != KeycapStyle.FLAT_MODERN) {
                        Modifier.border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                listOf(
                                    palette.keyRimInner.copy(alpha = if (palette.isDark) 0.35f else 0.9f),
                                    Color.Transparent
                                )
                            ),
                            shape = CircleShape
                        )
                    } else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            // Subtle inner concave highlight ring for vintage keycap realism
            if (keycapStyle == KeycapStyle.CLASSIC_CONCAVE) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(2.dp)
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

            if (hintLabel != null && diameter >= 29.dp) {
                Text(
                    text = hintLabel,
                    fontSize = 7.5.sp,
                    lineHeight = 8.sp,
                    color = palette.keySubLabel.copy(alpha = 0.78f),
                    fontFamily = if (hintLabel.any { it in '\u0600'..'\u06FF' }) IbmPlexArabicFamily else CourierPrimeFamily,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 1.5.dp)
                )
            }

            Text(
                text = label,
                fontSize = fontSize,
                fontFamily = fontFamily,
                fontWeight = if (language == KeyboardLanguage.ARABIC) FontWeight.SemiBold else FontWeight.Medium,
                color = palette.keyLabel,
                textAlign = TextAlign.Center,
                modifier = Modifier.offset(y = if (hintLabel != null && diameter >= 29.dp) 1.5.dp else 0.dp)
            )
        }

        // Raised magnifying key popup preview on press
        if (isPressed && showPopup && !showVariants) {
            Popup(
                alignment = Alignment.TopCenter,
                offset = IntOffset(0, -118),
                properties = PopupProperties(focusable = false, clippingEnabled = false)
            ) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .shadow(10.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.4f))
                        .clip(CircleShape)
                        .background(palette.popupBorder)
                        .padding(2.dp)
                        .clip(CircleShape)
                        .background(palette.popupBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontSize = 24.sp,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        color = palette.popupText
                    )
                }
            }
        }

        // Long-press variant picker capsule
        if (showVariants && variants.isNotEmpty()) {
            Popup(
                alignment = Alignment.TopCenter,
                offset = IntOffset(0, -128),
                onDismissRequest = { showVariants = false },
                properties = PopupProperties(focusable = true, clippingEnabled = false)
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = palette.popupBackground,
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .border(1.5.dp, palette.popupBorder, RoundedCornerShape(24.dp))
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        variants.forEach { variant ->
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        onVariantSelected(variant)
                                        showVariants = false
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = variant,
                                    fontSize = 18.sp,
                                    fontFamily = if (variant.any { it in '\u0600'..'\u06FF' }) IbmPlexArabicFamily else CourierPrimeFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.popupText
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Circular Shift / Caps-Lock or Arabic extra-layer key.
 */
@Composable
fun CircularShiftKey(
    shiftState: ShiftState,
    isArabicExtraToggle: Boolean,
    arabicExtraActive: Boolean,
    palette: TypewriterKeyboardPalette,
    diameter: Dp,
    onClick: () -> Unit,
    onDoubleTap: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(stiffness = 1400f),
        label = "shiftScale"
    )
    val isActive = if (isArabicExtraToggle) arabicExtraActive else shiftState != ShiftState.OFF

    val faceBrush = when {
        isActive -> Brush.verticalGradient(listOf(palette.shiftActiveFaceTop, palette.shiftActiveFaceBottom))
        pressed -> Brush.verticalGradient(listOf(palette.keyFacePressedTop, palette.keyFacePressedBottom))
        else -> Brush.verticalGradient(listOf(palette.specialKeyFaceTop, palette.specialKeyFaceBottom))
    }

    Box(
        modifier = modifier.pointerInput(Unit) {
            detectTapGestures(
                onPress = {
                    pressed = true
                    tryAwaitRelease()
                    pressed = false
                },
                onTap = { onClick() },
                onDoubleTap = { onDoubleTap() }
            )
        },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(diameter)
                .scale(scale)
                .shadow(if (pressed) 1.dp else 4.dp, CircleShape, ambientColor = palette.keyShadow, spotColor = palette.keyShadow)
                .clip(CircleShape)
                .background(palette.keyRimOuter)
                .padding(1.8.dp)
                .clip(CircleShape)
                .background(faceBrush),
            contentAlignment = Alignment.Center
        ) {
            if (isArabicExtraToggle) {
                Text(
                    text = if (arabicExtraActive) "أبج" else "أَ",
                    fontFamily = IbmPlexArabicFamily,
                    fontSize = if (arabicExtraActive) 10.sp else 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isActive) palette.shiftActiveIcon else palette.specialKeyLabel
                )
            } else {
                Icon(
                    imageVector = if (shiftState == ShiftState.CAPS_LOCK) Icons.Rounded.KeyboardCapslock else Icons.Rounded.ArrowUpward,
                    contentDescription = "Shift",
                    tint = if (isActive) palette.shiftActiveIcon else palette.specialKeyLabel,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

/**
 * Iconic Crimson Red Backspace Pill key from the reference screenshot,
 * with continuous auto-repeat while held down!
 */
@Composable
fun BackspacePillKey(
    palette: TypewriterKeyboardPalette,
    height: Dp,
    width: Dp,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pressed by remember { mutableStateOf(false) }
    val latestOnDelete by rememberUpdatedState(onDelete)

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(stiffness = 1400f),
        label = "bkspScale"
    )

    LaunchedEffect(pressed) {
        if (pressed) {
            latestOnDelete()
            delay(380L)
            while (pressed) {
                latestOnDelete()
                delay(65L)
            }
        }
    }

    Box(
        modifier = modifier.pointerInput(Unit) {
            detectTapGestures(
                onPress = {
                    pressed = true
                    tryAwaitRelease()
                    pressed = false
                }
            )
        },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(width)
                .height(height)
                .scale(scale)
                .shadow(
                    elevation = if (pressed) 1.dp else 4.dp,
                    shape = RoundedCornerShape(height / 2),
                    ambientColor = palette.backspaceBottom,
                    spotColor = palette.backspaceBottom
                )
                .clip(RoundedCornerShape(height / 2))
                .background(palette.backspaceRim)
                .padding(1.8.dp)
                .clip(RoundedCornerShape(height / 2))
                .background(
                    Brush.verticalGradient(
                        if (pressed) {
                            listOf(palette.backspaceBottom, palette.backspaceTop)
                        } else {
                            listOf(palette.backspaceTop, palette.backspaceBottom)
                        }
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.45f), Color.Transparent)),
                    shape = RoundedCornerShape(height / 2)
                ),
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

/**
 * Pill-shaped vintage metallic utility button for 123, Emoji, Spacebar, and Return/Enter.
 */
@Composable
fun CircularUtilityKey(
    label: String? = null,
    isEmojiIcon: Boolean = false,
    palette: TypewriterKeyboardPalette,
    diameter: Dp,
    fontSize: TextUnit = 11.5.sp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.91f else 1f,
        animationSpec = spring(stiffness = 1400f),
        label = "utilScale"
    )

    Box(
        modifier = modifier
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(diameter)
                .scale(scale)
                .shadow(if (pressed) 1.dp else 4.dp, CircleShape, ambientColor = palette.keyShadow, spotColor = palette.keyShadow)
                .clip(CircleShape)
                .background(palette.keyRimOuter)
                .padding(1.8.dp)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        if (pressed) listOf(palette.keyFacePressedTop, palette.keyFacePressedBottom)
                        else listOf(palette.specialKeyFaceTop, palette.specialKeyFaceBottom)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isEmojiIcon) {
                Icon(
                    imageVector = Icons.Rounded.SentimentSatisfiedAlt,
                    contentDescription = "Emoji",
                    tint = palette.specialKeyLabel,
                    modifier = Modifier.size(20.dp)
                )
            } else if (label != null) {
                Text(
                    text = label,
                    fontSize = fontSize,
                    fontFamily = if (label.any { it in '\u0600'..'\u06FF' }) IbmPlexArabicFamily else CourierPrimeFamily,
                    fontWeight = FontWeight.Bold,
                    color = palette.specialKeyLabel
                )
            }
        }
    }
}

@Composable
fun SpacebarPillKey(
    language: KeyboardLanguage,
    palette: TypewriterKeyboardPalette,
    height: Dp,
    onSpace: () -> Unit,
    onSwipeLeftOrRight: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var pressed by remember { mutableStateOf(false) }
    var dragAccum by remember { mutableFloatStateOf(0f) }
    var swiped by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(stiffness = 1400f),
        label = "spaceScale"
    )

    Box(
        modifier = modifier
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    val touchSlop = viewConfiguration.touchSlop
                    while (true) {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        pressed = true
                        swiped = false
                        dragAccum = 0f
                        var totalDx = 0f
                        val pointerId = down.id
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                            if (!change.pressed) {
                                if (!swiped) {
                                    onSpace()
                                }
                                pressed = false
                                break
                            }
                            val dx = change.position.x - change.previousPosition.x
                            totalDx += dx
                            if (!swiped && kotlin.math.abs(totalDx) > touchSlop) {
                                swiped = true
                                change.consume()
                            }
                            if (swiped) {
                                dragAccum += dx
                                val threshold = 34f
                                if (dragAccum >= threshold) {
                                    onSwipeLeftOrRight(1)
                                    dragAccum = 0f
                                } else if (dragAccum <= -threshold) {
                                    onSwipeLeftOrRight(-1)
                                    dragAccum = 0f
                                }
                                change.consume()
                            }
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .height(height)
                .scale(scale)
                .shadow(
                    elevation = if (pressed) 1.dp else 4.dp,
                    shape = RoundedCornerShape(height / 2),
                    ambientColor = palette.keyShadow,
                    spotColor = palette.keyShadow
                )
                .clip(RoundedCornerShape(height / 2))
                .background(palette.keyRimOuter)
                .padding(1.8.dp)
                .clip(RoundedCornerShape(height / 2))
                .background(
                    Brush.verticalGradient(
                        if (pressed) listOf(palette.keyFacePressedTop, palette.keyFacePressedBottom)
                        else listOf(palette.keyFaceTop, palette.keyFaceBottom)
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(palette.keyRimInner.copy(alpha = if (palette.isDark) 0.35f else 0.9f), Color.Transparent)
                    ),
                    shape = RoundedCornerShape(height / 2)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = language.nativeLabel,
                fontSize = 11.5.sp,
                fontFamily = if (language == KeyboardLanguage.ARABIC) IbmPlexArabicFamily else CourierPrimeFamily,
                fontWeight = FontWeight.Medium,
                color = palette.keySubLabel.copy(alpha = 0.65f)
            )
        }
    }
}

@Composable
fun EnterPillKey(
    palette: TypewriterKeyboardPalette,
    height: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.93f else 1f,
        animationSpec = spring(stiffness = 1400f),
        label = "enterScale"
    )

    Box(
        modifier = modifier
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .height(height)
                .scale(scale)
                .shadow(
                    elevation = if (pressed) 1.dp else 4.dp,
                    shape = RoundedCornerShape(height / 2),
                    ambientColor = palette.keyShadow,
                    spotColor = palette.keyShadow
                )
                .clip(RoundedCornerShape(height / 2))
                .background(palette.keyRimOuter)
                .padding(1.8.dp)
                .clip(RoundedCornerShape(height / 2))
                .background(
                    Brush.verticalGradient(
                        if (pressed) listOf(palette.keyFacePressedTop, palette.keyFacePressedBottom)
                        else listOf(palette.specialKeyFaceTop, palette.specialKeyFaceBottom)
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(palette.keyRimInner.copy(alpha = if (palette.isDark) 0.35f else 0.9f), Color.Transparent)
                    ),
                    shape = RoundedCornerShape(height / 2)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardReturn,
                contentDescription = "Enter",
                tint = palette.specialKeyLabel,
                modifier = Modifier.size(21.dp)
            )
        }
    }
}
