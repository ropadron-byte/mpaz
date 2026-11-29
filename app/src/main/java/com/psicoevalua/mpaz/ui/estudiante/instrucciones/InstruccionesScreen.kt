package com.psicoevalua.mpaz.ui.estudiante.instrucciones

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.PantallaBase
import com.psicoevalua.mpaz.ui.componentes.PantallaSegura
import com.psicoevalua.mpaz.ui.componentes.Tarjeta

/** Pantalla 15 · Instrucciones (RF-12). */
@Composable
fun InstruccionesScreen(vm: InstruccionesViewModel, onVolver: () -> Unit, onComenzar: () -> Unit) {
    PantallaSegura() // el alumno no puede sacar capturas del contenido de la actividad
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
        Tarjeta(espaciado = 4.dp) {
            Text("Tiempo aproximado: ${instrumento.minutos} minutos", style = MaterialTheme.typography.bodyMedium)
            Text("Cantidad de preguntas: ${instrumento.preguntas.size}", style = MaterialTheme.typography.bodyMedium)
        }
        BotonGrande("Comenzar", onClick = { vm.comenzar(onComenzar) })
    }
}
