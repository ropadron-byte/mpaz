package com.psicoevalua.mpaz.ui.psicologo.auditoria

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.psicoevalua.mpaz.core.formatoFechaHora
import com.psicoevalua.mpaz.ui.componentes.PantallaBase

/** Pantalla 12 · Registro de auditoría (RF-17): fecha/hora · usuario · acción. */
@Composable
fun AuditoriaScreen(vm: AuditoriaViewModel, onVolver: () -> Unit) {
    val registros by vm.registros.collectAsState()

    PantallaBase("Auditoría", subtitulo = "Se reinicia al cerrar la app", onVolver = onVolver, scroll = false) {
        if (registros.isEmpty()) Text("Todavía no hay registros.")
        LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(registros) { r ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            "${r.fechaHora.formatoFechaHora()} · ${r.usuario}",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(r.accion, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
