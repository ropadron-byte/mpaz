package com.psicoevalua.mpaz.ui.componentes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.psicoevalua.mpaz.ui.theme.Spacing

/**
 * Estructura común: barra superior + columna con margen (con o sin scroll).
 * En tabletas el contenido se limita a 640 dp de ancho y se centra, para que
 * las líneas de texto no queden demasiado largas.
 */
@Composable
fun PantallaBase(
    titulo: String,
    subtitulo: String? = null,
    onVolver: (() -> Unit)? = null,
    scroll: Boolean = true,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Scaffold(topBar = { TopBar(titulo, subtitulo, onVolver) }) { padding ->
        Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize()
                    .then(if (scroll) Modifier.verticalScroll(rememberScrollState()) else Modifier)
                    .padding(Spacing.md),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = contenido
            )
        }
    }
}
