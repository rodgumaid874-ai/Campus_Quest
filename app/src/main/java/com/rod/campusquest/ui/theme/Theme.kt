package com.rod.campusquest.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Mapping your colors to the Dark Theme
private val DarkColorScheme = darkColorScheme(
    primary = QuestCrimson,
    secondary = QuestGold,
    background = DarkBackground,
    surface = DarkSurface,
    onPrimary = OnDarkText,
    onBackground = OnDarkText
)

// Mapping your colors to the Light Theme
private val LightColorScheme = lightColorScheme(
    primary = QuestCrimson,
    secondary = QuestGold,
    background = LightBackground,
    surface = LightSurface,
    onPrimary = OnLightText,
    onBackground = OnLightText
)

@Composable
fun CampusQuestTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Select which palette to use
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography, // Uses definitions from Type.kt
        content = content
    )
}