package com.nedaluof.qurany.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
  primary = EmeraldLight,
  onPrimary = Color.White,
  secondary = GoldAccent,
  onSecondary = Color(0xFF1A1508),
  tertiary = GoldAccent,
  background = DarkBackground,
  onBackground = DarkTextPrimary,
  surface = DarkCardSurface,
  onSurface = DarkTextPrimary,
  surfaceVariant = Color(0xFF21322B),
  onSurfaceVariant = Color(0xFFC2CCC7)
)

private val LightColorScheme = lightColorScheme(
  primary = EmeraldPrimary,
  onPrimary = Color.White,
  secondary = GoldAccent,
  onSecondary = Color.White,
  tertiary = GoldAccent,
  background = CreamBackground,
  onBackground = LightTextPrimary,
  surface = LightCardSurface,
  onSurface = LightTextPrimary,
  surfaceVariant = Color(0xFFEBE7DC),
  onSurfaceVariant = Color(0xFF4A5752)
)

@Composable
fun QuranyTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as Activity).window
      window.statusBarColor = colorScheme.primary.toArgb()
      WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
    }
  }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}
