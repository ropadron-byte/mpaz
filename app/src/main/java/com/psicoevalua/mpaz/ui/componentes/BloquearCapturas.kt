package com.psicoevalua.mpaz.ui.componentes

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext

/**
 * Mientras esté en la composición, la ventana bloquea capturas y grabación de pantalla (FLAG_SECURE).
 * Se usa en la pantalla de respuestas y puntaje (pantalla 09).
 */
@Composable
fun BloquearCapturas() {
    val context = LocalContext.current
    DisposableEffect(context) {
        val ventana = context.buscarActividad()?.window
        ventana?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        onDispose { ventana?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE) }
    }
}

private fun Context.buscarActividad(): Activity? {
    var actual: Context = this
    while (actual is ContextWrapper) {
        if (actual is Activity) return actual
        actual = actual.baseContext
    }
    return null
}
