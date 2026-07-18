package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = LogiBlueContainer,
    onPrimary = OnLogiBlueContainer,
    primaryContainer = LogiBlue,
    onPrimaryContainer = OnLogiBlue,
    secondary = LogiMutedText,
    background = LogiDarkText,
    surface = LogiMutedText,
    onBackground = LogiBackground,
    onSurface = LogiBackground,
    outline = LogiGrayOutline,
    outlineVariant = LogiLightGrayBorder
)

private val LightColorScheme = lightColorScheme(
    primary = LogiBlue,
    onPrimary = OnLogiBlue,
    primaryContainer = LogiBlueContainer,
    onPrimaryContainer = OnLogiBlueContainer,
    secondary = LogiMutedText,
    background = LogiBackground,
    surface = LogiSurface,
    onBackground = LogiDarkText,
    onSurface = LogiDarkText,
    outline = LogiGrayOutline,
    outlineVariant = LogiLightGrayBorder
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Desabilitamos dynamicColor por padrão para garantir consistência estética com o "Professional Polish"
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
