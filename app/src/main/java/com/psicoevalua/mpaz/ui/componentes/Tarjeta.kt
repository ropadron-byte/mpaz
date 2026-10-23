package com.psicoevalua.mpaz.ui.componentes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.psicoevalua.mpaz.ui.theme.Spacing

/**
 * Tarjeta plana con borde (radio 14, sin sombra). Si recibe [onClick] es tocable
 * y respeta el alto táctil mínimo de 48 dp; si no, es solo un contenedor.
 */
@Composable
fun Tarjeta(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    colorFondo: Color = MaterialTheme.colorScheme.surface,
    colorBorde: Color = MaterialTheme.colorScheme.outline,
    espaciado: Dp = Spacing.sm,
    contenido: @Composable ColumnScope.() -> Unit
) {
    val base = modifier.fillMaxWidth().heightIn(min = 48.dp)
    val forma = MaterialTheme.shapes.medium
    val borde = BorderStroke(1.dp, colorBorde)
    val interior: @Composable () -> Unit = {
        Column(
            Modifier.fillMaxWidth().padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(espaciado),
            content = contenido
        )
    }
    if (onClick != null) {
        Surface(onClick = onClick, modifier = base, shape = forma, color = colorFondo, border = borde, content = interior)
    } else {
        Surface(modifier = base, shape = forma, color = colorFondo, border = borde, content = interior)
    }
}
