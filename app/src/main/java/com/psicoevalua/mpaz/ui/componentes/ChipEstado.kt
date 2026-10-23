package com.psicoevalua.mpaz.ui.componentes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.psicoevalua.mpaz.domain.model.EstadoAplicacion
import com.psicoevalua.mpaz.domain.model.EstadoInstrumento
import com.psicoevalua.mpaz.ui.theme.MpazTheme

private enum class Tono { OK, AVISO, ERROR, PRIMARIO }

/**
 * Etiqueta de estado (radio 8). Siempre lleva texto además de color.
 * Lo que espera una acción del psicólogo (AVISO) va relleno con el amarillo
 * marcador; el resto va solo con borde, para que lo pendiente destaque.
 */
@Composable
private fun Chip(texto: String, tono: Tono) {
    val extra = MpazTheme.extra
    val colores = MaterialTheme.colorScheme
    val forma = MaterialTheme.shapes.small
    if (tono == Tono.AVISO) {
        Surface(shape = forma, color = extra.marcador) {
            Text(
                texto, color = extra.sobreMarcador, style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
        return
    }
    val color = when (tono) {
        Tono.OK -> extra.exito
        Tono.ERROR -> colores.error
        else -> colores.primary
    }
    Surface(shape = forma, border = BorderStroke(1.dp, color), color = Color.Transparent) {
        Text(
            texto, color = color, style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun ChipEstado(estado: EstadoAplicacion) {
    when (estado) {
        EstadoAplicacion.PENDIENTE -> Chip("Pendiente", Tono.AVISO)
        EstadoAplicacion.EN_DESARROLLO -> Chip("En desarrollo", Tono.AVISO)
        EstadoAplicacion.FINALIZADA -> Chip("Finalizada", Tono.PRIMARIO)
        EstadoAplicacion.REVISADA -> Chip("Revisada", Tono.OK)
    }
}

@Composable
fun ChipEstado(estado: EstadoInstrumento) {
    when (estado) {
        EstadoInstrumento.DISPONIBLE -> Chip("Disponible", Tono.OK)
        EstadoInstrumento.NO_DISPONIBLE -> Chip("No disponible", Tono.ERROR)
        EstadoInstrumento.PENDIENTE_AUTORIZACION -> Chip("Pendiente de autorización", Tono.AVISO)
    }
}
