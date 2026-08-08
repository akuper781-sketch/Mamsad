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

private val MamsadLightColorScheme = lightColorScheme(
    primary = OrangePrimary,
    onPrimary = Color.White,
    primaryContainer = OrangePrimaryContainer,
    onPrimaryContainer = Color(0xFF3E1000),
    secondary = AmberSecondary,
    onSecondary = Color.Black,
    secondaryContainer = AmberSecondaryContainer,
    tertiary = TealAccent,
    tertiaryContainer = TealAccentContainer,
    background = SurfaceLight,
    onBackground = OnSurfaceLight,
    surface = Color.White,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight
)

private val MamsadDarkColorScheme = darkColorScheme(
    primary = Color(0xFFFF8A65),
    onPrimary = Color.Black,
    primaryContainer = Color(0xFFD84315),
    secondary = AmberSecondary,
    background = Color(0xFF1E1A18),
    onBackground = Color(0xFFEDE7E3),
    surface = Color(0xFF2B2623),
    onSurface = Color(0xFFEDE7E3)
)

@Composable
fun MamsadTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Use our signature warm brand theme by default
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> MamsadDarkColorScheme
        else -> MamsadLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

