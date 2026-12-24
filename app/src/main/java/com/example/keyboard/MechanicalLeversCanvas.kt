package com.example.keyboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import com.example.ui.theme.TypewriterKeyboardPalette
import kotlin.math.abs

/**
 * Precision-engineered mechanical typewriter internals rendered in density-independent dp:
 * - recessed brushed-steel upper basket slot where all steel typebars emerge
 * - symmetrical flat-sided machined steel columns/arms fanning smoothly from the upper slot
 *   to terminate dead-center beneath every circular keycap (matching the exact grid math)
 * - clean lower carriage linkage rail with dual centered shafts beneath the spacebar & enter row
 * - subtle cast shadows, bright metallic edge highlights, and circular pivot collars/rivets
 */
@Composable
fun MechanicalLeversCanvas(
    palette: TypewriterKeyboardPalette,
    row1Count: Int,
    row2Count: Int,
    row3Count: Int,
    hasNumberRow: Boolean,
    isArabicLetterMode: Boolean,
    pressedLeverKey: String?,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val centerX = w * 0.5f

        val hPad = 4.dp.toPx()
        val vPad = 4.dp.toPx()
        val innerW = w - (hPad * 2f)
        val innerH = h - (vPad * 2f)
        val totalRows = if (hasNumberRow) 5 else 4
        val rowH = innerH / totalRows

        fun rowCenterY(rowIdxFromTop: Int): Float = vPad + (rowIdxFromTop + 0.5f) * rowH

        val numOffset = if (hasNumberRow) 1 else 0
        val r1Y = rowCenterY(0 + numOffset)
        val r2Y = rowCenterY(1 + numOffset)
        val r3Y = rowCenterY(2 + numOffset)
        val bottomRowY = rowCenterY(3 + numOffset)

        // Exact X positions matching MechanicalKeysGrid Row layouts
        val r1Xs = List(row1Count) { i ->
            hPad + innerW * ((i + 0.5f) / row1Count)
        }

        val r2HPad = if (row2Count <= 9) 14.dp.toPx() else 2.dp.toPx()
        val r2InnerW = innerW - r2HPad * 2f
        val r2Xs = List(row2Count) { i ->
            hPad + r2HPad + r2InnerW * ((i + 0.5f) / row2Count)
        }

        val shiftSlotW = if (isArabicLetterMode) 33.dp.toPx() else 44.dp.toPx()
        val bkspSlotW = (if (isArabicLetterMode) 44.dp.toPx() else 54.dp.toPx()) + 4.dp.toPx()
        val r3InnerW = innerW - shiftSlotW - bkspSlotW
        val r3Xs = List(row3Count) { i ->
            hPad + shiftSlotW + r3InnerW * ((i + 0.5f) / row3Count)
        }

        // 1. Brushed metallic chassis background
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    palette.chassisTop,
                    palette.chassisBottom,
                    palette.chassisTop
                )
            )
        )

        // Subtle recessed inner bay shadow behind the lever fan
        val bayTop = if (hasNumberRow) rowCenterY(0) + rowH * 0.25f else 0f
        val bayHeight = h - bayTop
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.slotHousingDark.copy(alpha = if (palette.isDark) 0.58f else 0.14f),
                    Color.Transparent
                ),
                center = Offset(centerX, bayTop + bayHeight * 0.28f),
                radius = w * 0.58f
            ),
            topLeft = Offset(0f, bayTop),
            size = Size(w, bayHeight)
        )

        // Subtle horizontal brushed-metal texture lines
        val lineStep = 3.dp.toPx()
        var ly = 0f
        val sheenColor = if (palette.isDark) Color.White.copy(alpha = 0.018f) else Color.White.copy(alpha = 0.20f)
        while (ly < h) {
            drawLine(sheenColor, Offset(0f, ly), Offset(w, ly), strokeWidth = 0.6.dp.toPx())
            ly += lineStep
        }

        // 2. Clean machined horizontal upper mounting bar & lower carriage guide rail
        val railY = bayTop + 2.dp.toPx()
        val railH = 5.5.dp.toPx()
        val railLeft = hPad + 10.dp.toPx()
        val railW = innerW - 20.dp.toPx()
        drawRoundRect(
            brush = Brush.verticalGradient(
                listOf(
                    palette.slotHousingDark.copy(alpha = if (palette.isDark) 0.9f else 0.72f),
                    palette.slotHousingMid.copy(alpha = 0.65f),
                    palette.leverHighlight.copy(alpha = 0.3f)
                ),
                startY = railY,
                endY = railY + railH
            ),
            topLeft = Offset(railLeft, railY),
            size = Size(railW, railH),
            cornerRadius = CornerRadius(railH / 2f, railH / 2f)
        )

        // Lower horizontal carriage guide bar positioned cleanly just below Row 3 / behind Spacebar
        val lowerRailY = bottomRowY + rowH * 0.08f
        val lowerRailH = 4.5.dp.toPx()
        val lowerLeft = w * 0.17f
        val lowerRight = w * 0.83f
        // Shadow
        drawLine(
            color = palette.leverShadow,
            start = Offset(lowerLeft, lowerRailY + 2.dp.toPx()),
            end = Offset(lowerRight, lowerRailY + 2.dp.toPx()),
            strokeWidth = lowerRailH + 1.5.dp.toPx(),
            cap = StrokeCap.Round
        )
        // Steel body
        drawLine(
            color = palette.leverEdge,
            start = Offset(lowerLeft, lowerRailY),
            end = Offset(lowerRight, lowerRailY),
            strokeWidth = lowerRailH,
            cap = StrokeCap.Round
        )
        drawLine(
            color = palette.leverBase,
            start = Offset(lowerLeft + 1.dp.toPx(), lowerRailY),
            end = Offset(lowerRight - 1.dp.toPx(), lowerRailY),
            strokeWidth = lowerRailH - 1.6.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = palette.leverHighlight.copy(alpha = 0.65f),
            start = Offset(lowerLeft + 2.dp.toPx(), lowerRailY - 0.9.dp.toPx()),
            end = Offset(lowerRight - 2.dp.toPx(), lowerRailY - 0.9.dp.toPx()),
            strokeWidth = 0.9.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Symmetrical dual spacebar plunger columns anchored into the lower rail
        val spaceAnchorXs = listOf(w * 0.34f, w * 0.50f, w * 0.66f)
        spaceAnchorXs.forEach { ax ->
            drawMachinedColumn(
                start = Offset(ax, r3Y + rowH * 0.15f),
                end = Offset(ax, lowerRailY + rowH * 0.18f),
                width = 3.2.dp.toPx(),
                isActive = false,
                palette = palette
            )
            drawCollarRivet(Offset(ax, lowerRailY), 2.8.dp.toPx(), palette)
        }

        // Clean outer stabilizer columns under Shift & Backspace keys
        val sideCols = listOf(
            Offset(hPad + shiftSlotW * 0.5f, r2Y) to Offset(hPad + shiftSlotW * 0.5f, r3Y),
            Offset(w - hPad - bkspSlotW * 0.5f, r2Y) to Offset(w - hPad - bkspSlotW * 0.5f, r3Y)
        )
        sideCols.forEach { (start, end) ->
            drawMachinedColumn(
                start = start,
                end = end,
                width = 2.8.dp.toPx(),
                isActive = false,
                palette = palette
            )
        }

        // 3. Precision fanned flat-sided steel typebar levers (back layer -> front layer)
        // Row 3 levers (deepest, rise cleanly from upper rail down behind row 2 to row 3 centers)
        r3Xs.forEachIndexed { i, targetX ->
            val norm = if (r3Xs.size <= 1) 0f else (i - (r3Xs.size - 1) / 2f) / ((r3Xs.size - 1) / 2f)
            val anchorX = centerX + norm * (innerW * 0.35f)
            val isActive = pressedLeverKey == "r3_$i"
            drawPrecisionTypebar(
                start = Offset(anchorX, railY + railH * 0.55f),
                end = Offset(targetX, r3Y + if (isActive) 2.5.dp.toPx() else 0f),
                width = 2.9.dp.toPx(),
                norm = norm,
                isActive = isActive,
                palette = palette
            )
        }

        // Row 2 levers (middle layer)
        r2Xs.forEachIndexed { i, targetX ->
            val norm = if (r2Xs.size <= 1) 0f else (i - (r2Xs.size - 1) / 2f) / ((r2Xs.size - 1) / 2f)
            val anchorX = centerX + norm * (innerW * 0.39f)
            val isActive = pressedLeverKey == "r2_$i"
            drawPrecisionTypebar(
                start = Offset(anchorX, railY + railH * 0.55f),
                end = Offset(targetX, r2Y + if (isActive) 2.5.dp.toPx() else 0f),
                width = 3.2.dp.toPx(),
                norm = norm,
                isActive = isActive,
                palette = palette
            )
        }

        // Row 1 levers (front layer, shortest & boldest connecting upper rail right into row 1 keys)
        r1Xs.forEachIndexed { i, targetX ->
            val norm = if (r1Xs.size <= 1) 0f else (i - (r1Xs.size - 1) / 2f) / ((r1Xs.size - 1) / 2f)
            val anchorX = centerX + norm * (innerW * 0.43f)
            val isActive = pressedLeverKey == "r1_$i"
            drawPrecisionTypebar(
                start = Offset(anchorX, railY + railH * 0.55f),
                end = Offset(targetX, r1Y + if (isActive) 2.5.dp.toPx() else 0f),
                width = 3.6.dp.toPx(),
                norm = norm,
                isActive = isActive,
                palette = palette
            )
            // Upper hinge rivet along the top slot bar
            drawCollarRivet(
                center = Offset(anchorX, railY + railH * 0.5f),
                radius = 1.9.dp.toPx() + (1f - abs(norm)) * 0.35.dp.toPx(),
                palette = palette
            )
        }

        // 4. Optional top-edge subtle steel bezel lip
        drawRect(
            brush = Brush.verticalGradient(
                listOf(
                    palette.slotHousingDark.copy(alpha = if (palette.isDark) 0.5f else 0.16f),
                    Color.Transparent
                ),
                startY = 0f,
                endY = 7.dp.toPx()
            ),
            topLeft = Offset(0f, 0f),
            size = Size(w, 7.dp.toPx())
        )
    }
}

