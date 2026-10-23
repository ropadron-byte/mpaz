package com.psicoevalua.mpaz.ui.comun

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.PantallaBase
import com.psicoevalua.mpaz.ui.componentes.VarianteBoton

/** Pantalla 01 · Bienvenida: elegir perfil. */
@Composable
fun BienvenidaScreen(onPsicologo: () -> Unit, onEstudiante: () -> Unit) {
    PantallaBase("MPAZ PsicoEvalúa") {
        Text(
            "Herramienta de apoyo supervisada. No emite diagnósticos.",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(8.dp))
        BotonGrande("Soy psicólogo PIE", onClick = onPsicologo)
        BotonGrande("Soy estudiante (tengo código)", onClick = onEstudiante, variante = VarianteBoton.SECUNDARIO)
        Spacer(Modifier.height(8.dp))
        Text("Demo con datos ficticios", style = MaterialTheme.typography.bodySmall)
    }
}
