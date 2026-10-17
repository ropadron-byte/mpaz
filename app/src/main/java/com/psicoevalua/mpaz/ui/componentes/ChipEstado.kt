package com.psicoevalua.mpaz.ui.componentes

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

/** Etiqueta de estado: siempre lleva texto, el color es solo un refuerzo. */
@Composable
fun ChipEstado(
    texto: String,
    contenedor: Color,
    contenido: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = contenedor,
        contentColor = contenido,
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

@Composable
fun ChipEstado(estado: EstadoAplicacion, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val (fondo, texto) = when (estado) {
        EstadoAplicacion.PENDIENTE -> c.secondaryContainer to c.onSecondaryContainer
        EstadoAplicacion.EN_DESARROLLO -> c.tertiaryContainer to c.onTertiaryContainer
        EstadoAplicacion.FINALIZADA -> c.primaryContainer to c.onPrimaryContainer
        EstadoAplicacion.REVISADA -> c.surfaceVariant to c.onSurfaceVariant
    }
    ChipEstado(estado.etiqueta, fondo, texto, modifier)
}

@Composable
fun ChipEstado(estado: EstadoInstrumento, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val (fondo, texto) = when (estado) {
        EstadoInstrumento.DISPONIBLE -> c.primaryContainer to c.onPrimaryContainer
        EstadoInstrumento.NO_DISPONIBLE -> c.errorContainer to c.onErrorContainer
        EstadoInstrumento.PENDIENTE_AUTORIZACION -> c.tertiaryContainer to c.onTertiaryContainer
    }
    ChipEstado(estado.etiqueta, fondo, texto, modifier)
}
