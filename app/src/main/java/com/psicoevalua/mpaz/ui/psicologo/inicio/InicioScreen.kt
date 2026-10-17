package com.psicoevalua.mpaz.ui.psicologo.inicio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.Pantalla

/** Pantalla 03 · Inicio: resumen y accesos. */
@Composable
fun InicioScreen(
    viewModel: InicioViewModel,
    onNuevaAplicacion: () -> Unit,
    onMonitor: () -> Unit,
    onCatalogo: () -> Unit,
    onHistorial: () -> Unit,
) {
    val resumen by viewModel.resumen.collectAsState()

    Pantalla(titulo = "Hola, ${viewModel.nombre}", subtitulo = "Resumen y accesos") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Contador("Pendientes", resumen.pendientes, Modifier.weight(1f))
            Contador("En desarrollo", resumen.enDesarrollo, Modifier.weight(1f))
            Contador("Finalizadas", resumen.finalizadas, Modifier.weight(1f))
        }

        BotonGrande(texto = "Nueva aplicación", onClick = onNuevaAplicacion)
        BotonGrande(texto = "Monitor de aplicaciones", onClick = onMonitor, secundario = true)
        BotonGrande(texto = "Catálogo", onClick = onCatalogo, secundario = true)
        BotonGrande(texto = "Historial · Auditoría", onClick = onHistorial, secundario = true)
        BotonGrande(texto = "Cerrar sesión", onClick = viewModel::cerrarSesion, secundario = true)
    }
}

@Composable
private fun Contador(etiqueta: String, valor: Int, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = valor.toString(),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(text = etiqueta, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
