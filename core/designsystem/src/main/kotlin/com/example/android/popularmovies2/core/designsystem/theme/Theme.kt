package com.example.android.popularmovies2.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Single dark scheme: the app has always been dark blue-grey with light-green text and a teal
// accent, independent of the system theme.
private val PopularMoviesColorScheme = darkColorScheme(
    primary = TealAccent,
    onPrimary = Color.Black,
    secondary = LightGreen,
    onSecondary = Color.Black,
    background = BlueGrey900,
    onBackground = LightGreen,
    surface = BlueGrey900,
    onSurface = LightGreen,
    surfaceVariant = BlueGrey800,
    onSurfaceVariant = LightGreen,
    surfaceContainer = BlueGrey800,
    surfaceContainerHigh = BlueGrey800,
    outlineVariant = BlueGrey800,
)

@Composable
fun PopularMoviesTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PopularMoviesColorScheme,
        typography = PopularMoviesTypography,
        content = content,
    )
}
