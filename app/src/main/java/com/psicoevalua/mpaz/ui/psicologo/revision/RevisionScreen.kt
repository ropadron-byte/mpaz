package com.psicoevalua.mpaz.ui.psicologo.revision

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
import com.psicoevalua.mpaz.core.formatoHora
import com.psicoevalua.mpaz.domain.model.EstadoAplicacion
import com.psicoevalua.mpaz.ui.componentes.AvisoPuntaje
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.ChipEstado
import com.psicoevalua.mpaz.ui.componentes.PantallaBase
import com.psicoevalua.mpaz.ui.componentes.PantallaSegura
import com.psicoevalua.mpaz.ui.componentes.VarianteBoton

@Composable
fun RevisionScreen(vm: RevisionViewModel, onVolver: () -> Unit, onObservacion: () -> Unit) {
    PantallaSegura() // bloquea capturas mientras se ven respuestas y puntaje
    val r by vm.revision.collectAsState()
    val revision = r

    PantallaBase(
        titulo = revision?.let { "${it.vista.estudiante.id} · Revisión" } ?: "Revisión",
        onVolver = onVolver
    ) {
        if (revision == null) {
            Text("Cargando…")
            return@PantallaBase
        }
        val app = revision.vista.aplicacion
        val inst = revision.vista.instrumento

        if (app.estado == EstadoAplicacion.PENDIENTE || app.estado == EstadoAplicacion.EN_DESARROLLO) {
            Text("Esta aplicación aún no finaliza, por lo que no hay respuestas para revisar.")
            return@PantallaBase
        }

        Text(inst.nombre, style = MaterialTheme.typography.titleMedium)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Estado:")
            ChipEstado(app.estado)
        }
        Text(
            "Inicio ${app.inicio?.formatoHora() ?: "-"} · Fin ${app.fin?.formatoHora() ?: "-"}",
            style = MaterialTheme.typography.bodySmall
        )

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                inst.preguntas.forEachIndexed { n, p ->
                    val respuesta = app.respuestas.firstOrNull { it.preguntaId == p.id }
                    val texto = respuesta?.let { p.opciones.getOrNull(it.opcionIndex) } ?: "Sin respuesta"
                    Column {
                        Text("P${n + 1} · ${p.texto}", style = MaterialTheme.typography.bodySmall)
                        Text(texto, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        val puntaje = revision.puntaje
        if (puntaje != null) {
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Puntaje de prueba", fontWeight = FontWeight.Bold)
                    Text("${puntaje.obtenido} / ${puntaje.maximo}", fontWeight = FontWeight.Bold)
                }
            }
            AvisoPuntaje()
        } else {
            Text("Este instrumento no permite calcular puntaje.", style = MaterialTheme.typography.bodySmall)
        }

        if (app.observaciones.isNotEmpty()) {
            Text("Observaciones (ficticias)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            app.observaciones.forEach { o ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(o.texto)
                        Text("${o.fecha} ${o.hora} · ${o.usuario}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        BotonGrande(
            texto = if (app.estado == EstadoAplicacion.REVISADA) "Ya fue revisada" else "Marcar como revisada",
            onClick = { vm.marcarRevisada() },
            enabled = app.estado == EstadoAplicacion.FINALIZADA
        )
        BotonGrande("Registrar observación", onObservacion, variante = VarianteBoton.SECUNDARIO)
    }
}
