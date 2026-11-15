package com.example.marioneduapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Colours used by Material 3 in light mode.
private val AdventureLightColorScheme = lightColorScheme(
    primary = AdventurePurple,
    onPrimary = Color.White,
    primaryContainer = AdventureLightLavender,
    onPrimaryContainer = AdventureDarkPurple,

    secondary = AdventureGreen,
    onSecondary = Color.White,
    secondaryContainer = AdventureMint,
    onSecondaryContainer = AdventureGreen,

    tertiary = AdventureBlue,

    background = AdventureLightBackground,
    onBackground = AdventureLightText,

    surface = AdventureLightSurface,
    onSurface = AdventureLightText,
    surfaceVariant = AdventureLightLavender,
    onSurfaceVariant = AdventureLightSecondaryText,

    error = Color(0xFFB3261E)
)

// Colours used by Material 3 in dark mode.
private val AdventureDarkColorScheme = darkColorScheme(
    primary = AdventureDarkPrimary,
    onPrimary = AdventureDarkBackground,
    primaryContainer = AdventureDarkPurple,
    onPrimaryContainer = AdventureDarkText,

    secondary = AdventureMint,
    onSecondary = AdventureGreen,
    secondaryContainer = AdventureGreen,
    onSecondaryContainer = AdventureDarkText,

    tertiary = AdventureBlue,

    background = AdventureDarkBackground,
    onBackground = AdventureDarkText,

    surface = AdventureDarkSurface,
    onSurface = AdventureDarkText,
    surfaceVariant = AdventureDarkSurface,
    onSurfaceVariant = AdventureDarkSecondaryText,

    error = Color(0xFFFFB4AB)
)

@Composable
fun MarionEduAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        AdventureDarkColorScheme
    } else {
        AdventureLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
