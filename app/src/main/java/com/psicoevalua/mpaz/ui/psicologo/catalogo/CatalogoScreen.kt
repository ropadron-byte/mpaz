package com.psicoevalua.mpaz.ui.psicologo.catalogo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.ChipEstado
import com.psicoevalua.mpaz.ui.componentes.PantallaBase
import com.psicoevalua.mpaz.ui.componentes.Tarjeta

@Composable
fun CatalogoScreen(
    vm: CatalogoViewModel,
    onVolver: () -> Unit,
    onDetalle: (Int) -> Unit,
    onNuevo: () -> Unit
) {
    val lista by vm.instrumentos.collectAsState()

    PantallaBase("Instrumentos", onVolver = onVolver, scroll = false) {
        BotonGrande("Nuevo instrumento", onNuevo)
        LazyColumn(Modifier.weight(1f).fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(lista, key = { it.id }) { i ->
                Tarjeta(onClick = { onDetalle(i.id) }, espaciado = 6.dp) {
                    Text(i.nombre, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${i.tipo} · ${i.nivelEdad}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    ChipEstado(i.estado)
                }
            }
        }
    }
}