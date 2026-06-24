package com.safewifi.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.safewifi.app.core.settings.BarrierFreeSettings

private val NormalColorScheme = lightColorScheme(
    primary = Color(0xFF0B5FE8),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE7F0FF),
    onPrimaryContainer = Color(0xFF062D6D),
    secondary = Color(0xFF11884A),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE4F7EC),
    tertiary = Color(0xFFEF8A00),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFF2D8),
    error = Color(0xFFD32F2F),
    background = Color(0xFFF6FAFF),
    onBackground = Color(0xFF172033),
    surface = Color.White,
    onSurface = Color(0xFF172033),
    surfaceVariant = Color(0xFFF0F4FA),
    onSurfaceVariant = Color(0xFF5B667A),
    outline = Color(0xFFBBC7D6),
    outlineVariant = Color(0xFFE0E7F0)
)

private val HighContrastColorScheme = lightColorScheme(
    primary = Color.Black,
    onPrimary = Color.White,
    primaryContainer = Color.White,
    onPrimaryContainer = Color.Black,
    secondary = Color(0xFF005A00),
    onSecondary = Color.White,
    tertiary = Color(0xFF8A3A00),
    onTertiary = Color.White,
    background = Color.White,
    onBackground = Color.Black,
    surface = Color.White,
    onSurface = Color.Black,
    surfaceVariant = Color(0xFFF4F4F4),
    onSurfaceVariant = Color.Black,
    outline = Color.Black,
    outlineVariant = Color(0xFF333333),
    error = Color(0xFFB00020)
)

@Composable
fun SafeWifiTheme(
    settings: BarrierFreeSettings,
    content: @Composable () -> Unit
) {
    val scale = if (settings.largeText) 1.18f else 1f
    val typography = Typography(
        headlineLarge = TextStyle(
            fontSize = (30 * scale).sp,
            lineHeight = (38 * scale).sp,
            fontWeight = FontWeight.Bold
        ),
        headlineMedium = TextStyle(
            fontSize = (24 * scale).sp,
            lineHeight = (32 * scale).sp,
            fontWeight = FontWeight.Bold
        ),
        titleLarge = TextStyle(
            fontSize = (21 * scale).sp,
            lineHeight = (28 * scale).sp,
            fontWeight = FontWeight.Bold
        ),
        titleMedium = TextStyle(
            fontSize = (18 * scale).sp,
            lineHeight = (25 * scale).sp,
            fontWeight = FontWeight.SemiBold
        ),
        bodyLarge = TextStyle(
            fontSize = (16 * scale).sp,
            lineHeight = (24 * scale).sp
        ),
        bodyMedium = TextStyle(
            fontSize = (14 * scale).sp,
            lineHeight = (21 * scale).sp
        ),
        labelLarge = TextStyle(
            fontSize = (14 * scale).sp,
            lineHeight = (19 * scale).sp,
            fontWeight = FontWeight.SemiBold
        )
    )

    MaterialTheme(
        colorScheme = if (settings.highContrast) HighContrastColorScheme else NormalColorScheme,
        typography = typography,
        content = content
    )
}
