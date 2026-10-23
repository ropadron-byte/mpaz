package com.psicoevalua.mpaz.ui.psicologo.catalogo

import androidx.compose.foundation.clickable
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.psicoevalua.mpaz.ui.componentes.ChipEstado
import com.psicoevalua.mpaz.ui.componentes.PantallaBase

@Composable
fun CatalogoScreen(vm: CatalogoViewModel, onVolver: () -> Unit, onDetalle: (Int) -> Unit) {
    PantallaBase("Instrumentos", onVolver = onVolver, scroll = false) {
        LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(vm.instrumentos, key = { it.id }) { i ->
                Card(Modifier.fillMaxWidth().clickable { onDetalle(i.id) }) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(i.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${i.tipo} · ${i.nivelEdad}", style = MaterialTheme.typography.bodySmall)
                        ChipEstado(i.estado)
                    }
                }
            }
        }
    }
}
