package com.psicoevalua.mpaz.ui.comun

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.Pantalla

/** Pantalla 01 · Bienvenida: elegir perfil. */
@Composable
fun BienvenidaScreen(
    onPsicologo: () -> Unit,
    onEstudiante: () -> Unit,
) {
    Pantalla(titulo = null) {
        Spacer(Modifier.height(48.dp))
        Text(
            text = "MPAZ PsicoEvalúa",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = "Herramienta de apoyo supervisada. No emite diagnósticos.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(24.dp))
        BotonGrande(texto = "Soy psicólogo PIE", onClick = onPsicologo)
        BotonGrande(texto = "Soy estudiante (tengo código)", onClick = onEstudiante, secundario = true)
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Demo con datos ficticios",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
