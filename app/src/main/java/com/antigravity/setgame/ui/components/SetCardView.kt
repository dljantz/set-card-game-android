package com.antigravity.setgame.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.antigravity.setgame.model.CardShading
import com.antigravity.setgame.model.CardShape
import com.antigravity.setgame.model.SetCard
import com.antigravity.setgame.ui.theme.LocalSetPalette
import kotlin.math.roundToInt

@Composable
fun SetCardView(
    card: SetCard,
    isSelected: Boolean,
    isHinted: Boolean,
    isValidHighlight: Boolean,
    isErrorHighlight: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val palette = LocalSetPalette.current
    val shape = RoundedCornerShape(if (compact) 10.dp else 14.dp)

    val targetScale = when {
        isValidHighlight -> 1.04f
        isSelected -> 0.97f
        else -> 1f
    }
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(durationMillis = 120),
        label = "cardScale"
    )

    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(isErrorHighlight) {
        if (isErrorHighlight) {
            shakeOffset.snapTo(0f)
            val offsets = listOf(-12f, 12f, -8f, 8f, -4f, 4f, 0f)
            for (target in offsets) {
                shakeOffset.animateTo(target, animationSpec = tween(durationMillis = 42))
            }
        } else {
            shakeOffset.snapTo(0f)
        }
    }

    val targetBorderColor = when {
        isValidHighlight -> palette.validBorder
        isErrorHighlight -> palette.errorBorder
        isSelected -> palette.selectedBorder
        isHinted -> palette.hintBorder
        else -> palette.cardBorder
    }
    val targetBackgroundColor = when {
        isValidHighlight -> palette.validTint
        isErrorHighlight -> palette.errorTint
        isSelected -> palette.selectedTint
        isHinted -> palette.hintTint
        else -> palette.cardSurface
    }
    val borderWidth = if (isValidHighlight || isErrorHighlight || isSelected || isHinted) {
        if (compact) 2.dp else 2.5.dp
    } else {
        1.dp
    }

    val borderColor by animateColorAsState(
        targetValue = targetBorderColor,
        animationSpec = tween(durationMillis = 120),
        label = "cardBorderColor"
    )
    val backgroundColor by animateColorAsState(
        targetValue = targetBackgroundColor,
        animationSpec = tween(durationMillis = 120),
        label = "cardBackgroundColor"
    )

    val colorName = palette.nameFor(card.color)
    val shapeNoun = if (card.count.value == 1) card.shape.label else "${card.shape.label}s"
    val stateSuffix = when {
        isValidHighlight -> ", valid set"
        isErrorHighlight -> ", not a set"
        isSelected -> ", selected"
        isHinted -> ", hinted"
        else -> ""
    }
    val description = "${card.count.value} ${card.shading.label} $colorName $shapeNoun$stateSuffix"

    val elevation = when {
        compact -> 1.dp
        isSelected || isValidHighlight -> 4.dp
        else -> 2.dp
    }

    val interactionModifier = if (onClick != null) {
        Modifier
            .clip(shape)
            .clickable(role = Role.Button, onClick = onClick)
    } else {
        Modifier
    }

    Surface(
        modifier = modifier
            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .semantics { contentDescription = description },
        shape = shape,
        color = backgroundColor,
        border = BorderStroke(borderWidth, borderColor),
        shadowElevation = elevation
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(interactionModifier),
            contentAlignment = Alignment.Center
        ) {
            val symbolColor = palette.colorFor(card.color)
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = if (compact) 4.dp else 6.dp, vertical = if (compact) 4.dp else 6.dp)
            ) {
                drawCardSymbols(
                    count = card.count.value,
                    shape = card.shape,
                    shading = card.shading,
                    color = symbolColor
                )
            }

            if (isHinted && !isValidHighlight && !isErrorHighlight) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(if (compact) 4.dp else 6.dp)
                        .size(if (compact) 6.dp else 8.dp)
                        .background(color = palette.hintBorder, shape = CircleShape)
                )
            }
        }
    }
}

