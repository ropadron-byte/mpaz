package com.psicoevalua.mpaz.ui.componentes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.unit.dp
import com.psicoevalua.mpaz.ui.theme.MpazTheme
import com.psicoevalua.mpaz.ui.theme.Spacing

/**
 * Aviso OBLIGATORIO siempre que se muestre un puntaje.
 * Va marcado con el amarillo "marcador": es lo único que no se puede pasar por alto.
 */
@Composable
fun AvisoPuntaje(modifier: Modifier = Modifier) {
    val marcador = MpazTheme.extra.marcador
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = marcador.copy(alpha = 0.22f).compositeOver(MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, marcador)
    ) {
        Text(
            "Puntaje de prueba, no es interpretación profesional. " +
                "Esta aplicación no emite diagnósticos ni recomendaciones clínicas.",
            modifier = Modifier.padding(Spacing.md),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