/**
 * Draws a crisp flat-sided steel typebar emerging vertically from the basket slot
 * and curving smoothly toward its exact target circular keycap center.
 */
private fun DrawScope.drawPrecisionTypebar(
    start: Offset,
    end: Offset,
    width: Float,
    norm: Float,
    isActive: Boolean,
    palette: TypewriterKeyboardPalette
) {
    val dy = end.y - start.y
    val ctrl1 = Offset(start.x, start.y + dy * 0.36f)
    val ctrl2 = Offset(end.x, end.y - dy * 0.30f)

    // Cast shadow slightly down-right on the chassis
    val shOffset = Offset(1.3.dp.toPx(), 1.8.dp.toPx())
    val shadowPath = Path().apply {
        moveTo(start.x + shOffset.x, start.y + shOffset.y)
        cubicTo(
            ctrl1.x + shOffset.x, ctrl1.y + shOffset.y,
            ctrl2.x + shOffset.x, ctrl2.y + shOffset.y,
            end.x + shOffset.x, end.y + shOffset.y
        )
    }
    drawPath(
        path = shadowPath,
        color = palette.leverShadow.copy(alpha = if (palette.isDark) 0.7f else 0.38f),
        style = androidx.compose.ui.graphics.drawscope.Stroke(
            width = width + 1.0.dp.toPx(),
            cap = StrokeCap.Round
        )
    )

    val barPath = Path().apply {
        moveTo(start.x, start.y)
        cubicTo(ctrl1.x, ctrl1.y, ctrl2.x, ctrl2.y, end.x, end.y)
    }

    // Machined dark steel edge border
    drawPath(
        path = barPath,
        color = if (isActive) palette.leverActiveGlow.copy(alpha = 0.9f) else palette.leverEdge,
        style = androidx.compose.ui.graphics.drawscope.Stroke(
            width = width,
            cap = StrokeCap.Round
        )
    )

    // Brushed cylindrical steel core
    drawPath(
        path = barPath,
        color = if (isActive) palette.leverHighlight else palette.leverBase,
        style = androidx.compose.ui.graphics.drawscope.Stroke(
            width = (width - 1.1.dp.toPx()).coerceAtLeast(1f),
            cap = StrokeCap.Round
        )
    )

    // Crisp specular edge highlight running along outer curve
    val hlShiftX = if (norm >= 0f) -0.45.dp.toPx() else 0.45.dp.toPx()
    val highlightPath = Path().apply {
        moveTo(start.x + hlShiftX, start.y)
        cubicTo(
            ctrl1.x + hlShiftX, ctrl1.y,
            ctrl2.x + hlShiftX, ctrl2.y,
            end.x + hlShiftX, end.y
        )
    }
    drawPath(
        path = highlightPath,
        color = palette.leverHighlight.copy(alpha = if (isActive) 0.98f else 0.78f),
        style = androidx.compose.ui.graphics.drawscope.Stroke(
            width = (width * 0.24f).coerceAtLeast(0.7.dp.toPx()),
            cap = StrokeCap.Round
        )
    )
}

