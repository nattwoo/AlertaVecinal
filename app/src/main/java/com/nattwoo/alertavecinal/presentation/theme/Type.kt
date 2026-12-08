package com.nattwoo.alertavecinal.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.nattwoo.alertavecinal.R

/** DotGothic16: tipografía pixelada para títulos cortos y coordenadas. */
val PixelFont = FontFamily(Font(R.font.dotgothic16_regular))

/** Nunito (fuente variable): redondeada y amigable para el resto del texto. */
@OptIn(ExperimentalTextApi::class)
val RoundedFont = FontFamily(
    Font(R.font.nunito, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(R.font.nunito, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(R.font.nunito, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
    Font(R.font.nunito, FontWeight.ExtraBold, variationSettings = FontVariation.Settings(FontVariation.weight(800))),
)

val RetroTypography = Typography(
    displaySmall = TextStyle(fontFamily = PixelFont, fontSize = 32.sp),
    headlineSmall = TextStyle(fontFamily = PixelFont, fontSize = 24.sp),
    titleLarge = TextStyle(fontFamily = PixelFont, fontSize = 22.sp),
    titleMedium = TextStyle(fontFamily = RoundedFont, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, lineHeight = 28.sp),
    titleSmall = TextStyle(fontFamily = RoundedFont, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp),
    bodyLarge = TextStyle(fontFamily = RoundedFont, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontFamily = RoundedFont, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 18.sp),
    bodySmall = TextStyle(fontFamily = RoundedFont, fontWeight = FontWeight.SemiBold, fontSize = 12.sp),
    labelLarge = TextStyle(fontFamily = RoundedFont, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp),
    labelMedium = TextStyle(fontFamily = RoundedFont, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp),
    labelSmall = TextStyle(fontFamily = RoundedFont, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp),
)
