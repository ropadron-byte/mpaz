package com.psicoevalua.mpaz.ui.psicologo.nuevaaplicacion

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.Pantalla

/** Pantalla 06 · Nueva aplicación: instrumento, estudiante ficticio y «Crear y generar código». */
@Composable
fun NuevaAplicacionScreen(
    viewModel: NuevaAplicacionViewModel,
    onCreada: (String) -> Unit,
    onBack: () -> Unit,
) {
    val ui by viewModel.ui.collectAsState()

    LaunchedEffect(ui.aplicacionCreadaId) {
        val id = ui.aplicacionCreadaId
        if (id != null) {
            viewModel.consumirAplicacionCreada()
            onCreada(id)
        }
    }

    Pantalla(titulo = "Nueva aplicación", onBack = onBack) {
        Selector(
            etiqueta = "Instrumento",
            seleccion = ui.instrumentos.firstOrNull { it.id == ui.instrumentoId }?.nombre,
            placeholder = "Elige un instrumento",
            opciones = ui.instrumentos.map { it.id to it.nombre },
            onElegir = viewModel::elegirInstrumento,
        )
        Selector(
            etiqueta = "Estudiante",
            seleccion = ui.estudiantes.firstOrNull { it.id == ui.estudianteId }?.etiqueta,
            placeholder = "Elige un estudiante",
            opciones = ui.estudiantes.map { it.id to it.etiqueta },
            onElegir = viewModel::elegirEstudiante,
        )
        Text(
            text = "Solo identificadores ficticios.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (ui.error != null) {
            Text(
                text = ui.error.orEmpty(),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyLarge,
            )
        }

        BotonGrande(texto = "Crear y generar código", onClick = viewModel::crear)
    }
}

/** Lista desplegable simple (menú de Material), sin APIs experimentales. */
@Composable
private fun Selector(
    etiqueta: String,
    seleccion: String?,
    placeholder: String,
    opciones: List<Pair<String, String>>,
    onElegir: (String) -> Unit,
) {
    var abierto by remember { mutableStateOf(false) }

    Column {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Box {
            OutlinedButton(
                onClick = { abierto = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
            ) {
                Text(
                    text = seleccion ?: placeholder,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text("▾")
            }
            DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
                opciones.forEach { (id, texto) ->
                    DropdownMenuItem(
                        text = { Text(texto, style = MaterialTheme.typography.bodyLarge) },
                        onClick = {
                            onElegir(id)
                            abierto = false
                        },
                    )
                }
            }
        }
    }
}
