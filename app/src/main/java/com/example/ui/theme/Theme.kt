package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = SecondaryBlueContainer,
    onSecondary = OnSecondaryBlueContainer,
    secondaryContainer = SecondaryBlueContainer,
    onSecondaryContainer = OnSecondaryBlueContainer,
    tertiary = TertiaryPinkContainer,
    onTertiary = OnTertiaryPinkContainer,
    tertiaryContainer = TertiaryPinkContainer,
    onTertiaryContainer = OnTertiaryPinkContainer,
    background = DarkBackground,
    surface = DarkSurface,
    surfaceVariant = DarkSurfaceVariant,
    outline = OutlineVariant
  )

private val LightColorScheme =
  lightColorScheme(
    primary = PrimaryVibrant,
    onPrimary = OnPrimaryVibrant,
    primaryContainer = PrimaryContainerVibrant,
    onPrimaryContainer = OnPrimaryContainerVibrant,
    secondary = SecondaryBlue,
    onSecondary = Color.White,
    secondaryContainer = SecondaryBlueContainer,
    onSecondaryContainer = OnSecondaryBlueContainer,
    tertiary = TertiaryPink,
    onTertiary = Color.White,
    tertiaryContainer = TertiaryPinkContainer,
    onTertiaryContainer = OnTertiaryPinkContainer,
    background = LightBackground,
    surface = LightSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = OnSurfaceVariantText,
    outline = OutlineVariant
  )

@Composable
fun NextGenTripPlannerTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  NextGenTripPlannerTheme(darkTheme = darkTheme, dynamicColor = dynamicColor, content = content)
}
