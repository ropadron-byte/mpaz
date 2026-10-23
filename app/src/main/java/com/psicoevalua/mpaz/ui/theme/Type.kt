package com.psicoevalua.mpaz.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.psicoevalua.mpaz.R

// Fuentes en app/src/main/res/font/ (OFL):
// bricolage_grotesque_semibold, bricolage_grotesque_bold,
// figtree_regular, figtree_medium, figtree_semibold
val Titulos = FontFamily(
    Font(R.font.bricolage_grotesque_semibold, FontWeight.SemiBold),
    Font(R.font.bricolage_grotesque_bold, FontWeight.Bold),
)
val Cuerpo = FontFamily(
    Font(R.font.figtree_regular, FontWeight.Normal),
    Font(R.font.figtree_medium, FontWeight.Medium),
    Font(R.font.figtree_semibold, FontWeight.SemiBold),
)

/**
 * Escala completa: todos los estilos de Material 3 usan Titulos o Cuerpo, así
 * ningún texto de la app vuelve a la fuente del sistema.
 */
val MpazTypography = Typography(
    displayLarge = TextStyle(fontFamily = Titulos, fontWeight = FontWeight.Bold, fontSize = 40.sp, lineHeight = 46.sp),
    displayMedium = TextStyle(fontFamily = Titulos, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 37.sp),
    displaySmall = TextStyle(fontFamily = Titulos, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 33.sp),
    headlineLarge = TextStyle(fontFamily = Titulos, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 33.sp),
    headlineMedium = TextStyle(fontFamily = Titulos, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 29.sp),
    headlineSmall = TextStyle(fontFamily = Titulos, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 25.sp),
    titleLarge = TextStyle(fontFamily = Titulos, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontFamily = Titulos, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 23.sp),
    titleSmall = TextStyle(fontFamily = Titulos, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 21.sp),
    bodyLarge = TextStyle(fontFamily = Cuerpo, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = Cuerpo, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 21.sp),
    bodySmall = TextStyle(fontFamily = Cuerpo, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 19.sp),
    labelLarge = TextStyle(fontFamily = Cuerpo, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    labelMedium = TextStyle(fontFamily = Cuerpo, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 18.sp),
    labelSmall = TextStyle(fontFamily = Cuerpo, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
)
