package com.psicoevalua.mpaz.ui.psicologo.detalle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.psicoevalua.mpaz.data.memory.RepositorioPsicologo
import com.psicoevalua.mpaz.domain.model.Instrumento
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class DetalleViewModel(repositorio: RepositorioPsicologo, instrumentoId: Int) : ViewModel() {

    init {
        repositorio.detalleInstrumento(instrumentoId) // registra la consulta una sola vez
    }

    val instrumento: StateFlow<Instrumento?> = repositorio.catalogo()
        .map { lista -> lista.firstOrNull { it.id == instrumentoId } }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            repositorio.instrumentos().firstOrNull { it.id == instrumentoId }
        )
}