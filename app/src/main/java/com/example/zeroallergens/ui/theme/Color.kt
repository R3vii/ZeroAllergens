package com.example.zeroallergens.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

// Standard Primary Brand Green
val BrandGreenLight = Color(0xFF1E6F5C)
val BrandGreenDark = Color(0xFF289672)

/**
 * Semantyczne kolory statusów alergenów dla motywu jasnego i ciemnego.
 * Zapewnia spójność kolorystyczną w całej aplikacji dla stanów Bezpieczny, Ostrzeżenie i Wykryty Alergen.
 */
data class AllergenStatusColors(
    val safeBg: Color,
    val safeBorder: Color,
    val safeText: Color,
    val safeIcon: Color,

    val warningBg: Color,
    val warningBorder: Color,
    val warningText: Color,
    val warningIcon: Color,

    val dangerBg: Color,
    val dangerBorder: Color,
    val dangerText: Color,
    val dangerIcon: Color,

    val unknownBg: Color,
    val unknownBorder: Color,
    val unknownText: Color,
    val unknownIcon: Color
)

val LightAllergenStatusColors = AllergenStatusColors(
    safeBg = Color(0xFFE8F5E9),
    safeBorder = Color(0xFFA5D6A7),
    safeText = Color(0xFF1B5E20),
    safeIcon = Color(0xFF2E7D32),

    warningBg = Color(0xFFFFF3E0),
    warningBorder = Color(0xFFFFCC80),
    warningText = Color(0xFFBF360C),
    warningIcon = Color(0xFFE65100),

    dangerBg = Color(0xFFFFEBEE),
    dangerBorder = Color(0xFFEF9A9A),
    dangerText = Color(0xFFB71C1C),
    dangerIcon = Color(0xFFC62828),

    unknownBg = Color(0xFFF5F5F5),
    unknownBorder = Color(0xFFBDBDBD),
    unknownText = Color(0xFF424242),
    unknownIcon = Color(0xFF757575)
)

val DarkAllergenStatusColors = AllergenStatusColors(
    safeBg = Color(0xFF1B382B),
    safeBorder = Color(0xFF2E694E),
    safeText = Color(0xFFA5D6A7),
    safeIcon = Color(0xFF81C784),

    warningBg = Color(0xFF3E2818),
    warningBorder = Color(0xFF7A4A24),
    warningText = Color(0xFFFFCC80),
    warningIcon = Color(0xFFFFB74D),

    dangerBg = Color(0xFF3E1E22),
    dangerBorder = Color(0xFF7B2D33),
    dangerText = Color(0xFFEF9A9A),
    dangerIcon = Color(0xFFE57373),

    unknownBg = Color(0xFF262626),
    unknownBorder = Color(0xFF4D4D4D),
    unknownText = Color(0xFFCCCCCC),
    unknownIcon = Color(0xFF9E9E9E)
)
