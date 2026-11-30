package com.psicoevalua.mpaz.ui.psicologo.observacion

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.PantallaBase
import com.psicoevalua.mpaz.ui.componentes.coloresCampo
import com.psicoevalua.mpaz.ui.componentes.formaCampo

@Composable
fun ObservacionScreen(vm: ObservacionViewModel, onVolver: () -> Unit, onGuardada: () -> Unit) {
    val s by vm.estado.collectAsState()

    PantallaBase("Observación ficticia", onVolver = onVolver) {
        if (s.estudiante.isNotEmpty()) Text("Estudiante: ${s.estudiante}", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(
            value = s.texto,
            onValueChange = vm::onTexto,
            label = { Text("Observación") },
            placeholder = { Text("Escribe una observación de prueba…") },
            minLines = 5,
            shape = formaCampo(),
            colors = coloresCampo(),
            modifier = Modifier.fillMaxWidth().heightIn(min = 160.dp)
        )
        Text("${s.texto.length}/${ObservacionViewModel.MAX}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            "Se guarda con fecha, hora y usuario. Usa solo información ficticia: no escribas datos reales.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        s.error?.let {
            Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
        }
        BotonGrande(
            texto = if (s.guardando) "Guardando…" else "Guardar",
            onClick = { vm.guardar(onGuardada) },
            enabled = s.puedeGuardar
        )
    }
}
