package com.psicoevalua.mpaz.ui.psicologo.detalle

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.psicoevalua.mpaz.domain.model.EstadoInstrumento
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.ChipEstado
import com.psicoevalua.mpaz.ui.componentes.PantallaBase

@Composable
fun DetalleScreen(vm: DetalleViewModel, onVolver: () -> Unit, onAplicar: (Int) -> Unit) {
    val i = vm.instrumento
    PantallaBase(i?.nombre ?: "Instrumento", onVolver = onVolver) {
        if (i == null) {
            Text("No se encontró el instrumento.")
            return@PantallaBase
        }
        ChipEstado(i.estado)
        Text("Tipo: ${i.tipo}")
        Text("Nivel: ${i.nivelEdad} · ${i.minutos} min · ${i.preguntas.size} ítems")
        Text("Escala: ${i.escalaTexto}")

        Card(Modifier.fillMaxWidth()) {
            Text(
                i.regla?.descripcion ?: "Este instrumento no permite calcular puntaje (falta autorización o licencia).",
                modifier = Modifier.padding(12.dp)
            )
        }

        Text("Instrucciones", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Text(i.instrucciones)

        if (i.preguntas.isNotEmpty()) {
            Text("Ítems", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    i.preguntas.forEachIndexed { n, p -> Text("${n + 1}. ${p.texto}") }
                }
            }
        }

        BotonGrande(
            texto = "Aplicar este instrumento",
            onClick = { onAplicar(i.id) },
            enabled = i.estado == EstadoInstrumento.DISPONIBLE
        )
        if (i.estado != EstadoInstrumento.DISPONIBLE) {
            Text("Solo se pueden aplicar instrumentos disponibles.", style = MaterialTheme.typography.bodySmall)
        }
    }
}
