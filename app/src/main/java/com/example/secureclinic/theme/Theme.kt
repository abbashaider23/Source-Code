package com.example.secureclinic.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme =
  darkColorScheme(
    primary = MedicalBlue,
    onPrimary = MedicalWhite,
    primaryContainer = MedicalBlueDark,
    onPrimaryContainer = MedicalBlueLight,
    secondary = MedicalGreen,
    onSecondary = MedicalWhite,
    background = MedicalGrayDark,
    surface = MedicalGrayDark,
    onBackground = MedicalWhite,
    onSurface = MedicalWhite,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = MedicalBlue,
    onPrimary = MedicalWhite,
    primaryContainer = MedicalBlueLight,
    onPrimaryContainer = MedicalBlueDark,
    secondary = MedicalGreen,
    onSecondary = MedicalWhite,
    background = MedicalBlueLight,
    surface = MedicalWhite,
    onBackground = MedicalBlueDark,
    onSurface = MedicalBlueDark,
    surfaceVariant = MedicalGrayLight,
    onSurfaceVariant = MedicalGrayDark,
  )

@Composable
fun SecureClinicTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

