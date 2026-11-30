package com.psicoevalua.mpaz.ui.psicologo.detalle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import com.psicoevalua.mpaz.domain.model.EstadoInstrumento
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.ChipEstado
import com.psicoevalua.mpaz.ui.componentes.PantallaBase
import com.psicoevalua.mpaz.ui.componentes.Tarjeta
import com.psicoevalua.mpaz.ui.componentes.VarianteBoton

@Composable
fun DetalleScreen(
    vm: DetalleViewModel,
    onVolver: () -> Unit,
    onAplicar: (Int) -> Unit,
    onEditar: (Int) -> Unit
) {
    val actual by vm.instrumento.collectAsState()
    val cargando by vm.cargando.collectAsState()
    val error by vm.error.collectAsState()
    val i = actual
    PantallaBase(i?.nombre ?: "Instrumento", onVolver = onVolver) {
        if (i == null) {
            Text(if (cargando) "Cargando…" else error ?: "No se encontró el instrumento.")
            return@PantallaBase
        }
        error?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
        if (cargando) {
            CircularProgressIndicator()
        }
        ChipEstado(i.estado)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Tipo: ${i.tipo}", style = MaterialTheme.typography.bodyLarge)
            Text("Nivel: ${i.nivelEdad} · ${i.minutos} min · ${i.totalPreguntas} ítems", style = MaterialTheme.typography.bodyLarge)
            Text("Escala: ${i.escalaTexto}", style = MaterialTheme.typography.bodyLarge)
        }

        val textoRegla = i.regla?.descripcion ?: when (i.estado) {
            EstadoInstrumento.PENDIENTE_AUTORIZACION ->
                "Este instrumento no permite calcular puntaje (falta autorización o licencia)."
            else -> "Este instrumento no tiene una regla de puntaje definida."
        }
        Tarjeta {
            Text(textoRegla, style = MaterialTheme.typography.bodyMedium)
        }

        Text("Instrucciones", style = MaterialTheme.typography.titleMedium)
        Text(i.instrucciones, style = MaterialTheme.typography.bodyLarge)

        if (i.preguntas.isNotEmpty()) {
            Text("Ítems", style = MaterialTheme.typography.titleMedium)
            Tarjeta {
                i.preguntas.forEachIndexed { n, p ->
                    Text("${n + 1}. ${p.texto}", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        BotonGrande(
            texto = "Aplicar este instrumento",
            onClick = { onAplicar(i.id) },
            enabled = i.estado == EstadoInstrumento.DISPONIBLE
        )
        if (i.estado != EstadoInstrumento.DISPONIBLE) {
            Text(
                "Solo se pueden aplicar instrumentos disponibles.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        BotonGrande("Editar instrumento", onClick = { onEditar(i.id) }, variante = VarianteBoton.SECUNDARIO)
    }
}