package com.psicoevalua.mpaz.ui.psicologo.revision

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.psicoevalua.mpaz.core.formatoHora
import com.psicoevalua.mpaz.domain.model.EstadoAplicacion
import com.psicoevalua.mpaz.ui.componentes.AvisoPuntaje
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.ChipEstado
import com.psicoevalua.mpaz.ui.componentes.PantallaBase
import com.psicoevalua.mpaz.ui.componentes.PantallaSegura
import com.psicoevalua.mpaz.ui.componentes.Tarjeta
import com.psicoevalua.mpaz.ui.componentes.VarianteBoton

@Composable
fun RevisionScreen(vm: RevisionViewModel, onVolver: () -> Unit, onObservacion: () -> Unit) {
    PantallaSegura() // bloquea capturas mientras se ven respuestas y puntaje
    val s by vm.estado.collectAsState()
    val revision = s.revision
    val suave = MaterialTheme.colorScheme.onSurfaceVariant

    PantallaBase(
        titulo = revision?.let { "${it.vista.estudiante.id} · Revisión" } ?: "Revisión",
        onVolver = onVolver
    ) {
        if (revision == null) {
            if (s.cargando) {
                Text("Cargando…")
            } else {
                Text(
                    s.error ?: "No se pudo cargar la revisión.",
                    color = MaterialTheme.colorScheme.error
                )
            }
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
            Text("Estado:", style = MaterialTheme.typography.bodyLarge)
            ChipEstado(app.estado)
        }
        Text(
            "Inicio ${app.inicio?.formatoHora() ?: "-"} · Fin ${app.fin?.formatoHora() ?: "-"}",
            style = MaterialTheme.typography.bodySmall,
            color = suave
        )

        Tarjeta(espaciado = 10.dp) {
            inst.preguntas.forEachIndexed { n, p ->
                val respuesta = app.respuestas.firstOrNull { it.preguntaId == p.id }
                val texto = respuesta?.let { p.opciones.getOrNull(it.opcionIndex) } ?: "Sin respuesta"
                if (n > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("P${n + 1} · ${p.texto}", style = MaterialTheme.typography.bodySmall, color = suave)
                    Text(texto, style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        val puntaje = revision.puntaje
        if (puntaje != null) {
            Tarjeta {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Puntaje de prueba", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${puntaje.obtenido} / ${puntaje.maximo}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            AvisoPuntaje()
        } else {
            Text("Este instrumento no permite calcular puntaje.", style = MaterialTheme.typography.bodySmall, color = suave)
        }

        if (app.observaciones.isNotEmpty()) {
            Text("Observaciones (ficticias)", style = MaterialTheme.typography.titleMedium)
            app.observaciones.forEach { o ->
                Tarjeta(espaciado = 4.dp) {
                    Text(o.texto, style = MaterialTheme.typography.bodyLarge)
                    Text("${o.fecha} ${o.hora} · ${o.usuario}", style = MaterialTheme.typography.bodySmall, color = suave)
                }
            }
        }

        s.error?.let {
            Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
        }

        BotonGrande(
            texto = when {
                s.marcando -> "Marcando…"
                app.estado == EstadoAplicacion.REVISADA -> "Ya fue revisada"
                else -> "Marcar como revisada"
            },
            onClick = { vm.marcarRevisada() },
            enabled = app.estado == EstadoAplicacion.FINALIZADA && !s.marcando
        )
        BotonGrande("Registrar observación", onObservacion, variante = VarianteBoton.SECUNDARIO)
    }
}
