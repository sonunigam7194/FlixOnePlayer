package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = SpotifyGreen,
    onPrimary = SpotifyPureBlack,
    secondary = SpotifyGreen,
    onSecondary = SpotifyPureBlack,
    background = SpotifyBlack,
    onBackground = SpotifyWhite,
    surface = SpotifyDarkGrey,
    onSurface = SpotifyWhite,
    surfaceVariant = SpotifyMediumGrey,
    onSurfaceVariant = SpotifyLightGrey,
    error = Color(0xFFCF6679),
    onError = SpotifyPureBlack
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force dark theme
    dynamicColor: Boolean = false, // Disable dynamic colors to keep signature Spotify theme
    content: @Composable () -> Unit,
) {
    // We always use our custom DarkColorScheme for that strict premium dark look
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
