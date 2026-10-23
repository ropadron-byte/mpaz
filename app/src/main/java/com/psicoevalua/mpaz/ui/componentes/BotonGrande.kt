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

enum class VarianteBoton { PRINCIPAL, SECUNDARIO }

/** Botón grande y legible (usabilidad para distintas edades). */
@Composable
fun BotonGrande(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    variante: VarianteBoton = VarianteBoton.PRINCIPAL
) {
    val m = modifier.fillMaxWidth().heightIn(min = 56.dp)
    when (variante) {
        VarianteBoton.PRINCIPAL ->
            Button(onClick = onClick, modifier = m, enabled = enabled) {
                Text(texto, style = MaterialTheme.typography.titleMedium)
            }
        VarianteBoton.SECUNDARIO ->
            OutlinedButton(onClick = onClick, modifier = m, enabled = enabled) {
                Text(texto, style = MaterialTheme.typography.titleMedium)
            }
    }
}
