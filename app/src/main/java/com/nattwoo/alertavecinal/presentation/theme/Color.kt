package com.nattwoo.alertavecinal.presentation.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Paleta retro pastel: tres colores (lila, durazno y blanco) más un tono oscuro
 * para texto y bordes, igual que en el diseño del canvas.
 */
@Immutable
data class RetroColors(
    val background: Color,
    val dots: Color,
    val surface: Color,
    val lilac: Color,
    val lilacSoft: Color,
    val peach: Color,
    val ink: Color,
    val inkMuted: Color,
    val danger: Color,
    val mapTint: Color,
)

val LightRetroColors = RetroColors(
    background = Color(0xFFF1EDFC),
    dots = Color(0xFFE0D8F7),
    surface = Color(0xFFFFFFFF),
    lilac = Color(0xFFDCD2FA),
    lilacSoft = Color(0xFFF4F0FF),
    peach = Color(0xFFFFC7A1),
    ink = Color(0xFF1B1B3A),
    inkMuted = Color(0xFF3F3F5E),
    danger = Color(0xFF9F1239),
    mapTint = Color(0xFFB9A8F2),
)

val DarkRetroColors = RetroColors(
    background = Color(0xFF17162B),
    dots = Color(0xFF24223F),
    surface = Color(0xFF221F3D),
    lilac = Color(0xFF4A4180),
    lilacSoft = Color(0xFF2C2950),
    peach = Color(0xFFF2B48C),
    ink = Color(0xFFEDEAFB),
    inkMuted = Color(0xFFC4BFE3),
    danger = Color(0xFFFDA4AF),
    mapTint = Color(0xFF8E7FE0),
)

val LocalRetroColors = staticCompositionLocalOf { LightRetroColors }
