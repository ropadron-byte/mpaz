package com.psicoevalua.mpaz.ui.psicologo.historial

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.ChipEstado
import com.psicoevalua.mpaz.ui.componentes.Pantalla

/** Pantalla 11 · Historial: búsqueda y lista (fecha · instrumento · estudiante · estado). */
@Composable
fun HistorialScreen(
    viewModel: HistorialViewModel,
    onAuditoria: () -> Unit,
    onBack: () -> Unit,
) {
    val items by viewModel.items.collectAsState()
    val busqueda by viewModel.busqueda.collectAsState()

    Pantalla(titulo = "Historial", subtitulo = "Solo la sesión de uso actual", onBack = onBack, desplazable = false) {
        OutlinedTextField(
            value = busqueda,
            onValueChange = viewModel::onBusqueda,
            label = { Text("Buscar por estudiante o fecha") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        if (items.isEmpty()) {
            Text("No hay resultados.", style = MaterialTheme.typography.bodyLarge)
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(items, key = { it.aplicacion.id }) { item ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${item.fecha} · ${item.aplicacion.estudianteId}",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(item.instrumento, style = MaterialTheme.typography.bodyMedium)
                        }
                        ChipEstado(item.aplicacion.estado)
                    }
                }
            }
        }

        BotonGrande(texto = "Ver registro de auditoría", onClick = onAuditoria, secundario = true)
    }
}
