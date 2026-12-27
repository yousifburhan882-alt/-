package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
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

private val LightColors = lightColorScheme(
    primary = NamiTealDeep,
    onPrimary = Color.White,
    primaryContainer = NamiTealContainer,
    onPrimaryContainer = NamiTealInk,
    secondary = NamiRose,
    onSecondary = Color.White,
    secondaryContainer = NamiRoseContainer,
    onSecondaryContainer = NamiRoseDeep,
    tertiary = NamiMauve,
    onTertiary = Color.White,
    tertiaryContainer = NamiMauveContainer,
    onTertiaryContainer = Color(0xFF4F3147),
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant
)

private val DarkColors = darkColorScheme(
    primary = DarkTeal,
    onPrimary = Color(0xFF0A2427),
    primaryContainer = DarkTealContainer,
    onPrimaryContainer = Color(0xFFC5EEF1),
    secondary = DarkRose,
    onSecondary = Color(0xFF3E0A1D),
    secondaryContainer = DarkRoseContainer,
    onSecondaryContainer = Color(0xFFFFD8E4),
    tertiary = NamiMauveSoft,
    onTertiary = Color(0xFF351F30),
    tertiaryContainer = DarkMauveContainer,
    onTertiaryContainer = Color(0xFFF3DEEC),
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant
)

val NamiShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NamiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors
    // Entire app is Sorani Kurdish (RTL)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colors,
            typography = NamiTypography,
            shapes = NamiShapes,
            content = content
        )
    }
}
