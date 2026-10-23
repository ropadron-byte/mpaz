package com.psicoevalua.mpaz.ui.psicologo.historial

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.psicoevalua.mpaz.core.formatoFecha
import com.psicoevalua.mpaz.domain.model.AplicacionVista
import com.psicoevalua.mpaz.domain.model.EstadoAplicacion
import com.psicoevalua.mpaz.ui.componentes.ChipEstado
import com.psicoevalua.mpaz.ui.componentes.PantallaBase
import com.psicoevalua.mpaz.ui.componentes.Tarjeta
import com.psicoevalua.mpaz.ui.componentes.coloresCampo
import com.psicoevalua.mpaz.ui.componentes.formaCampo

/** Pantalla 11 · Historial (RF-10): solo la sesión de uso actual. */
@Composable
fun HistorialScreen(vm: HistorialViewModel, onVolver: () -> Unit, onRevisar: (Int) -> Unit) {
    val s by vm.estado.collectAsState()

    PantallaBase("Historial", subtitulo = "Sesión de uso actual", onVolver = onVolver, scroll = false) {
        OutlinedTextField(
            value = s.busqueda,
            onValueChange = vm::onBusqueda,
            label = { Text("Buscar por estudiante o fecha") },
            placeholder = { Text("Ej.: EST-001 o 23-10-2026") },
            singleLine = true,
            shape = formaCampo(),
            colors = coloresCampo(),
            modifier = Modifier.fillMaxWidth()
        )
        when {
            !s.hayAplicaciones -> Text("Aún no hay aplicaciones en esta sesión.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            s.items.isEmpty() -> Text("No hay resultados para la búsqueda.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(s.items, key = { it.aplicacion.id }) { v -> FilaHistorial(v, onRevisar) }
        }
    }
}

@Composable
private fun FilaHistorial(v: AplicacionVista, onRevisar: (Int) -> Unit) {
    val app = v.aplicacion
    val revisable = app.estado == EstadoAplicacion.FINALIZADA || app.estado == EstadoAplicacion.REVISADA
    Tarjeta(onClick = if (revisable) ({ onRevisar(app.id) }) else null) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(v.estudiante.id, style = MaterialTheme.typography.titleMedium)
                Text(v.instrumento.nombre, style = MaterialTheme.typography.bodyMedium)
                Text(
                    app.creadaEn.formatoFecha(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            ChipEstado(app.estado)
        }
    }
}
