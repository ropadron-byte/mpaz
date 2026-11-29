package com.psicoevalua.mpaz.ui.psicologo.perfil

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.psicoevalua.mpaz.core.formatoFechaHora
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.PantallaBase
import com.psicoevalua.mpaz.ui.componentes.Tarjeta
import com.psicoevalua.mpaz.ui.componentes.VarianteBoton

@Composable
fun PerfilScreen(vm: PerfilViewModel, onVolver: () -> Unit, onSesionCerrada: () -> Unit) {
    val s by vm.estado.collectAsState()

    PantallaBase("Mi perfil", onVolver = onVolver) {
        Tarjeta {
            Dato("Nombre", s.nombreVisible)
            Dato("Usuario", s.nombreUsuario)
            Dato("Rol", "Psicólogo")
        }
        Tarjeta {
            Dato("Sesión iniciada", s.inicioSesion?.formatoFechaHora() ?: "—")
            Dato("La sesión vence", s.venceSesion?.formatoFechaHora() ?: "—")
        }
        BotonGrande(
            "Cerrar sesión",
            onClick = { vm.cerrarSesion(onSesionCerrada) },
            variante = VarianteBoton.SECUNDARIO
        )
    }
}

@Composable
private fun Dato(etiqueta: String, valor: String) {
    Column {
        Text(etiqueta, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(valor, style = MaterialTheme.typography.bodyLarge)
    }
}