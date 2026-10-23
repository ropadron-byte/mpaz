package com.psicoevalua.mpaz.ui.estudiante.instrucciones

import androidx.lifecycle.ViewModel
import com.psicoevalua.mpaz.data.memory.RepositorioEstudiante
import com.psicoevalua.mpaz.domain.model.Instrumento

/** Carga solo el instrumento asignado a la aplicación; «Comenzar» pone la aplicación en desarrollo. */
class InstruccionesViewModel(
    private val repositorio: RepositorioEstudiante,
    private val aplicacionId: Int
) : ViewModel() {

    val instrumento: Instrumento? = repositorio.instrumentoAsignado(aplicacionId)

    fun comenzar(onListo: () -> Unit) {
        repositorio.comenzar(aplicacionId)
        onListo()
    }
}
