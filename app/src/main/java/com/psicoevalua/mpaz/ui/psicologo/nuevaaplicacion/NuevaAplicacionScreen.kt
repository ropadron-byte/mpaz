package com.psicoevalua.mpaz.ui.psicologo.nuevaaplicacion

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.PantallaBase
import com.psicoevalua.mpaz.ui.componentes.SelectorDesplegable

@Composable
fun NuevaAplicacionScreen(vm: NuevaAplicacionViewModel, onVolver: () -> Unit, onCreada: (Int) -> Unit) {
    val s by vm.estado.collectAsState()

    PantallaBase("Nueva aplicación", onVolver = onVolver) {
        SelectorDesplegable(
            etiqueta = "Instrumento",
            seleccionado = s.instrumentos.firstOrNull { it.id == s.instrumentoId },
            opciones = s.instrumentos,
            texto = { it.nombre },
            onSeleccion = { vm.elegirInstrumento(it.id) }
        )
        SelectorDesplegable(
            etiqueta = "Estudiante (ficticio)",
            seleccionado = s.estudiantes.firstOrNull { it.id == s.estudianteId },
            opciones = s.estudiantes,
            texto = { "${it.id} · ${it.curso}" },
            onSeleccion = { vm.elegirEstudiante(it.id) }
        )
        Text("Solo identificadores ficticios.", style = MaterialTheme.typography.bodySmall)
        s.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        BotonGrande(
            texto = if (s.cargando) "Creando…" else "Crear y generar código",
            onClick = { vm.crear(onCreada) },
            enabled = s.listo
        )
    }
}