private fun DrawScope.drawMachinedColumn(
    start: Offset,
    end: Offset,
    width: Float,
    isActive: Boolean,
    palette: TypewriterKeyboardPalette
) {
    val sh = 1.2.dp.toPx()
    drawLine(
        color = palette.leverShadow.copy(alpha = if (palette.isDark) 0.65f else 0.35f),
        start = Offset(start.x + sh, start.y),
        end = Offset(end.x + sh, end.y),
        strokeWidth = width + 0.8.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawLine(
        color = if (isActive) palette.leverActiveGlow else palette.leverEdge,
        start = start,
        end = end,
        strokeWidth = width,
        cap = StrokeCap.Round
    )
    drawLine(
        color = if (isActive) palette.leverHighlight else palette.leverBase,
        start = start,
        end = end,
        strokeWidth = (width - 1.1.dp.toPx()).coerceAtLeast(1f),
        cap = StrokeCap.Round
    )
    drawLine(
        color = palette.leverHighlight.copy(alpha = 0.7f),
        start = Offset(start.x - 0.45.dp.toPx(), start.y),
        end = Offset(end.x - 0.45.dp.toPx(), end.y),
        strokeWidth = 0.75.dp.toPx(),
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawCollarRivet(
    center: Offset,
    radius: Float,
    palette: TypewriterKeyboardPalette
) {
    drawCircle(
        color = palette.leverEdge,
        radius = radius + 0.55.dp.toPx(),
        center = center
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(palette.leverHighlight, palette.rivetFill, palette.leverEdge),
            center = Offset(center.x - radius * 0.28f, center.y - radius * 0.28f),
            radius = radius * 1.4f
        ),
        radius = radius,
        center = center
    )
}
