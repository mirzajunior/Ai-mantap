package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class ThemePreference {
    SYSTEM,
    LIGHT,
    DARK
}

private val KaryaLightColorScheme = lightColorScheme(
    primary = TerracottaLight,
    onPrimary = Color.White,
    primaryContainer = TerracottaLightContainer,
    onPrimaryContainer = TerracottaOnContainerLight,
    secondary = PaperInkMuted,
    onSecondary = Color.White,
    secondaryContainer = PaperSurface,
    onSecondaryContainer = PaperInk,
    tertiary = SageLight,
    onTertiary = Color.White,
    tertiaryContainer = SageLightContainer,
    onTertiaryContainer = SageOnContainerLight,
    background = PaperBackground,
    onBackground = PaperInk,
    surface = PaperBackground,
    onSurface = PaperInk,
    surfaceVariant = PaperSurface,
    onSurfaceVariant = PaperInkMuted,
    surfaceContainerLowest = PaperCard,
    surfaceContainerLow = PaperSurfaceLow,
    surfaceContainer = PaperSurface,
    surfaceContainerHigh = PaperSurfaceHigh,
    outline = PaperOutline,
    outlineVariant = PaperOutlineSubtle,
    error = ErrorLight,
    errorContainer = ErrorContainerLight
)

private val KaryaDarkColorScheme = darkColorScheme(
    primary = TerracottaDark,
    onPrimary = Color(0xFF240D05),
    primaryContainer = TerracottaDarkContainer,
    onPrimaryContainer = TerracottaOnContainerDark,
    secondary = CharcoalInkMuted,
    onSecondary = CharcoalBackground,
    secondaryContainer = CharcoalSurface,
    onSecondaryContainer = CharcoalInk,
    tertiary = SageDark,
    onTertiary = Color(0xFF0A2922),
    tertiaryContainer = SageDarkContainer,
    onTertiaryContainer = SageOnContainerDark,
    background = CharcoalBackground,
    onBackground = CharcoalInk,
    surface = CharcoalBackground,
    onSurface = CharcoalInk,
    surfaceVariant = CharcoalSurface,
    onSurfaceVariant = CharcoalInkMuted,
    surfaceContainerLowest = CharcoalCard,
    surfaceContainerLow = CharcoalSurfaceLow,
    surfaceContainer = CharcoalSurface,
    surfaceContainerHigh = CharcoalSurfaceHigh,
    outline = CharcoalOutline,
    outlineVariant = CharcoalOutlineSubtle,
    error = ErrorDark,
    errorContainer = ErrorContainerDark
)

val KaryaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KaryaAiTheme(
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themePreference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }

    MaterialTheme(
        colorScheme = if (darkTheme) KaryaDarkColorScheme else KaryaLightColorScheme,
        typography = KaryaTypography,
        shapes = KaryaShapes,
        content = content
    )
}
