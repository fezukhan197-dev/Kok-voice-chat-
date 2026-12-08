package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val KokDarkColorScheme = darkColorScheme(
    primary = KokRoyalBlue,
    onPrimary = Color.White,
    primaryContainer = KokSurfaceElevated,
    onPrimaryContainer = KokTextPrimary,
    secondary = KokElectricViolet,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF2B1E5C),
    onSecondaryContainer = Color(0xFFE9D5FF),
    tertiary = KokNeonCyan,
    onTertiary = KokObsidian,
    tertiaryContainer = Color(0xFF0A3248),
    onTertiaryContainer = KokNeonCyan,
    background = KokObsidian,
    onBackground = KokTextPrimary,
    surface = KokDeepNavy,
    onSurface = KokTextPrimary,
    surfaceVariant = KokSurfaceCard,
    onSurfaceVariant = KokTextSecondary,
    outline = KokSurfaceBorder,
    outlineVariant = Color(0xFF1F2A52),
    error = KokErrorCoral,
    onError = Color.White
)

val KokShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun KokVoiceChatTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = KokDarkColorScheme,
        typography = KokTypography,
        shapes = KokShapes,
        content = content
    )
}
