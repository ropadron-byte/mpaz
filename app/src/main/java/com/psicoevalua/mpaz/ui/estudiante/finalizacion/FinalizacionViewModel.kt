package com.psicoevalua.mpaz.ui.estudiante.finalizacion

import androidx.lifecycle.ViewModel

/**
 * El estudiante no tiene sesión guardada ni datos que limpiar: su acceso era temporal.
 * Al salir se vuelve a Bienvenida con la pila de navegación vacía, así no puede regresar a sus respuestas.
 */
class FinalizacionViewModel : ViewModel() {
    fun salir(onListo: () -> Unit) = onListo()
}
