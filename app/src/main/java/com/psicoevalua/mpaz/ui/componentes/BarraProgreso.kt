package com.psicoevalua.mpaz.ui.componentes

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.psicoevalua.mpaz.ui.theme.Motion

/** Progreso con el color de marca; el avance se anima porque responde a una acción. */
@Composable
fun BarraProgreso(progreso: Float, modifier: Modifier = Modifier) {
    val animado by animateFloatAsState(
        targetValue = progreso,
        animationSpec = tween(Motion.Base, easing = Motion.Estandar),
        label = "progreso"
    )
    LinearProgressIndicator(
        progress = { animado },
        modifier = modifier.fillMaxWidth().height(8.dp).clip(MaterialTheme.shapes.small),
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.outline
    )
}
