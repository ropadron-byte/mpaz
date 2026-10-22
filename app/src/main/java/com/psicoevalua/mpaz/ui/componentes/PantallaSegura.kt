package com.psicoevalua.mpaz.ui.componentes

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext

/** Bloquea capturas de pantalla (FLAG_SECURE) mientras la pantalla está visible. */
@Composable
fun PantallaSegura() {
    val context = LocalContext.current
    DisposableEffect(Unit) {
        val window = context.buscarActividad()?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE) }
    }
}

private fun Context.buscarActividad(): Activity? {
    var c: Context = this
    while (c is ContextWrapper) {
        if (c is Activity) return c
        c = c.baseContext
    }
    return null
}
