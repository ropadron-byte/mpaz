package com.psicoevalua.mpaz.ui.psicologo.detalle

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.psicoevalua.mpaz.domain.model.EstadoInstrumento
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.ChipEstado
import com.psicoevalua.mpaz.ui.componentes.FilaDato
import com.psicoevalua.mpaz.ui.componentes.Pantalla

/** Pantalla 05 · Detalle de instrumento: tipo, edad, instrucciones, tiempo, ítems y escala. */
@Composable
fun DetalleScreen(
    viewModel: DetalleViewModel,
    onAplicar: (String) -> Unit,
    onBack: () -> Unit,
) {
    val instrumento = viewModel.instrumento

    if (instrumento == null) {
        Pantalla(titulo = "Instrumento", onBack = onBack) {
            Text("No se encontró el instrumento.", style = MaterialTheme.typography.bodyLarge)
        }
        return
    }

    Pantalla(titulo = instrumento.nombre, subtitulo = "Detalle del instrumento", onBack = onBack) {
        ChipEstado(instrumento.estado)

        FilaDato("Tipo", instrumento.tipo)
        FilaDato("Nivel", instrumento.nivel)
        FilaDato("Tiempo aproximado", if (instrumento.minutos > 0) "${instrumento.minutos} minutos" else "Por definir")
        FilaDato(
            "Ítems",
            if (instrumento.preguntas.isEmpty()) "Sin ítems cargados" else "${instrumento.preguntas.size} ítems",
        )
        FilaDato(
            "Escala",
            if (instrumento.escala.isEmpty()) {
                "Por definir"
            } else {
                "${instrumento.escala.first()} … ${instrumento.escala.last()} (${instrumento.escala.size} niveles)"
            },
        )
        FilaDato("Puntuación", instrumento.reglaPuntaje)
        FilaDato("Instrucciones", instrumento.instrucciones)

        val disponible = instrumento.estado == EstadoInstrumento.DISPONIBLE
        BotonGrande(
            texto = "Aplicar este instrumento",
            onClick = { onAplicar(instrumento.id) },
            enabled = disponible,
        )
        if (!disponible) {
            Text(
                text = "Este instrumento no se puede aplicar: ${instrumento.estado.etiqueta.lowercase()}.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
