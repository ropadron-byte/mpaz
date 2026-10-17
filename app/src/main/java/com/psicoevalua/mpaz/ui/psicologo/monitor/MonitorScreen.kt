package com.psicoevalua.mpaz.ui.psicologo.monitor

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.psicoevalua.mpaz.domain.model.EstadoAplicacion
import com.psicoevalua.mpaz.ui.componentes.ChipEstado
import com.psicoevalua.mpaz.ui.componentes.Pantalla

/** Pantalla 08 · Monitor de aplicaciones: filtros, estado y progreso de cada estudiante. */
@Composable
fun MonitorScreen(
    viewModel: MonitorViewModel,
    onRevision: (String) -> Unit,
    onCodigo: (String) -> Unit,
    onBack: () -> Unit,
) {
    val items by viewModel.items.collectAsState()
    val filtro by viewModel.filtro.collectAsState()
    val ahora = System.currentTimeMillis()

    Pantalla(titulo = "Aplicaciones", subtitulo = "Monitor", onBack = onBack, desplazable = false) {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FiltroMonitor.entries.forEach { f ->
                FilterChip(
                    selected = f == filtro,
                    onClick = { viewModel.elegirFiltro(f) },
                    label = { Text(f.etiqueta) },
                )
            }
        }

        if (items.isEmpty()) {
            Text("No hay aplicaciones en esta vista.", style = MaterialTheme.typography.bodyLarge)
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(items, key = { it.aplicacion.id }) { item ->
                val app = item.aplicacion
                val abrible = app.estado != EstadoAplicacion.EN_DESARROLLO
                Card(
                    onClick = {
                        if (app.finalizada) onRevision(app.id) else onCodigo(app.id)
                    },
                    enabled = abrible,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(app.estudianteId, style = MaterialTheme.typography.titleMedium)
                            ChipEstado(app.estado)
                        }
                        Text(item.instrumento, style = MaterialTheme.typography.bodyMedium)

                        when (app.estado) {
                            EstadoAplicacion.PENDIENTE -> Text(
                                text = if (app.codigoVencido(ahora)) {
                                    "Código vencido. Genera uno nuevo."
                                } else {
                                    "Esperando al estudiante · toca para ver el código"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                            )

                            EstadoAplicacion.EN_DESARROLLO -> {
                                Text(
                                    text = "${app.respuestas.size} de ${item.totalPreguntas} respuestas",
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                LinearProgressIndicator(
                                    progress = {
                                        if (item.totalPreguntas == 0) 0f
                                        else app.respuestas.size.toFloat() / item.totalPreguntas
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }

                            EstadoAplicacion.FINALIZADA, EstadoAplicacion.REVISADA -> Text(
                                text = "Toca para ver respuestas y puntaje",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
            }
        }
    }
}
