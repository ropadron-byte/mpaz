package com.psicoevalua.mpaz.ui.estudiante.instrucciones

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.Pantalla

/** Pantalla 15 · Instrucciones: nombre, instrucciones, tiempo aproximado y «Comenzar». */
@Composable
fun InstruccionesScreen(
    viewModel: InstruccionesViewModel,
    onComenzar: (String) -> Unit,
    onVolver: () -> Unit,
) {
    val ui by viewModel.ui.collectAsState()
    val instrumento = ui.instrumento

    LaunchedEffect(ui.iniciada) {
        if (ui.iniciada && instrumento != null) {
            viewModel.consumirInicio()
            onComenzar(instrumento.aplicacionId)
        }
    }

    if (instrumento == null) {
        Pantalla(titulo = "Ingresar", onBack = onVolver) {
            Text(
                "No encontramos tu aplicación. Pide un código nuevo a tu psicólogo.",
                style = MaterialTheme.typography.bodyLarge,
            )
            BotonGrande(texto = "Volver", onClick = onVolver)
        }
        return
    }

    Pantalla(titulo = instrumento.nombre) {
        Text(instrumento.instrucciones, style = MaterialTheme.typography.bodyLarge)
        Text(
            text = "Tiempo aproximado: ${instrumento.minutos} minutos",
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(
            text = "${instrumento.preguntas.size} preguntas",
            style = MaterialTheme.typography.bodyLarge,
        )

        if (ui.error != null) {
            Text(
                text = ui.error.orEmpty(),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error,
            )
            BotonGrande(texto = "Volver", onClick = onVolver, secundario = true)
        } else {
            BotonGrande(texto = "Comenzar", onClick = viewModel::comenzar)
        }
    }
}
