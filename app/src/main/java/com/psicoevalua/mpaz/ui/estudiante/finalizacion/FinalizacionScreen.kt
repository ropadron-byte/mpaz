package com.psicoevalua.mpaz.ui.estudiante.finalizacion

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.MarcaCheck
import com.psicoevalua.mpaz.ui.componentes.PantallaBase
import com.psicoevalua.mpaz.ui.theme.Motion
import com.psicoevalua.mpaz.ui.theme.MpazTheme

/** Pantalla 17 · Finalización (RF-13). NO muestra puntajes ni resultados. */
@Composable
fun FinalizacionScreen(vm: FinalizacionViewModel, onSalir: () -> Unit) {
    BackHandler { vm.salir(onSalir) }

    // Único rebote de la app: confirma que las respuestas se enviaron.
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val escala by animateFloatAsState(if (visible) 1f else 0f, Motion.resorte(), label = "escalaCheck")

    PantallaBase("¡Listo!") {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(
                Modifier.size(72.dp).clip(CircleShape).background(MpazTheme.extra.exito),
                contentAlignment = Alignment.Center
            ) {
                MarcaCheck(
                    MaterialTheme.colorScheme.background,
                    Modifier.size(40.dp).scale(escala),
                    grosor = 4.dp
                )
            }
        }
        Text(
            "Tus respuestas fueron enviadas.",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Text(
            "Tu psicólogo las revisará. Aquí no se muestran resultados.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        BotonGrande("Salir", onClick = { vm.salir(onSalir) })
    }
}
