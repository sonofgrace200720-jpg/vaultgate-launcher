package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val OledColorScheme = darkColorScheme(
    primary = CyberNeonGreen,
    onPrimary = OledBlack,
    primaryContainer = CardDark,
    onPrimaryContainer = CyberNeonGreen,
    secondary = CyberCyan,
    onSecondary = OledBlack,
    secondaryContainer = CardDark,
    onSecondaryContainer = CyberCyan,
    tertiary = TorPurple,
    onTertiary = OledBlack,
    background = OledBlack,
    onBackground = TextPrimaryDark,
    surface = OledBlack,
    onSurface = TextPrimaryDark,
    surfaceVariant = CardDark,
    onSurfaceVariant = TextSecondaryDark,
    outline = CardBorderDark,
    error = AlertCrimson,
    onError = Color.White
)

private val CharcoalColorScheme = darkColorScheme(
    primary = CyberNeonGreen,
    onPrimary = OledBlack,
    primaryContainer = CardDark,
    onPrimaryContainer = CyberNeonGreen,
    secondary = CyberCyan,
    onSecondary = OledBlack,
    tertiary = TorPurple,
    background = DarkCharcoal,
    onBackground = TextPrimaryDark,
    surface = DarkCharcoal,
    onSurface = TextPrimaryDark,
    surfaceVariant = CardDark,
    onSurfaceVariant = TextSecondaryDark,
    outline = CardBorderDark,
    error = AlertCrimson,
    onError = Color.White
)

@Composable
fun PrivacyLauncherTheme(
    isPureBlackOled: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (isPureBlackOled) OledColorScheme else CharcoalColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    PrivacyLauncherTheme(isPureBlackOled = true, content = content)
}
