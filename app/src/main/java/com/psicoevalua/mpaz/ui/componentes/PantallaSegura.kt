package com.psicoevalua.mpaz.ui.componentes

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext

/** Cuántas pantallas protegidas hay abiertas a la vez (al navegar entre dos, se superponen un instante). */
private var pantallasProtegidas = 0

/** Bloquea capturas de pantalla (FLAG_SECURE) mientras alguna pantalla protegida está visible. */
@Composable
fun PantallaSegura() {
    val context = LocalContext.current
    DisposableEffect(Unit) {
        val window = context.buscarActividad()?.window
        pantallasProtegidas++
        window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        onDispose {
            pantallasProtegidas--
            if (pantallasProtegidas <= 0) {
                pantallasProtegidas = 0
                window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            }
        }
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