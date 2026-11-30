package com.psicoevalua.mpaz.ui.estudiante.instrucciones

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.PantallaBase
import com.psicoevalua.mpaz.ui.componentes.PantallaSegura
import com.psicoevalua.mpaz.ui.componentes.Tarjeta

/** Pantalla 15 · Instrucciones (RF-12). */
@Composable
fun InstruccionesScreen(vm: InstruccionesViewModel, onVolver: () -> Unit, onComenzar: () -> Unit) {
    PantallaSegura() // el alumno no puede sacar capturas del contenido de la actividad
    val s by vm.estado.collectAsState()
    val instrumento = s.instrumento

    if (s.cargando) {
        PantallaBase("Instrucciones", onVolver = onVolver) {
            Column(
                Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator()
                Text("Cargando tu actividad…", style = MaterialTheme.typography.titleMedium)
            }
        }
        return
    }

    if (instrumento == null) {
        PantallaBase("Instrucciones", onVolver = onVolver) {
            Text(
                s.error ?: "No encontramos tu actividad. Pide ayuda a tu psicólogo.",
                style = MaterialTheme.typography.titleMedium
            )
            BotonGrande("Volver", onClick = onVolver)
        }
        return
    }

    PantallaBase(instrumento.nombre, onVolver = onVolver) {
        Text(instrumento.instrucciones, style = MaterialTheme.typography.bodyLarge)
        Tarjeta(espaciado = 4.dp) {
            Text("Tiempo aproximado: ${instrumento.minutos} minutos", style = MaterialTheme.typography.bodyMedium)
            Text("Cantidad de preguntas: ${instrumento.totalPreguntas}", style = MaterialTheme.typography.bodyMedium)
        }
        s.error?.let {
            Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
        }
        BotonGrande(
            texto = if (s.comenzando) "Comenzando…" else "Comenzar",
            onClick = { vm.comenzar(onComenzar) },
            enabled = !s.comenzando
        )
    }
}
