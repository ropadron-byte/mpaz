package com.psicoevalua.mpaz.ui.psicologo.inicio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.PantallaBase
import com.psicoevalua.mpaz.ui.componentes.Tarjeta
import com.psicoevalua.mpaz.ui.componentes.VarianteBoton

@Composable
fun InicioScreen(
    vm: InicioViewModel,
    onNueva: () -> Unit,
    onCatalogo: () -> Unit,
    onMonitor: () -> Unit,
    onHistorial: () -> Unit,
    onResumen: () -> Unit,
    onPerfil: () -> Unit,
    onAuditoria: () -> Unit,
    onSesionCerrada: () -> Unit
) {
    val s by vm.estado.collectAsState()

    PantallaBase("Hola, ${s.nombre}") {
        Contador("Pendientes", s.pendientes, onMonitor)
        Contador("En desarrollo", s.enDesarrollo, onMonitor)
        Contador("Finalizadas", s.finalizadas, onMonitor)

        BotonGrande("Nueva aplicación", onNueva)
        BotonGrande("Catálogo de instrumentos", onCatalogo, variante = VarianteBoton.SECUNDARIO)
        BotonGrande("Monitor de aplicaciones", onMonitor, variante = VarianteBoton.SECUNDARIO)
        BotonGrande("Resumen de resultados", onResumen, variante = VarianteBoton.SECUNDARIO)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BotonGrande("Historial", onHistorial, Modifier.weight(1f), variante = VarianteBoton.SECUNDARIO)
            BotonGrande("Auditoría", onAuditoria, Modifier.weight(1f), variante = VarianteBoton.SECUNDARIO)
        }
        BotonGrande("Mi perfil", onPerfil, variante = VarianteBoton.SECUNDARIO)

        TextButton(
            onClick = { vm.cerrarSesion(onSesionCerrada) },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Cerrar sesión", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun Contador(titulo: String, cantidad: Int, onClick: () -> Unit) {
    Tarjeta(onClick = onClick) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(titulo, style = MaterialTheme.typography.titleMedium)
            Text("$cantidad", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        }
    }
}
