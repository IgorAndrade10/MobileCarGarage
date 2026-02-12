package com.example.MyCarGarage.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    onPrimary = Color.White,
    primaryContainer = Color(0xFF680000),
    onPrimaryContainer = Color(0xFFFFDAD4),
    secondary = ChromeSilver,
    onSecondary = Charcoal,
    secondaryContainer = Asphalt,
    onSecondaryContainer = Color.White,
    background = Charcoal,
    onBackground = Color.White,
    surface = Color(0xFF252525),
    onSurface = Color.White,
    surfaceVariant = Asphalt,
    onSurfaceVariant = ChromeSilver,

    outline = Color(0xFF8A9398),
    error = Color(0xFFCF6679),
    onError = Color.Black
)

private val LightColorScheme = lightColorScheme(
    primary = RacingRed,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDAD4),

    secondary = Asphalt,
    onSecondary = Color.White,

    background = Color(0xFFF5F5F5),
    surface = Color.White,
    surfaceVariant = Color(0xFFE1E2E1),

    outline = Color(0xFF747775),
    error = Color(0xFFBA1A1A)
)
@Composable
fun MyCarGarageTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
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
        content = content
    )
}