package com.example.zeroallergens.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

val LocalAllergenStatusColors = staticCompositionLocalOf { LightAllergenStatusColors }

object AllergenTheme {
    val statusColors: AllergenStatusColors
        @Composable
        @ReadOnlyComposable
        get() = LocalAllergenStatusColors.current
}

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF289672),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1B4D3E),
    onPrimaryContainer = Color(0xFFA3E5CB),
    secondary = Color(0xFF81C784),
    onSecondary = Color(0xFF003912),
    secondaryContainer = Color(0xFF1B4324),
    onSecondaryContainer = Color(0xFFA5D6A7),
    tertiary = Pink80,
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    surfaceVariant = Color(0xFF2A2D2B),
    onBackground = Color(0xFFE6E1E5),
    onSurface = Color(0xFFE6E1E5),
    onSurfaceVariant = Color(0xFFCAC4D0),
    outline = Color(0xFF5A605D),
    outlineVariant = Color(0xFF383C3A)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF1E6F5C),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD4EBE2),
    onPrimaryContainer = Color(0xFF0A3B30),
    secondary = Color(0xFF2E7D32),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD7EED8),
    onSecondaryContainer = Color(0xFF0D3812),
    tertiary = Pink40,
    background = Color(0xFFF8F9FA),
    surface = Color.White,
    surfaceVariant = Color(0xFFF1F5F2),
    onBackground = Color(0xFF1A1C1E),
    onSurface = Color(0xFF1A1C1E),
    onSurfaceVariant = Color(0xFF49554F),
    outline = Color(0xFF707973),
    outlineVariant = Color(0xFFE2E8E4)
)

@Composable
fun ZeroAllergensTheme(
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

    val allergenStatusColors = if (darkTheme) DarkAllergenStatusColors else LightAllergenStatusColors

    CompositionLocalProvider(LocalAllergenStatusColors provides allergenStatusColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
