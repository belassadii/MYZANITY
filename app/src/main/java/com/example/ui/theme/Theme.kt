package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.data.local.ThemeMode

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimaryLight,
    onPrimary = OnEmeraldLight,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = OnEmeraldContainerLight,
    secondary = AmberSecondaryLight,
    onSecondary = OnAmberLight,
    secondaryContainer = AmberContainerLight,
    onSecondaryContainer = OnAmberContainerLight,
    tertiary = SlateTealTertiaryLight,
    onTertiary = OnSlateTealLight,
    tertiaryContainer = SlateTealContainerLight,
    onTertiaryContainer = OnSlateTealContainerLight,
    error = ErrorLight,
    onError = OnErrorLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
    background = AlabasterBackgroundLight,
    onBackground = AlabasterOnBackgroundLight,
    surface = AlabasterSurfaceLight,
    onSurface = AlabasterOnBackgroundLight,
    surfaceVariant = AlabasterSurfaceVariantLight,
    onSurfaceVariant = AlabasterOnSurfaceVariantLight,
    surfaceContainerLow = AlabasterSurfaceContainerLowLight,
    surfaceContainer = AlabasterSurfaceContainerLight,
    surfaceContainerHigh = AlabasterSurfaceContainerHighLight,
    outline = AlabasterOutlineLight,
    outlineVariant = AlabasterOutlineVariantLight
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldPrimaryDark,
    onPrimary = OnEmeraldDark,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = OnEmeraldContainerDark,
    secondary = AmberSecondaryDark,
    onSecondary = OnAmberDark,
    secondaryContainer = AmberContainerDark,
    onSecondaryContainer = OnAmberContainerDark,
    tertiary = SlateTealTertiaryDark,
    onTertiary = OnSlateTealDark,
    tertiaryContainer = SlateTealContainerDark,
    onTertiaryContainer = OnSlateTealContainerDark,
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
    background = PineBackgroundDark,
    onBackground = PineOnBackgroundDark,
    surface = PineSurfaceDark,
    onSurface = PineOnBackgroundDark,
    surfaceVariant = PineSurfaceVariantDark,
    onSurfaceVariant = PineOnSurfaceVariantDark,
    surfaceContainerLow = PineSurfaceContainerLowDark,
    surfaceContainer = PineSurfaceContainerDark,
    surfaceContainerHigh = PineSurfaceContainerHighDark,
    outline = PineOutlineDark,
    outlineVariant = PineOutlineVariantDark
)

val MizaniyatiShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun MizaniyatiTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = MizaniyatiTypography,
        shapes = MizaniyatiShapes,
        content = content
    )
}
