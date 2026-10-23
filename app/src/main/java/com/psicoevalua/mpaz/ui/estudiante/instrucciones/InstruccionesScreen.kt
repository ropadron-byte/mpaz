package com.psicoevalua.mpaz.ui.estudiante.instrucciones

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.PantallaBase

/** Pantalla 15 · Instrucciones (RF-12). */
@Composable
fun InstruccionesScreen(vm: InstruccionesViewModel, onVolver: () -> Unit, onComenzar: () -> Unit) {
    val instrumento = vm.instrumento

    if (instrumento == null) {
        PantallaBase("Instrucciones", onVolver = onVolver) {
            Text("No encontramos tu actividad. Pide ayuda a tu psicólogo.", style = MaterialTheme.typography.titleMedium)
            BotonGrande("Volver", onClick = onVolver)
        }
        return
    }

    PantallaBase(instrumento.nombre, onVolver = onVolver) {
        Text(instrumento.instrucciones, style = MaterialTheme.typography.bodyLarge)
        Text("Tiempo aproximado: ${instrumento.minutos} minutos", style = MaterialTheme.typography.bodyMedium)
        Text("Cantidad de preguntas: ${instrumento.preguntas.size}", style = MaterialTheme.typography.bodyMedium)
        BotonGrande("Comenzar", onClick = { vm.comenzar(onComenzar) })
    }
}
