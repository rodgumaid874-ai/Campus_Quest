package com.rod.campusquest.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Literal tones that only exist inside the scheme.
private val DarkOnSecondary = Color(0xFF17120A)
private val DarkSecondaryContainer = Color(0xFF3A2B08)
private val LightPrimaryContainer = Color(0xFFFFE9EA)
private val LightSecondaryContainer = Color(0xFFFFF4DC)
private val LightOnSecondaryContainer = Color(0xFF6B4E00)

private val DarkColorScheme = darkColorScheme(
    primary = QuestMaroon,
    onPrimary = OnDark,
    primaryContainer = QuestMaroonDeep,
    onPrimaryContainer = OnDark,
    secondary = QuestGold,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = QuestGold,
    tertiary = QuestGreen,
    onTertiary = OnDark,
    background = DarkBackground,
    onBackground = OnDark,
    surface = DarkSurface,
    onSurface = OnDark,
    surfaceVariant = DarkSurfaceMuted,
    onSurfaceVariant = OnDarkMuted,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurfaceMuted,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = HeartsRed,
    onError = OnDark
)

private val LightColorScheme = lightColorScheme(
    primary = QuestMaroon,
    onPrimary = Color.White,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = QuestMaroonDeep,
    secondary = QuestGold,
    onSecondary = DarkOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = QuestGreen,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = OnLight,
    surface = LightSurface,
    onSurface = OnLight,
    surfaceVariant = LightSurfaceMuted,
    onSurfaceVariant = OnLightMuted,
    surfaceContainer = LightSurface,
    surfaceContainerHigh = LightSurfaceMuted,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = HeartsRed,
    onError = Color.White
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CampusQuestTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
