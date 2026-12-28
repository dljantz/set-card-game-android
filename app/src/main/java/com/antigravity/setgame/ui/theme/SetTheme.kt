package com.antigravity.setgame.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.antigravity.setgame.model.CardColor

@Immutable
data class SetCardPalette(
    val red: Color,
    val green: Color,
    val purple: Color,
    val colorNames: Map<CardColor, String>,
    val tableBackground: Color,
    val cardSurface: Color,
    val cardBorder: Color,
    val selectedBorder: Color,
    val selectedTint: Color,
    val hintBorder: Color,
    val hintTint: Color,
    val validBorder: Color,
    val validTint: Color,
    val errorBorder: Color,
    val errorTint: Color,
    val hudSurface: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val isDark: Boolean
) {
    fun colorFor(cardColor: CardColor): Color = when (cardColor) {
        CardColor.RED -> red
        CardColor.GREEN -> green
        CardColor.PURPLE -> purple
    }

    fun nameFor(cardColor: CardColor): String = colorNames[cardColor] ?: cardColor.label
}

private val StandardColorNames = mapOf(
    CardColor.RED to "Red",
    CardColor.GREEN to "Green",
    CardColor.PURPLE to "Purple"
)

private val ColorblindColorNames = mapOf(
    CardColor.RED to "Orange",
    CardColor.GREEN to "Blue",
    CardColor.PURPLE to "Magenta"
)

private val LightStandardPalette = SetCardPalette(
    red = Color(0xFFD92D3A),
    green = Color(0xFF15803D),
    purple = Color(0xFF7C3AED),
    colorNames = StandardColorNames,
    tableBackground = Color(0xFFEEF1F6),
    cardSurface = Color(0xFFFFFFFF),
    cardBorder = Color(0xFFD8DEE9),
    selectedBorder = Color(0xFF2563EB),
    selectedTint = Color(0xFFEFF6FF),
    hintBorder = Color(0xFFD97706),
    hintTint = Color(0xFFFFFBEB),
    validBorder = Color(0xFF16A34A),
    validTint = Color(0xFFF0FDF4),
    errorBorder = Color(0xFFDC2626),
    errorTint = Color(0xFFFEF2F2),
    hudSurface = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF111827),
    textSecondary = Color(0xFF64748B),
    isDark = false
)

private val DarkStandardPalette = SetCardPalette(
    red = Color(0xFFFF5C6C),
    green = Color(0xFF2DD481),
    purple = Color(0xFFB084FF),
    colorNames = StandardColorNames,
    tableBackground = Color(0xFF0F141C),
    cardSurface = Color(0xFF1C2330),
    cardBorder = Color(0xFF2E3748),
    selectedBorder = Color(0xFF60A5FA),
    selectedTint = Color(0xFF1E2D45),
    hintBorder = Color(0xFFFBBF24),
    hintTint = Color(0xFF2F2716),
    validBorder = Color(0xFF34D399),
    validTint = Color(0xFF132B24),
    errorBorder = Color(0xFFF87171),
    errorTint = Color(0xFF331B1E),
    hudSurface = Color(0xFF171D28),
    textPrimary = Color(0xFFF1F5F9),
    textSecondary = Color(0xFF94A3B8),
    isDark = true
)

private val LightColorblindPalette = LightStandardPalette.copy(
    red = Color(0xFFD55E00),
    green = Color(0xFF0072B2),
    purple = Color(0xFF9E1F63),
    colorNames = ColorblindColorNames,
    selectedBorder = Color(0xFF111827),
    selectedTint = Color(0xFFF1F5F9)
)

private val DarkColorblindPalette = DarkStandardPalette.copy(
    red = Color(0xFFFF8A3D),
    green = Color(0xFF38BDF8),
    purple = Color(0xFFF472B6),
    colorNames = ColorblindColorNames,
    selectedBorder = Color(0xFFF8FAFC),
    selectedTint = Color(0xFF283244)
)

val LocalSetPalette = staticCompositionLocalOf { LightStandardPalette }

@Composable
fun SetTheme(
    darkTheme: Boolean,
    colorblindPalette: Boolean,
    content: @Composable () -> Unit
) {
    val palette = when {
        darkTheme && colorblindPalette -> DarkColorblindPalette
        darkTheme -> DarkStandardPalette
        colorblindPalette -> LightColorblindPalette
        else -> LightStandardPalette
    }

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = palette.selectedBorder,
            onPrimary = if (colorblindPalette) Color(0xFF0F172A) else Color(0xFF0B1120),
            background = palette.tableBackground,
            onBackground = palette.textPrimary,
            surface = palette.hudSurface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.cardSurface,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.cardBorder,
            error = palette.errorBorder
        )
    } else {
        lightColorScheme(
            primary = palette.selectedBorder,
            onPrimary = Color.White,
            background = palette.tableBackground,
            onBackground = palette.textPrimary,
            surface = palette.hudSurface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.cardSurface,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.cardBorder,
            error = palette.errorBorder
        )
    }

    CompositionLocalProvider(LocalSetPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
