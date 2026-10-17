package com.psicoevalua.mpaz.ui.psicologo.observacion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.Pantalla
import com.psicoevalua.mpaz.ui.componentes.formatearFechaHora

/** Pantalla 10 · Observación ficticia: texto libre y botón «Guardar». */
@Composable
fun ObservacionScreen(
    viewModel: ObservacionViewModel,
    onBack: () -> Unit,
) {
    val ui by viewModel.ui.collectAsState()

    Pantalla(titulo = "Observación ficticia", subtitulo = ui.estudianteId, onBack = onBack) {
        OutlinedTextField(
            value = ui.texto,
            onValueChange = viewModel::onTexto,
            label = { Text("Escribe una observación de prueba…") },
            supportingText = { Text("${ui.texto.length} / ${ObservacionViewModel.MAX_CARACTERES}") },
            minLines = 4,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = "Se guarda con fecha, hora y usuario.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (ui.mensaje != null) {
            Text(
                text = ui.mensaje.orEmpty(),
                style = MaterialTheme.typography.bodyLarge,
                color = if (ui.mensajeEsError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            )
        }

        BotonGrande(texto = "Guardar", onClick = viewModel::guardar)

        if (ui.guardadas.isNotEmpty()) {
            Text("Observaciones guardadas", style = MaterialTheme.typography.titleMedium)
            ui.guardadas.asReversed().forEach { obs ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(obs.texto, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = "${formatearFechaHora(obs.fechaHora)} · ${obs.usuario}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
