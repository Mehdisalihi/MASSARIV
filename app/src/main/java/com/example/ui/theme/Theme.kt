package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

import androidx.compose.ui.graphics.Color

private val DarkColorScheme =
  darkColorScheme(
    primary = SleekDarkPrimary,
    secondary = SleekDarkSecondary,
    tertiary = SleekLightAccent,
    background = SleekDarkBg,
    surface = SleekDarkSurface,
    onPrimary = Color.Black,
    onSecondary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White,
    outline = SleekDarkBorder
  )

private val LightColorScheme =
  lightColorScheme(
    primary = SleekPrimary,
    secondary = SleekNavy,
    tertiary = SleekLightAccent,
    background = SleekBg,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = SleekTextDark,
    onBackground = SleekTextDark,
    onSurface = SleekTextDark,
    outline = SleekBorder
  )

private val HighContrastColorScheme =
  darkColorScheme(
    primary = Color(0xFFFFFF00), // High-visibility fluorescent Yellow
    secondary = Color(0xFF00FFFF), // High-visibility fluorescent Cyan
    tertiary = Color(0xFFFF00FF), // High-visibility fluorescent Magenta
    background = Color.Black,
    surface = Color.Black,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onBackground = Color.White,
    onSurface = Color.White,
    outline = Color.White
  )

@Composable
fun MyApplicationTheme(
  themeStr: String = "Dark",
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when (themeStr) {
      "Light" -> LightColorScheme
      "Contrast" -> HighContrastColorScheme
      else -> DarkColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
