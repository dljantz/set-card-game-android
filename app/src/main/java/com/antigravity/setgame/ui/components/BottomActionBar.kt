package com.antigravity.setgame.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigravity.setgame.ui.theme.LocalSetPalette

@Composable
fun BottomActionBar(
    hintStage: Int,
    showDealMore: Boolean,
    canDealMore: Boolean,
    controlsEnabled: Boolean,
    onHintClick: () -> Unit,
    onDealThreeClick: () -> Unit,
    onNewGameClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSetPalette.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ActionPillButton(
            onClick = onHintClick,
            enabled = controlsEnabled,
            accentColor = if (hintStage > 0) palette.hintBorder else palette.textPrimary,
            containerColor = if (hintStage > 0) palette.hintTint else palette.hudSurface,
            borderColor = if (hintStage > 0) palette.hintBorder else palette.cardBorder,
            modifier = Modifier.weight(1f)
        ) {
            LightbulbIcon(
                color = if (hintStage > 0) palette.hintBorder else palette.textPrimary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (hintStage > 0) "Hint $hintStage/3" else "Hint",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }

        if (showDealMore) {
            ActionPillButton(
                onClick = onDealThreeClick,
                enabled = controlsEnabled && canDealMore,
                accentColor = palette.textPrimary,
                containerColor = palette.hudSurface,
                borderColor = palette.cardBorder,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "+3 Cards",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }

        ActionPillButton(
            onClick = onNewGameClick,
            enabled = true,
            accentColor = palette.textPrimary,
            containerColor = palette.hudSurface,
            borderColor = palette.cardBorder,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = null,
                tint = palette.textPrimary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = "New",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ActionPillButton(
    onClick: () -> Unit,
    enabled: Boolean,
    accentColor: Color,
    containerColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    Surface(
        modifier = modifier
            .height(48.dp)
            .alpha(if (enabled) 1f else 0.45f)
            .clip(shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        contentColor = accentColor,
        shadowElevation = 1.dp
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun LightbulbIcon(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val stroke = size.width * 0.105f
        val cx = size.width * 0.50f

        val bulbPath = Path().apply {
            moveTo(cx - size.width * 0.14f, size.height * 0.66f)
            cubicTo(
                cx - size.width * 0.16f, size.height * 0.55f,
                cx - size.width * 0.30f, size.height * 0.48f,
                cx - size.width * 0.29f, size.height * 0.32f
            )
            cubicTo(
                cx - size.width * 0.28f, size.height * 0.14f,
                cx - size.width * 0.14f, size.height * 0.08f,
                cx, size.height * 0.08f
            )
            cubicTo(
                cx + size.width * 0.14f, size.height * 0.08f,
                cx + size.width * 0.28f, size.height * 0.14f,
                cx + size.width * 0.29f, size.height * 0.32f
            )
            cubicTo(
                cx + size.width * 0.30f, size.height * 0.48f,
                cx + size.width * 0.16f, size.height * 0.55f,
                cx + size.width * 0.14f, size.height * 0.66f
            )
            close()
        }

        drawPath(
            path = bulbPath,
            color = color,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawLine(
            color = color,
            start = Offset(cx - size.width * 0.13f, size.height * 0.79f),
            end = Offset(cx + size.width * 0.13f, size.height * 0.79f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(cx - size.width * 0.09f, size.height * 0.91f),
            end = Offset(cx + size.width * 0.09f, size.height * 0.91f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}
