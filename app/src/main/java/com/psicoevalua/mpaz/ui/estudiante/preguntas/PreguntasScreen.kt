package com.psicoevalua.mpaz.ui.estudiante.preguntas

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.PantallaBase
import com.psicoevalua.mpaz.ui.componentes.VarianteBoton

/** Pantalla 16 · Pregunta n de N (RF-12). Nunca muestra puntajes ni resultados. */
@Composable
fun PreguntasScreen(vm: PreguntasViewModel, onFinalizada: () -> Unit, onSalir: () -> Unit) {
    val s by vm.estado.collectAsState()
    val pregunta = s.actual

    // «Atrás» del sistema retrocede una pregunta; no deja salir a medias por accidente.
    BackHandler { vm.anterior() }

    if (pregunta == null) {
        PantallaBase("Preguntas") {
            Text("No encontramos tu actividad. Pide ayuda a tu psicólogo.", style = MaterialTheme.typography.titleMedium)
            BotonGrande("Salir", onClick = onSalir)
        }
        return
    }

    PantallaBase("Pregunta ${s.indice + 1} de ${s.total}") {
        LinearProgressIndicator(
            progress = { (s.indice + 1).toFloat() / s.total },
            modifier = Modifier.fillMaxWidth()
        )
        Text("«${pregunta.texto}»", style = MaterialTheme.typography.titleLarge)
        pregunta.opciones.forEachIndexed { i, texto ->
            Opcion(texto, seleccionada = s.opcionActual == i, onClick = { vm.elegir(i) })
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BotonGrande(
                "Anterior", onClick = vm::anterior,
                modifier = Modifier.weight(1f), enabled = s.indice > 0, variante = VarianteBoton.SECUNDARIO
            )
            if (s.esUltima) {
                BotonGrande(
                    "Finalizar", onClick = { vm.finalizar(onFinalizada) },
                    modifier = Modifier.weight(1f), enabled = s.todasRespondidas
                )
            } else {
                BotonGrande(
                    "Siguiente", onClick = vm::siguiente,
                    modifier = Modifier.weight(1f), enabled = s.opcionActual != null
                )
            }
        }
    }
}

@Composable
private fun Opcion(texto: String, seleccionada: Boolean, onClick: () -> Unit) {
    val color = if (seleccionada) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .selectable(selected = seleccionada, onClick = onClick, role = Role.RadioButton),
        border = BorderStroke(if (seleccionada) 2.dp else 1.dp, color)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = seleccionada, onClick = null)
            Spacer(Modifier.width(12.dp))
            Text(texto, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
