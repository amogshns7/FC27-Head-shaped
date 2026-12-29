package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val FC27DarkColorScheme =
  darkColorScheme(
    primary = PitchVolt,
    onPrimary = OnVolt,
    primaryContainer = PitchVoltContainer,
    onPrimaryContainer = PitchVolt,
    secondary = ChampionsCyan,
    onSecondary = PitchVoid,
    secondaryContainer = ChampionsContainer,
    onSecondaryContainer = ChampionsCyan,
    tertiary = TrophyGold,
    onTertiary = PitchVoid,
    tertiaryContainer = TrophyContainer,
    onTertiaryContainer = TrophyGold,
    error = GoalCrimson,
    onError = BroadcastWhite,
    errorContainer = GoalCrimsonContainer,
    onErrorContainer = GoalCrimson,
    background = PitchVoid,
    onBackground = BroadcastWhite,
    surface = StadiumSlate,
    onSurface = BroadcastWhite,
    surfaceVariant = StadiumCard,
    onSurfaceVariant = BroadcastSilver,
    surfaceContainerLow = StadiumSlate,
    surfaceContainer = StadiumCard,
    surfaceContainerHigh = StadiumCardHigh,
    outline = StadiumBorder,
    outlineVariant = StadiumCardHigh,
  )

val AppShapes =
  Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun PuppetFC27Theme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = FC27DarkColorScheme,
    typography = Typography,
    shapes = AppShapes,
    content = content,
  )
}
