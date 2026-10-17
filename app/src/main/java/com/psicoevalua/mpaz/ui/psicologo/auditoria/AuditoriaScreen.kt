package com.psicoevalua.mpaz.ui.psicologo.auditoria

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.psicoevalua.mpaz.ui.componentes.Pantalla
import com.psicoevalua.mpaz.ui.componentes.formatearFechaHora

/** Pantalla 12 · Registro de auditoría: fecha y hora · usuario · acción. Se reinicia al cerrar la app. */
@Composable
fun AuditoriaScreen(
    viewModel: AuditoriaViewModel,
    onBack: () -> Unit,
) {
    val registros by viewModel.registros.collectAsState()

    Pantalla(
        titulo = "Auditoría",
        subtitulo = "Se reinicia al cerrar la app",
        onBack = onBack,
        desplazable = false,
    ) {
        if (registros.isEmpty()) {
            Text("Aún no hay registros.", style = MaterialTheme.typography.bodyLarge)
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            itemsIndexed(registros) { _, registro ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(
                            text = "${formatearFechaHora(registro.fechaHora)} · ${registro.usuario}",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(registro.accion, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}
