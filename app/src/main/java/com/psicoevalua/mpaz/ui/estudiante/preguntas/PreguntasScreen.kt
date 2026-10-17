package com.psicoevalua.mpaz.ui.estudiante.preguntas

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.Pantalla

/** Pantalla 16 · Pregunta: «Pregunta 3 de 12», enunciado, opciones y Anterior/Siguiente (o Finalizar). */
@Composable
fun PreguntasScreen(
    viewModel: PreguntasViewModel,
    onFinalizada: () -> Unit,
    onVolver: () -> Unit,
) {
    val ui by viewModel.ui.collectAsState()
    val instrumento = ui.instrumento

    LaunchedEffect(ui.finalizada) {
        if (ui.finalizada) onFinalizada()
    }

    // Con el botón «atrás» el estudiante retrocede de pregunta, no sale del cuestionario.
    BackHandler(enabled = instrumento != null) { viewModel.anterior() }

    if (instrumento == null || instrumento.preguntas.isEmpty()) {
        Pantalla(titulo = "Ingresar", onBack = onVolver) {
            Text(
                "No encontramos tu aplicación. Pide un código nuevo a tu psicólogo.",
                style = MaterialTheme.typography.bodyLarge,
            )
            BotonGrande(texto = "Volver", onClick = onVolver)
        }
        return
    }

    val pregunta = instrumento.preguntas[ui.indice]
    val esUltima = ui.indice == ui.total - 1
    val elegida = ui.respuestas[pregunta.id]

    Pantalla(titulo = instrumento.nombre, subtitulo = "Pregunta ${ui.indice + 1} de ${ui.total}") {
        LinearProgressIndicator(
            progress = { (ui.indice + 1).toFloat() / ui.total },
            modifier = Modifier.fillMaxWidth(),
        )

        Text(
            text = "«${pregunta.texto}»",
            style = MaterialTheme.typography.headlineSmall,
        )

        instrumento.escala.forEachIndexed { indice, etiqueta ->
            val seleccionada = elegida == indice
            BotonGrande(
                texto = if (seleccionada) "✔ $etiqueta" else etiqueta,
                onClick = { viewModel.seleccionar(indice) },
                secundario = !seleccionada,
            )
        }

        if (ui.error != null) {
            Text(ui.error.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyLarge)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BotonGrande(
                texto = "Anterior",
                onClick = viewModel::anterior,
                enabled = ui.indice > 0,
                secundario = true,
                modifier = Modifier.weight(1f),
            )
            if (esUltima) {
                BotonGrande(
                    texto = "Finalizar",
                    onClick = viewModel::finalizar,
                    enabled = ui.faltantes == 0,
                    modifier = Modifier.weight(1f),
                )
            } else {
                BotonGrande(
                    texto = "Siguiente",
                    onClick = viewModel::siguiente,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        if (esUltima && ui.faltantes > 0) {
            Text(
                text = "Te falta responder ${ui.faltantes} ${if (ui.faltantes == 1) "pregunta" else "preguntas"} antes de finalizar.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
