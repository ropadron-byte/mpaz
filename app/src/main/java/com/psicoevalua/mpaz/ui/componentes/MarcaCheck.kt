package com.psicoevalua.mpaz.ui.componentes

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Check dibujado a mano: no depende del paquete de íconos de Material. */
@Composable
fun MarcaCheck(color: Color, modifier: Modifier = Modifier, grosor: Dp = 2.5.dp) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val trazo = Path().apply {
            moveTo(w * 0.20f, h * 0.55f)
            lineTo(w * 0.42f, h * 0.75f)
            lineTo(w * 0.80f, h * 0.28f)
        }
        drawPath(
            trazo, color,
            style = Stroke(width = grosor.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}
