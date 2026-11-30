package com.psicoevalua.mpaz.ui.psicologo.catalogo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.psicoevalua.mpaz.data.memory.RepositorioPsicologo
import com.psicoevalua.mpaz.domain.model.Instrumento
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class CatalogoViewModel(repositorio: RepositorioPsicologo) : ViewModel() {
    val instrumentos: StateFlow<List<Instrumento>> = repositorio.catalogo()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), repositorio.instrumentos())
}