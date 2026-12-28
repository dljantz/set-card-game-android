package com.antigravity.setgame.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigravity.setgame.ui.theme.LocalSetPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun formatElapsedTime(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val minutes = safe / 60
    val seconds = safe % 60
    return "%02d:%02d".format(minutes, seconds)
}

@Composable
fun TopHudBar(
    deckCount: Int,
    setsFound: Int,
    availableSetCount: Int,
    showSetCount: Boolean,
    elapsedSeconds: Int,
    isPaused: Boolean,
    isGameOver: Boolean,
    isDarkTheme: Boolean,
    onTogglePause: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenRules: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSetPalette.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            HudStatPill(label = "Deck", value = deckCount.toString())
            HudStatPill(label = "Sets", value = setsFound.toString())
            if (showSetCount) {
                HudStatPill(label = "Board", value = availableSetCount.toString())
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = palette.hudSurface,
                border = BorderStroke(1.dp, palette.cardBorder),
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(enabled = !isGameOver, role = Role.Button, onClick = onTogglePause)
                    .semantics {
                        contentDescription = if (isPaused) {
                            "Resume timer, ${formatElapsedTime(elapsedSeconds)}"
                        } else {
                            "Pause timer, ${formatElapsedTime(elapsedSeconds)}"
                        }
                    }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatElapsedTime(elapsedSeconds),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFeatureSettings = "tnum",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        ),
                        color = palette.textPrimary
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    if (isPaused) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = palette.selectedBorder,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        PauseBarsIcon(
                            color = palette.textSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Surface(
                shape = CircleShape,
                color = palette.hudSurface,
                border = BorderStroke(1.dp, palette.cardBorder),
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onToggleTheme)
                    .semantics {
                        contentDescription = if (isDarkTheme) {
                            "Switch to light mode"
                        } else {
                            "Switch to dark mode"
                        }
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isDarkTheme) {
                        SunIcon(
                            color = palette.hintBorder,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        MoonIcon(
                            color = palette.textPrimary,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }

            Surface(
                shape = CircleShape,
                color = palette.hudSurface,
                border = BorderStroke(1.dp, palette.cardBorder),
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onOpenRules)
                    .semantics { contentDescription = "How to play" }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "?",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = palette.textPrimary
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = palette.hudSurface,
                border = BorderStroke(1.dp, palette.cardBorder),
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onOpenSettings)
                    .semantics { contentDescription = "Settings" }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = null,
                        tint = palette.textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HudStatPill(
    label: String,
    value: String
) {
    val palette = LocalSetPalette.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = palette.hudSurface,
        border = BorderStroke(1.dp, palette.cardBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label.uppercase(),
                fontSize = 9.sp,
                lineHeight = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.6.sp,
                color = palette.textSecondary
            )
            Text(
                text = value,
                fontSize = 14.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary,
                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum")
            )
        }
    }
}

@Composable
private fun PauseBarsIcon(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val barWidth = size.width * 0.28f
        val barHeight = size.height * 0.80f
        val top = (size.height - barHeight) / 2f
        val corner = CornerRadius(barWidth * 0.45f, barWidth * 0.45f)
        drawRoundRect(
            color = color,
            topLeft = Offset(size.width * 0.14f, top),
            size = Size(barWidth, barHeight),
            cornerRadius = corner
        )
        drawRoundRect(
            color = color,
            topLeft = Offset(size.width * 0.58f, top),
            size = Size(barWidth, barHeight),
            cornerRadius = corner
        )
    }
}

@Composable
private fun SunIcon(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val minDim = size.minDimension
        val coreRadius = minDim * 0.21f
        val rayInner = minDim * 0.32f
        val rayOuter = minDim * 0.44f
        val strokeWidth = minDim * 0.095f

        drawCircle(
            color = color,
            radius = coreRadius,
            center = Offset(cx, cy)
        )

        for (i in 0 until 8) {
            val angle = i * (PI / 4.0)
            val dx = cos(angle).toFloat()
            val dy = sin(angle).toFloat()
            drawLine(
                color = color,
                start = Offset(cx + dx * rayInner, cy + dy * rayInner),
                end = Offset(cx + dx * rayOuter, cy + dy * rayOuter),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun MoonIcon(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val r = size.minDimension * 0.37f
        val outerCenter = Offset(w * 0.49f, h * 0.52f)
        val cutoutR = size.minDimension * 0.32f
        val cutoutCenter = Offset(w * 0.66f, h * 0.36f)

        val outerPath = Path().apply {
            addOval(
                Rect(
                    left = outerCenter.x - r,
                    top = outerCenter.y - r,
                    right = outerCenter.x + r,
                    bottom = outerCenter.y + r
                )
            )
        }
        val cutoutPath = Path().apply {
            addOval(
                Rect(
                    left = cutoutCenter.x - cutoutR,
                    top = cutoutCenter.y - cutoutR,
                    right = cutoutCenter.x + cutoutR,
                    bottom = cutoutCenter.y + cutoutR
                )
            )
        }
        val crescent = Path.combine(PathOperation.Difference, outerPath, cutoutPath)
        drawPath(path = crescent, color = color)
    }
}
