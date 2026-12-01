package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LuminaDarkColorScheme = darkColorScheme(
    primary = LuminaPrimaryAccent,
    onPrimary = LuminaTextPrimary,
    primaryContainer = LuminaPrimaryAccent.copy(alpha = 0.2f),
    onPrimaryContainer = LuminaTextPrimary,
    secondary = LuminaSecondaryAccent,
    onSecondary = LuminaBgPrimary,
    secondaryContainer = LuminaSecondaryAccent.copy(alpha = 0.18f),
    onSecondaryContainer = LuminaSecondaryAccent,
    tertiary = LuminaGold,
    onTertiary = LuminaBgPrimary,
    background = LuminaBgPrimary,
    onBackground = LuminaTextPrimary,
    surface = LuminaBgSecondary,
    onSurface = LuminaTextPrimary,
    surfaceVariant = LuminaCardBg,
    onSurfaceVariant = LuminaTextSecondary,
    surfaceContainerLowest = LuminaBgPrimary,
    surfaceContainerLow = LuminaBgSecondary,
    surfaceContainer = LuminaCardBg,
    surfaceContainerHigh = LuminaCardElevated,
    surfaceContainerHighest = LuminaCardElevated,
    outline = LuminaBorder,
    outlineVariant = LuminaBorder.copy(alpha = 0.6f),
    error = LuminaError,
    onError = LuminaTextPrimary
)

val LuminaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun LuminaTheme(
    isArabic: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LuminaDarkColorScheme,
        typography = luminaTypography(isArabic = isArabic),
        shapes = LuminaShapes,
        content = content
    )
}
