package com.psicoevalua.mpaz.ui.componentes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.psicoevalua.mpaz.domain.model.EstadoAplicacion
import com.psicoevalua.mpaz.domain.model.EstadoInstrumento

private enum class Tono { OK, AVISO, ERROR, PRIMARIO }

/** Etiqueta con color Y texto (el estado no depende solo del color). */
@Composable
private fun Chip(texto: String, tono: Tono) {
    val oscuro = isSystemInDarkTheme()
    val color = when (tono) {
        Tono.OK -> if (oscuro) Color(0xFF5FD09A) else Color(0xFF1F7A4D)
        Tono.AVISO -> if (oscuro) Color(0xFFF0B45A) else Color(0xFFA15C00)
        Tono.ERROR -> if (oscuro) Color(0xFFFF8A80) else Color(0xFFB3261E)
        Tono.PRIMARIO -> MaterialTheme.colorScheme.primary
    }
    Surface(shape = RoundedCornerShape(50), border = BorderStroke(1.dp, color), color = Color.Transparent) {
        Text(
            texto, color = color, style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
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
