package com.asciidreams.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.asciidreams.app.data.UiAccent

object TerminalColors {
    val Background = Color(0xFF050806)
    val Surface = Color(0xFF0C120E)
    val SurfaceElevated = Color(0xFF121B15)
    val Border = Color(0xFF1E2E24)
    val TextPrimary = Color(0xFFEAF5EE)
    val TextSecondary = Color(0xFF8CA396)
    val Danger = Color(0xFFFF5A6E)
}

private val AppTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        letterSpacing = 0.5.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        letterSpacing = 0.4.sp
    )
)

@Composable
fun AsciiDreamsTheme(
    accent: UiAccent = UiAccent.TERMINAL_GREEN,
    content: @Composable () -> Unit
) {
    val primary = Color(accent.primaryHex)
    val secondary = Color(accent.secondaryHex)
    val colorScheme = darkColorScheme(
        primary = primary,
        onPrimary = Color(0xFF031208),
        secondary = secondary,
        onSecondary = Color(0xFF031208),
        background = TerminalColors.Background,
        onBackground = TerminalColors.TextPrimary,
        surface = TerminalColors.Surface,
        onSurface = TerminalColors.TextPrimary,
        surfaceVariant = TerminalColors.SurfaceElevated,
        onSurfaceVariant = TerminalColors.TextSecondary,
        outline = TerminalColors.Border,
        error = TerminalColors.Danger
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
