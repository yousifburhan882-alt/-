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

private val LightColors = lightColorScheme(
    primary = NamiTealDeep,
    onPrimary = Color.White,
    primaryContainer = NamiTealContainer,
    onPrimaryContainer = NamiTealInk,
    secondary = NamiRoseDeep,
    onSecondary = Color.White,
    secondaryContainer = NamiRoseContainer,
    onSecondaryContainer = Color(0xFF5A112A),
    tertiary = NamiMauve,
    onTertiary = Color.White,
    tertiaryContainer = NamiMauveContainer,
    onTertiaryContainer = Color(0xFF3E2336),
    background = PaperLight,
    onBackground = InkDark,
    surface = SurfaceLight,
    onSurface = InkDark,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = InkMuted,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,
    error = UrgentRed,
    onError = Color.White,
    errorContainer = UrgentRedContainer,
    onErrorContainer = Color(0xFF5A112A)
)

private val DarkColors = darkColorScheme(
    primary = NamiTealLight,
    onPrimary = NamiTealInk,
    primaryContainer = NamiTealContainerDark,
    onPrimaryContainer = NamiTealLight,
    secondary = NamiRoseLight,
    onSecondary = Color(0xFF4A1024),
    secondaryContainer = NamiRoseContainerDark,
    onSecondaryContainer = NamiRoseLight,
    tertiary = NamiMauveLight,
    onTertiary = Color(0xFF321B2B),
    tertiaryContainer = NamiMauveContainerDark,
    onTertiaryContainer = NamiMauveLight,
    background = PaperDark,
    onBackground = InkLight,
    surface = SurfaceDark,
    onSurface = InkLight,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = InkMutedDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    error = NamiRoseLight,
    onError = Color(0xFF4A1024),
    errorContainer = NamiRoseContainerDark,
    onErrorContainer = NamiRoseLight
)

val NamiShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NamiTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = NamiTypography,
            shapes = NamiShapes,
            content = content
        )
    }
}
