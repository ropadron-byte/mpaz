package com.psicoevalua.mpaz.ui.psicologo.catalogo

import androidx.lifecycle.ViewModel
import com.psicoevalua.mpaz.data.memory.RepositorioPsicologo
import com.psicoevalua.mpaz.domain.model.Instrumento

class CatalogoViewModel(repositorio: RepositorioPsicologo) : ViewModel() {
    val instrumentos: List<Instrumento> = repositorio.instrumentos()
}
