package com.psicoevalua.mpaz.ui.estudiante.finalizacion

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.PantallaBase

/** Pantalla 17 · Finalización (RF-13). NO muestra puntajes ni resultados. */
@Composable
fun FinalizacionScreen(vm: FinalizacionViewModel, onSalir: () -> Unit) {
    BackHandler { vm.salir(onSalir) }

    PantallaBase("¡Listo!") {
        Text("✔", style = MaterialTheme.typography.displayMedium, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        Text(
            "Tus respuestas fueron enviadas.",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Text(
            "Tu psicólogo las revisará. Aquí no se muestran resultados.",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        BotonGrande("Salir", onClick = { vm.salir(onSalir) })
    }
}
