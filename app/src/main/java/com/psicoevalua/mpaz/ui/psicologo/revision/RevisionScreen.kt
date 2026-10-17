package com.psicoevalua.mpaz.ui.psicologo.revision

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.psicoevalua.mpaz.domain.model.EstadoAplicacion
import com.psicoevalua.mpaz.ui.componentes.AvisoPuntaje
import com.psicoevalua.mpaz.ui.componentes.BloquearCapturas
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.ChipEstado
import com.psicoevalua.mpaz.ui.componentes.Pantalla
import com.psicoevalua.mpaz.ui.componentes.formatearHora

/** Pantalla 09 · Respuestas y puntaje: bloquea capturas, muestra respuestas y puntaje (si el instrumento lo permite). */
@Composable
fun RevisionScreen(
    viewModel: RevisionViewModel,
    onObservacion: (String) -> Unit,
    onBack: () -> Unit,
) {
    BloquearCapturas()

    val ui by viewModel.ui.collectAsState()
    val revision = ui.revision

    if (revision == null) {
        Pantalla(titulo = "Revisión", onBack = onBack) {
            Text(
                "No se puede revisar: la aplicación no existe o todavía no finaliza.",
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        return
    }

    val app = revision.aplicacion
    val estado = ui.estado ?: app.estado

    Pantalla(
        titulo = app.estudianteId,
        subtitulo = "Revisión · ${revision.instrumento.nombre}",
        onBack = onBack,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Inicio ${app.inicio?.let(::formatearHora) ?: "—"} · Fin ${app.fin?.let(::formatearHora) ?: "—"}",
                style = MaterialTheme.typography.bodyLarge,
            )
            ChipEstado(estado)
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ui.filas.forEach { fila ->
                    Column {
                        Text(
                            text = "P${fila.numero} · ${fila.respuesta}",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = fila.pregunta,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        val puntaje = revision.puntaje
        if (puntaje != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Puntaje de prueba", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${puntaje.obtenido} / ${puntaje.maximo}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            AvisoPuntaje()
        } else {
            Text(
                text = "Este instrumento no entrega puntaje.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        BotonGrande(
            texto = "Agregar observación",
            onClick = { onObservacion(app.id) },
            secundario = true,
        )
        BotonGrande(
            texto = if (estado == EstadoAplicacion.REVISADA) "Revisada ✔" else "Marcar como revisada",
            onClick = viewModel::marcarRevisada,
            enabled = estado == EstadoAplicacion.FINALIZADA,
        )
    }
}
