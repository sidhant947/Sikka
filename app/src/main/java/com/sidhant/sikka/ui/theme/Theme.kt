package com.sidhant.sikka.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Mint,
    onPrimary = PopBlack,
    primaryContainer = Color(0xFF052F1B),
    onPrimaryContainer = Mint,
    secondary = PaidGreen,
    onSecondary = PureWhite,
    secondaryContainer = Color(0xFF083822),
    onSecondaryContainer = PureWhite,
    tertiary = Sunshine,
    onTertiary = PopBlack,
    tertiaryContainer = Color(0xFF3D1905),
    onTertiaryContainer = Sunshine,
    error = PinkPong,
    onError = PopBlack,
    errorContainer = Color(0xFF3D0814),
    onErrorContainer = PinkPong,
    background = PopBlack,
    onBackground = PureWhite,
    surface = DarkSurface,
    onSurface = PureWhite,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFA1A1AA),
    outline = DarkOutline,
    outlineVariant = Color(0xFF262626)
)

private val LightColorScheme = lightColorScheme(
    primary = PaidGreen,
    onPrimary = PureWhite,
    primaryContainer = Color(0xFFE6F9F0),
    onPrimaryContainer = Color(0xFF004D28),
    secondary = Sunshine,
    onSecondary = PureWhite,
    secondaryContainer = Color(0xFFFFF0E8),
    onSecondaryContainer = Color(0xFF7A2E05),
    tertiary = Mint,
    onTertiary = PopBlack,
    tertiaryContainer = Color(0xFFD6FFE9),
    onTertiaryContainer = Color(0xFF004021),
    error = PinkPong,
    onError = PureWhite,
    errorContainer = Color(0xFFFFEBF0),
    onErrorContainer = Color(0xFF800726),
    background = PureWhite,
    onBackground = PopBlack,
    surface = PureWhite,
    onSurface = PopBlack,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = Color(0xFF52525B),
    outline = LightOutline,
    outlineVariant = Color(0xFFEEEEEE)
)

@Composable
fun SikkaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
