package com.psicoevalua.mpaz.ui.comun

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.ui.unit.dp
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.VarianteBoton
import com.psicoevalua.mpaz.ui.theme.MpazTheme
import com.psicoevalua.mpaz.ui.theme.Spacing

/** Pantalla 01 · Bienvenida: elegir perfil. */
@Composable
fun BienvenidaScreen(onPsicologo: () -> Unit, onEstudiante: () -> Unit) {
    val extra = MpazTheme.extra
    // Cabecera de marca: solo se redondean las esquinas de abajo (radio 24)
    val formaCabecera = MaterialTheme.shapes.large.copy(
        topStart = CornerSize(0.dp), topEnd = CornerSize(0.dp)
    )

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(formaCabecera)
                .background(extra.barra)
                .statusBarsPadding()
                .padding(horizontal = Spacing.lg, vertical = Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            Text(
                "MPAZ PsicoEvalúa",
                style = MaterialTheme.typography.displayMedium,
                color = extra.sobreBarra
            )
            Text(
                "Herramienta de apoyo supervisada. No emite diagnósticos.",
                style = MaterialTheme.typography.bodyLarge,
                color = extra.sobreBarra.copy(alpha = 0.85f)
            )
        }
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier
                    .widthIn(max = 640.dp)
                    .navigationBarsPadding()
                    .padding(Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BotonGrande("Soy psicólogo PIE", onClick = onPsicologo)
                BotonGrande("Soy estudiante (tengo código)", onClick = onEstudiante, variante = VarianteBoton.SECUNDARIO)
                Spacer(Modifier.height(Spacing.sm))
                Text(
                    "Demo con datos ficticios",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
