package com.psicoevalua.mpaz.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Espaciado: múltiplos de 4. */
object Spacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 16.dp
    val lg = 24.dp
    val xl = 48.dp   // entre secciones y alto táctil mínimo
}

/** Movimiento: duraciones en ms y curvas. */
object Motion {
    const val Micro = 120
    const val Rapido = 200
    const val Base = 300
    const val Lento = 450

    val Estandar = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val Entra = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    val Sale = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)

    /**
     * Rebote suave. En esta app solo se usa para confirmar el envío de las respuestas:
     * al responder preguntas no se usa, para no sugerir aciertos ni logros.
     */
    fun <T> resorte(): FiniteAnimationSpec<T> =
        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
}

/** Radios según jerarquía: chips 8, botones y tarjetas 14, hojas y modales 24. */
val MpazShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(24.dp),
)

/** Colores que Material 3 no trae. */
@Immutable
data class ExtraColors(
    val exito: Color,
    val marcador: Color,
    val sobreMarcador: Color,
    val barra: Color,
    val sobreBarra: Color,
)

val LocalExtraColors = staticCompositionLocalOf {
    ExtraColors(
        exito = Menta,
        marcador = Marcador,
        sobreMarcador = Texto,
        barra = Tinta,
        sobreBarra = Papel,
    )
}
