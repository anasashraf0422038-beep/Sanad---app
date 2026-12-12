package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val SanadLightColorScheme = lightColorScheme(
    primary = SanadDeepTeal,
    onPrimary = Color.White,
    primaryContainer = SanadTurquoiseLight,
    onPrimaryContainer = SanadDeepTeal,
    secondary = SanadTurquoise,
    onSecondary = Color.White,
    secondaryContainer = SanadTurquoiseSoft,
    onSecondaryContainer = SanadDeepTealDark,
    tertiary = SanadGold,
    onTertiary = SanadDeepTealDark,
    tertiaryContainer = SanadGoldLight,
    onTertiaryContainer = SanadGoldDark,
    background = SanadBackground,
    onBackground = SanadTextPrimary,
    surface = SanadSurface,
    onSurface = SanadTextPrimary,
    surfaceVariant = SanadSurfaceVariant,
    onSurfaceVariant = SanadTextSecondary,
    outline = SanadOutline,
    error = SanadError,
    onError = Color.White
)

private val SanadDarkColorScheme = darkColorScheme(
    primary = SanadTurquoise,
    onPrimary = SanadDarkBackground,
    primaryContainer = SanadDeepTeal,
    onPrimaryContainer = Color.White,
    secondary = SanadGold,
    onSecondary = SanadDarkBackground,
    secondaryContainer = SanadDeepTealLight,
    onSecondaryContainer = SanadTurquoiseLight,
    tertiary = SanadGold,
    onTertiary = SanadDarkBackground,
    tertiaryContainer = Color(0xFF3E2D12),
    onTertiaryContainer = SanadGoldLight,
    background = SanadDarkBackground,
    onBackground = SanadDarkTextPrimary,
    surface = SanadDarkSurface,
    onSurface = SanadDarkTextPrimary,
    surfaceVariant = SanadDarkSurfaceVariant,
    onSurfaceVariant = SanadDarkTextSecondary,
    outline = Color(0xFF285550),
    error = Color(0xFFFF6B6B),
    onError = Color.Black
)

val SanadShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun SanadTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) SanadDarkColorScheme else SanadLightColorScheme

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SanadTypography,
            shapes = SanadShapes,
            content = content
        )
    }
}
