package com.example.telecomtechnologies.ui.theme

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

private val DarkColorScheme = darkColorScheme(
    primary = BluePrimaryLight,
    onPrimary = Color.White,
    secondary = CyanAccent,
    onSecondary = Color.Black,
    tertiary = BluePrimary,
    background = Navy,
    onBackground = Color(0xFFE6EEF5),
    surface = Slate,
    onSurface = Color(0xFFE6EEF5),
    error = ErrorRed
)

private val LightColorScheme = lightColorScheme(
    primary = BluePrimary,
    onPrimary = Color.White,
    secondary = CyanAccent,
    onSecondary = Color.White,
    tertiary = BluePrimaryLight,
    background = BackgroundLight,
    onBackground = Navy,
    surface = SurfaceLight,
    onSurface = Navy,
    outline = OutlineLight,
    error = ErrorRed
)

@Composable
fun TelecomTechnologiesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Force brand colors for consistency
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}