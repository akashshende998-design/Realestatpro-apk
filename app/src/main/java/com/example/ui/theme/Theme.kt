package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val EstateLightColorScheme =
  lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldTint,
    onPrimaryContainer = EmeraldDeep,
    secondary = ChampagneGold,
    onSecondary = Color.White,
    secondaryContainer = ChampagneLight,
    onSecondaryContainer = ChampagneDark,
    tertiary = EmeraldMedium,
    onTertiary = Color.White,
    background = IvoryBackground,
    onBackground = SlateInk,
    surface = IvorySurface,
    onSurface = SlateInk,
    surfaceVariant = WarmStone,
    onSurfaceVariant = SlateMuted,
    outline = OutlineStone,
    error = DangerRed,
    onError = Color.White,
  )

private val EstateDarkColorScheme =
  darkColorScheme(
    primary = EmeraldMint,
    onPrimary = EmeraldDeep,
    primaryContainer = EmeraldPrimary,
    onPrimaryContainer = EmeraldTint,
    secondary = ChampagneGold,
    onSecondary = ChampagneDark,
    secondaryContainer = Color(0xFF473510),
    onSecondaryContainer = ChampagneLight,
    tertiary = EmeraldTint,
    onTertiary = EmeraldDeep,
    background = DarkBackground,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkMuted,
    outline = DarkOutline,
    error = Color(0xFFF28B82),
    onError = Color(0xFF4A0E09),
  )

val EstateShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun EstateProTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) EstateDarkColorScheme else EstateLightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = EstateTypography,
    shapes = EstateShapes,
    content = content,
  )
}
