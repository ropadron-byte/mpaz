package com.psicoevalua.mpaz.ui.componentes

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Shape

/** Forma de los campos de texto: igual que botones y tarjetas (radio 14). */
@Composable
fun formaCampo(): Shape = MaterialTheme.shapes.medium

/**
 * Colores de los campos de texto. El borde en reposo usa el gris azulado del texto
 * (no el borde claro de las tarjetas) para que el campo se distinga bien del fondo.
 */
@Composable
fun coloresCampo(): TextFieldColors {
    val c = MaterialTheme.colorScheme
    return OutlinedTextFieldDefaults.colors(
        focusedBorderColor = c.primary,
        unfocusedBorderColor = c.onSurfaceVariant,
        focusedContainerColor = c.surface,
        unfocusedContainerColor = c.surface,
        errorContainerColor = c.surface,
        disabledContainerColor = c.background,
        focusedLabelColor = c.primary,
        unfocusedLabelColor = c.onSurfaceVariant,
        cursorColor = c.primary,
        focusedPlaceholderColor = c.onSurfaceVariant,
        unfocusedPlaceholderColor = c.onSurfaceVariant,
    )
}
