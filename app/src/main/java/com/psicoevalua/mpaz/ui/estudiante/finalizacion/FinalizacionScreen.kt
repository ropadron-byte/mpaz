package com.psicoevalua.mpaz.ui.estudiante.finalizacion

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.Pantalla

/**
 * Pantalla 17 · Finalización (RF-13): confirma el envío SIN mostrar puntajes ni resultados.
 * El estudiante no tiene sesión guardada, así que no hay nada que limpiar: «Salir» vuelve a Bienvenida.
 */
@Composable
fun FinalizacionScreen(onSalir: () -> Unit) {
    // Al terminar no se puede volver a las preguntas.
    BackHandler { onSalir() }

    Pantalla(titulo = null, desplazable = false) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("✔", style = MaterialTheme.typography.displayLarge, color = MaterialTheme.colorScheme.primary)
            Text("¡Listo!", style = MaterialTheme.typography.headlineLarge)
            Text(
                text = "Tus respuestas fueron enviadas.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Tu psicólogo las revisará. Aquí no se muestran resultados.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
            )
            BotonGrande(texto = "Salir", onClick = onSalir)
        }
    }
}
