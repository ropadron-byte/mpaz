package com.psicoevalua.mpaz.ui.componentes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Estructura común de las pantallas: barra superior (si hay [titulo]) y una columna con margen.
 * Con [desplazable] = false el contenido no hace scroll por sí mismo (útil si incluye un LazyColumn con weight).
 */
@Composable
fun Pantalla(
    titulo: String?,
    modifier: Modifier = Modifier,
    subtitulo: String? = null,
    onBack: (() -> Unit)? = null,
    acciones: @Composable RowScope.() -> Unit = {},
    desplazable: Boolean = true,
    contenido: @Composable ColumnScope.() -> Unit,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            if (titulo != null) TopBar(titulo = titulo, subtitulo = subtitulo, onBack = onBack, acciones = acciones)
        },
    ) { padding ->
        val base = Modifier
            .fillMaxSize()
            .padding(padding)
        Column(
            modifier = (if (desplazable) base.verticalScroll(rememberScrollState()) else base)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            content = contenido,
        )
    }
}
