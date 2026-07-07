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

private val DarkColorScheme = darkColorScheme(
    primary = MinPrimaryDark,
    onPrimary = Color.Black,
    primaryContainer = MinPrimaryContainerDark,
    onPrimaryContainer = MinPrimaryDark,
    secondary = MinSecondaryDark,
    onSecondary = Color.Black,
    background = MinBgDark,
    onBackground = MinTextLight,
    surface = MinCardDark,
    onSurface = MinTextLight,
    outline = MinBorderDark
)

private val LightColorScheme = lightColorScheme(
    primary = MinPrimary,
    onPrimary = Color.White,
    primaryContainer = MinPrimaryContainer,
    onPrimaryContainer = MinPrimary,
    secondary = MinSecondary,
    onSecondary = Color.White,
    secondaryContainer = MinSecondaryContainer,
    onSecondaryContainer = MinSecondary,
    background = MinBg,
    onBackground = MinTextDark,
    surface = Color.White,
    onSurface = MinTextDark,
    outline = MinBorder
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Set dynamic color to false by default so our gorgeous brand palette is visible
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
