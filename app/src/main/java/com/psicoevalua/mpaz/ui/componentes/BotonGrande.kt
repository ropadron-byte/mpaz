package com.psicoevalua.mpaz.ui.componentes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

enum class VarianteBoton { PRINCIPAL, SECUNDARIO }

/**
 * Botón grande y legible (usabilidad para distintas edades): 56 dp de alto,
 * por sobre el mínimo táctil de 48 dp, y radio 14 como el resto de la app.
 */
@Composable
fun BotonGrande(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    variante: VarianteBoton = VarianteBoton.PRINCIPAL
) {
    val m = modifier.fillMaxWidth().heightIn(min = 56.dp)
    val forma = MaterialTheme.shapes.medium
    when (variante) {
        VarianteBoton.PRINCIPAL ->
            Button(onClick = onClick, modifier = m, enabled = enabled, shape = forma) {
                Text(texto, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
            }
        VarianteBoton.SECUNDARIO ->
            OutlinedButton(
                onClick = onClick, modifier = m, enabled = enabled, shape = forma,
                // Borde con el color de marca (no el borde claro): el botón se ve como botón.
                border = BorderStroke(
                    1.5.dp,
                    if (enabled) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                )
            ) {
                Text(texto, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
            }
    }
}
