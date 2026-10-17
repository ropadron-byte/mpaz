package com.psicoevalua.mpaz.ui.componentes

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Botón grande y legible (usabilidad para distintas edades). [secundario] lo muestra con borde. */
@Composable
fun BotonGrande(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    secundario: Boolean = false,
) {
    val medidas = modifier
        .fillMaxWidth()
        .heightIn(min = 56.dp)
    if (secundario) {
        OutlinedButton(onClick = onClick, modifier = medidas, enabled = enabled) {
            Text(texto, style = MaterialTheme.typography.titleMedium)
        }
    } else {
        Button(onClick = onClick, modifier = medidas, enabled = enabled) {
            Text(texto, style = MaterialTheme.typography.titleMedium)
        }
    }
}
