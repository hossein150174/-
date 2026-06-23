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
    primary = NeonPink,
    secondary = PeachOrange,
    tertiary = PastelPink,
    background = DarkBg,
    surface = CardBg,
    onPrimary = BrightWhite,
    onSecondary = DarkBg,
    onTertiary = DarkBg,
    onBackground = BrightWhite,
    onSurface = TextSecondary,
    surfaceVariant = Color(0xFF231E33),
    onSurfaceVariant = BrightWhite
  )

private val LightColorScheme =
  lightColorScheme(
    primary = NeonPink,
    secondary = PeachOrange,
    tertiary = PastelPink,
    background = Color(0xFFFAF6FC), // Ultra-soft elegant lavender white background
    surface = Color(0xFFFFFFFF),    // Bright immaculate white for surfaces
    onPrimary = Color(0xFFFFFFFF),
    onSecondary = Color(0xFF1E0A28),
    onTertiary = Color(0xFF1E0A28),
    onBackground = Color(0xFF1E0A28), // Dark purple-charcoal text
    onSurface = Color(0xFF2D163D),    // Soft deep violet for high contrast body text
    surfaceVariant = Color(0xFFF1E6F7), // Pale romantic lilac accent fields
    onSurfaceVariant = Color(0xFF2D163D)
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true,
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
