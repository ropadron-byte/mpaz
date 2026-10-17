package com.psicoevalua.mpaz.ui.psicologo.catalogo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import com.psicoevalua.mpaz.ui.componentes.ChipEstado
import com.psicoevalua.mpaz.ui.componentes.Pantalla

/** Pantalla 04 · Catálogo: instrumentos con su estado (disponible, no disponible, pendiente de autorización). */
@Composable
fun CatalogoScreen(
    viewModel: CatalogoViewModel,
    onDetalle: (String) -> Unit,
    onBack: () -> Unit,
) {
    val instrumentos by viewModel.instrumentos.collectAsState()

    Pantalla(titulo = "Instrumentos", subtitulo = "Catálogo", onBack = onBack, desplazable = false) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(instrumentos, key = { it.id }) { instrumento ->
                Card(
                    onClick = { onDetalle(instrumento.id) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(instrumento.nombre, style = MaterialTheme.typography.titleMedium)
                        ChipEstado(instrumento.estado)
                    }
                }
            }
        }
    }
}