private fun DrawScope.drawCardSymbols(
    count: Int,
    shape: CardShape,
    shading: CardShading,
    color: Color
) {
    val shapeHeight = size.height * 0.68f
    val shapeWidth = minOf(shapeHeight * 0.48f, (size.width * 0.86f) / 3.45f)
    val gap = shapeWidth * 0.30f
    val strokeWidth = (shapeWidth * 0.11f).coerceIn(1.8f, 6.5f)

    val totalWidth = count * shapeWidth + (count - 1) * gap
    val startX = (size.width - totalWidth) / 2f
    val top = (size.height - shapeHeight) / 2f

    for (i in 0 until count) {
        val left = startX + i * (shapeWidth + gap)
        val path = buildShapePath(shape, left, top, shapeWidth, shapeHeight)
        drawShadedShape(path, shading, color, left, top, shapeWidth, shapeHeight, strokeWidth)
    }
}

private fun buildShapePath(
    shape: CardShape,
    left: Float,
    top: Float,
    width: Float,
    height: Float
): Path {
    return Path().apply {
        when (shape) {
            CardShape.OVAL -> {
                addRoundRect(
                    RoundRect(
                        left = left,
                        top = top,
                        right = left + width,
                        bottom = top + height,
                        cornerRadius = CornerRadius(width / 2f, width / 2f)
                    )
                )
            }

            CardShape.DIAMOND -> {
                val cx = left + width / 2f
                val cy = top + height / 2f
                moveTo(cx, top)
                lineTo(left + width, cy)
                lineTo(cx, top + height)
                lineTo(left, cy)
                close()
            }

            CardShape.SQUIGGLE -> {
                fun px(nx: Float): Float = left + nx * width
                fun py(ny: Float): Float = top + ny * height

                moveTo(px(0.48f), py(0.04f))
                cubicTo(px(0.70f), py(0.04f), px(0.90f), py(0.08f), px(0.82f), py(0.16f))
                cubicTo(px(0.74f), py(0.24f), px(0.62f), py(0.28f), px(0.64f), py(0.36f))
                cubicTo(px(0.66f), py(0.46f), px(0.90f), py(0.54f), px(0.86f), py(0.68f))
                cubicTo(px(0.82f), py(0.84f), px(0.72f), py(0.96f), px(0.52f), py(0.96f))
                cubicTo(px(0.30f), py(0.96f), px(0.10f), py(0.92f), px(0.18f), py(0.84f))
                cubicTo(px(0.26f), py(0.76f), px(0.38f), py(0.72f), px(0.36f), py(0.64f))
                cubicTo(px(0.34f), py(0.54f), px(0.10f), py(0.46f), px(0.14f), py(0.32f))
                cubicTo(px(0.18f), py(0.16f), px(0.28f), py(0.04f), px(0.48f), py(0.04f))
                close()
            }
        }
    }
}

private fun DrawScope.drawShadedShape(
    path: Path,
    shading: CardShading,
    color: Color,
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    strokeWidth: Float
) {
    val outlineStroke = Stroke(
        width = strokeWidth,
        join = StrokeJoin.Round,
        cap = StrokeCap.Round
    )
    when (shading) {
        CardShading.SOLID -> {
            drawPath(path = path, color = color, style = Fill)
        }

        CardShading.OPEN -> {
            drawPath(path = path, color = color, style = outlineStroke)
        }

        CardShading.STRIPED -> {
            val stripeStep = height / 8.5f
            val stripeWidth = (strokeWidth * 0.72f).coerceAtLeast(1.3f)
            clipPath(path) {
                var y = top + stripeStep * 0.55f
                while (y < top + height) {
                    drawLine(
                        color = color,
                        start = Offset(left - 2f, y),
                        end = Offset(left + width + 2f, y),
                        strokeWidth = stripeWidth
                    )
                    y += stripeStep
                }
            }
            drawPath(path = path, color = color, style = outlineStroke)
        }
    }
}
