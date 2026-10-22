package com.psicoevalua.mpaz.ui.psicologo.codigo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.psicoevalua.mpaz.data.memory.RepositorioPsicologo
import com.psicoevalua.mpaz.domain.model.AplicacionVista
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class CodigoViewModel(
    private val repositorio: RepositorioPsicologo,
    private val aplicacionId: Int
) : ViewModel() {
    val vista: StateFlow<AplicacionVista?> =
        repositorio.aplicacion(aplicacionId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun renovar() = repositorio.renovarCodigo(aplicacionId)
}
