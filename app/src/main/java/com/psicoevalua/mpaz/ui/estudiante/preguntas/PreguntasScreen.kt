package com.psicoevalua.mpaz.ui.estudiante.preguntas

import androidx.activity.compose.BackHandler
import com.psicoevalua.mpaz.ui.componentes.PantallaSegura
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.psicoevalua.mpaz.ui.componentes.BarraProgreso
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.MarcaCheck
import com.psicoevalua.mpaz.ui.componentes.PantallaBase
import com.psicoevalua.mpaz.ui.componentes.VarianteBoton
import com.psicoevalua.mpaz.ui.theme.Motion
import com.psicoevalua.mpaz.ui.theme.Spacing

/** Pantalla 16 · Pregunta n de N (RF-12). Nunca muestra puntajes ni resultados. */
@Composable
fun PreguntasScreen(vm: PreguntasViewModel, onFinalizada: () -> Unit, onSalir: () -> Unit) {
    PantallaSegura() // el alumno no puede sacar capturas de las preguntas
    val s by vm.estado.collectAsState()
    val pregunta = s.actual

    // «Atrás» del sistema retrocede una pregunta; no deja salir a medias por accidente.
    BackHandler { vm.anterior() }

    if (s.cargando) {
        PantallaBase("Preguntas") {
            CircularProgressIndicator()
            Text("Cargando tu actividad…", style = MaterialTheme.typography.titleMedium)
        }
        return
    }

    if (pregunta == null) {
        PantallaBase("Preguntas") {
            Text(
                s.error ?: "No encontramos tu actividad. Pide ayuda a tu psicólogo.",
                style = MaterialTheme.typography.titleMedium
            )
            BotonGrande("Salir", onClick = onSalir)
        }
        return
    }

    PantallaBase("Pregunta ${s.indice + 1} de ${s.total}") {
        BarraProgreso(if (s.total == 0) 0f else (s.indice + 1).toFloat() / s.total)
        Text("«${pregunta.texto}»", style = MaterialTheme.typography.titleLarge)
        pregunta.opciones.forEachIndexed { i, texto ->
            Opcion(texto, seleccionada = s.opcionActual == i, onClick = { vm.elegir(i) })
        }
        s.error?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BotonGrande(
                "Anterior", onClick = vm::anterior,
                modifier = Modifier.weight(1f), enabled = s.indice > 0, variante = VarianteBoton.SECUNDARIO
            )
            if (s.esUltima) {
                BotonGrande(
                    texto = if (s.finalizando) "Finalizando…" else "Finalizar",
                    onClick = { vm.finalizar(onFinalizada) },
                    modifier = Modifier.weight(1f),
                    enabled = s.todasRespondidas && !s.finalizando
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

/**
 * Alternativa de respuesta. La selección se marca con el color de marca (Tinta), nunca
 * con verde ni rojo: en una prueba psicológica no hay respuestas «correctas» ni «incorrectas»,
 * y el color no debe insinuarlo. Tampoco rebota: la animación es corta y sobria.
 */
@Composable
private fun Opcion(texto: String, seleccionada: Boolean, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val suave = tween<Color>(Motion.Rapido, easing = Motion.Estandar)

    val fondo by animateColorAsState(
        if (seleccionada) c.primary.copy(alpha = 0.08f).compositeOver(c.surface) else c.surface,
        suave, label = "fondoOpcion"
    )
    val borde by animateColorAsState(if (seleccionada) c.primary else c.outline, suave, label = "bordeOpcion")
    val escalaCheck by animateFloatAsState(
        if (seleccionada) 1f else 0f,
        tween(Motion.Rapido, easing = if (seleccionada) Motion.Entra else Motion.Sale),
        label = "checkOpcion"
    )
    val relleno by animateColorAsState(if (seleccionada) c.primary else Color.Transparent, suave, label = "rellenoOpcion")

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .selectable(selected = seleccionada, onClick = onClick, role = Role.RadioButton),
        shape = MaterialTheme.shapes.medium,
        color = fondo,
        border = BorderStroke(if (seleccionada) 2.dp else 1.dp, borde)
    ) {
        Row(
            Modifier.padding(horizontal = Spacing.md, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(relleno)
                    .border(2.dp, if (seleccionada) c.primary else c.onSurfaceVariant, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                MarcaCheck(c.onPrimary, Modifier.size(16.dp).scale(escalaCheck), grosor = 2.dp)
            }
            Text(texto, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
