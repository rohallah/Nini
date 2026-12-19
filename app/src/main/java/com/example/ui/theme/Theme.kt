package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.data.local.model.AppThemeMode

private val LightColorScheme = lightColorScheme(
    primary = SkyPrimary,
    onPrimary = OnSkyPrimary,
    primaryContainer = SkyPrimaryContainer,
    onPrimaryContainer = OnSkyPrimaryContainer,
    secondary = LavenderSecondary,
    onSecondary = OnLavenderSecondary,
    secondaryContainer = LavenderSecondaryContainer,
    onSecondaryContainer = OnLavenderSecondaryContainer,
    tertiary = SoftPinkTertiary,
    onTertiary = OnSoftPinkTertiary,
    tertiaryContainer = SoftPinkContainer,
    onTertiaryContainer = OnSoftPinkContainer,
    background = CloudBackground,
    onBackground = OnCloudBackground,
    surface = PureWhiteSurface,
    onSurface = OnPureWhiteSurface,
    surfaceVariant = SoftSurfaceVariant,
    onSurfaceVariant = OnSoftSurfaceVariant,
    outline = SoftOutline,
    outlineVariant = SoftOutline
)

private val DarkColorScheme = darkColorScheme(
    primary = NightSkyPrimary,
    onPrimary = OnNightSkyPrimary,
    primaryContainer = NightSkyPrimaryContainer,
    onPrimaryContainer = OnNightSkyPrimaryContainer,
    secondary = NightLavenderSecondary,
    onSecondary = OnNightLavenderSecondary,
    secondaryContainer = NightLavenderContainer,
    onSecondaryContainer = OnNightLavenderContainer,
    tertiary = NightPinkTertiary,
    onTertiary = OnNightPinkTertiary,
    tertiaryContainer = NightPinkContainer,
    onTertiaryContainer = OnNightPinkContainer,
    background = NightBackground,
    onBackground = OnNightBackground,
    surface = NightSurface,
    onSurface = OnNightSurface,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = OnNightSurfaceVariant,
    outline = NightOutline,
    outlineVariant = NightOutline
)

val BabySleepShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun BabySleepYaarTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val useDarkTheme = when (themeMode) {
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    MaterialTheme(
        colorScheme = if (useDarkTheme) DarkColorScheme else LightColorScheme,
        typography = BabySleepTypography,
        shapes = BabySleepShapes,
        content = content
    )
}
