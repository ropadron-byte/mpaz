package com.psicoevalua.mpaz.ui.psicologo.monitor

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.psicoevalua.mpaz.domain.model.AplicacionVista
import com.psicoevalua.mpaz.domain.model.EstadoAplicacion
import com.psicoevalua.mpaz.ui.componentes.BarraProgreso
import com.psicoevalua.mpaz.ui.componentes.ChipEstado
import com.psicoevalua.mpaz.ui.componentes.PantallaBase
import com.psicoevalua.mpaz.ui.componentes.Tarjeta

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonitorScreen(
    vm: MonitorViewModel,
    onVolver: () -> Unit,
    onVerCodigo: (Int) -> Unit,
    onRevisar: (Int) -> Unit
) {
    val s by vm.estado.collectAsState()
    val c = MaterialTheme.colorScheme

    PantallaBase("Aplicaciones", onVolver = onVolver, scroll = false) {
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FiltroMonitor.entries.forEach { f ->
                FilterChip(
                    selected = s.filtro == f,
                    onClick = { vm.elegir(f) },
                    label = { Text(f.etiqueta, style = MaterialTheme.typography.labelMedium) },
                    shape = MaterialTheme.shapes.small,
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = c.surface,
                        labelColor = c.onSurface,
                        selectedContainerColor = c.primary,
                        selectedLabelColor = c.onPrimary
                    )
                )
            }
        }
        if (s.items.isEmpty()) {
            Text("No hay aplicaciones en este filtro.", color = c.onSurfaceVariant)
        }
        LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(s.items, key = { it.aplicacion.id }) { v ->
                TarjetaAplicacion(v, onVerCodigo, onRevisar)
            }
        }
    }
}

@Composable
private fun TarjetaAplicacion(v: AplicacionVista, onVerCodigo: (Int) -> Unit, onRevisar: (Int) -> Unit) {
    val app = v.aplicacion
    val total = v.instrumento.preguntas.size
    val respondidas = app.respuestas.size
    val suave = MaterialTheme.colorScheme.onSurfaceVariant

    // Mientras el estudiante responde no hay nada que abrir: la tarjeta no se muestra como tocable.
    val alTocar: (() -> Unit)? = when (app.estado) {
        EstadoAplicacion.PENDIENTE -> ({ onVerCodigo(app.id) })
        EstadoAplicacion.FINALIZADA, EstadoAplicacion.REVISADA -> ({ onRevisar(app.id) })
        EstadoAplicacion.EN_DESARROLLO -> null
    }

    Tarjeta(onClick = alTocar, espaciado = 6.dp) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(v.estudiante.id, style = MaterialTheme.typography.titleMedium)
            ChipEstado(app.estado)
        }
        Text(v.instrumento.nombre, style = MaterialTheme.typography.bodyMedium, color = suave)
        when (app.estado) {
            EstadoAplicacion.EN_DESARROLLO -> {
                BarraProgreso(if (total == 0) 0f else respondidas.toFloat() / total)
                Text("$respondidas de $total respuestas", style = MaterialTheme.typography.bodySmall, color = suave)
            }
            EstadoAplicacion.PENDIENTE ->
                Text("Esperando al estudiante · toca para ver el código", style = MaterialTheme.typography.bodySmall, color = suave)
            else ->
                Text("Toca para revisar las respuestas", style = MaterialTheme.typography.bodySmall, color = suave)
        }
    }
}
