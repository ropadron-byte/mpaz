package com.psicoevalua.mpaz.ui.componentes

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import com.psicoevalua.mpaz.ui.theme.MpazTheme

/**
 * Barra superior común: título, subtítulo opcional, botón volver y acciones opcionales.
 * En modo claro va en Tinta; en modo oscuro usa la superficie oscura para no encandilar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar(
    titulo: String,
    subtitulo: String? = null,
    onVolver: (() -> Unit)? = null,
    acciones: @Composable RowScope.() -> Unit = {}
) {
    val extra = MpazTheme.extra
    TopAppBar(
        title = {
            Column {
                Text(
                    titulo, style = MaterialTheme.typography.titleMedium,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                if (subtitulo != null) {
                    Text(
                        subtitulo, style = MaterialTheme.typography.labelMedium,
                        color = extra.sobreBarra.copy(alpha = 0.8f)
                    )
                }
            }
        },
        navigationIcon = {
            if (onVolver != null) {
                TextButton(
                    onClick = onVolver,
                    colors = ButtonDefaults.textButtonColors(contentColor = extra.sobreBarra)
                ) { Text("‹ Atrás", style = MaterialTheme.typography.labelLarge) }
            }
        },
        actions = acciones,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = extra.barra,
            scrolledContainerColor = extra.barra,
            navigationIconContentColor = extra.sobreBarra,
            titleContentColor = extra.sobreBarra,
            actionIconContentColor = extra.sobreBarra
        )
    )
}
