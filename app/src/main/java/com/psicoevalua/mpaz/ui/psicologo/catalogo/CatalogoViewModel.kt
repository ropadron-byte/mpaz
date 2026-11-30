package com.psicoevalua.mpaz.ui.psicologo.catalogo

import androidx.lifecycle.ViewModel
import com.psicoevalua.mpaz.data.RepositorioPsicologo
import com.psicoevalua.mpaz.domain.model.Instrumento
import kotlinx.coroutines.flow.StateFlow

class CatalogoViewModel(repositorio: RepositorioPsicologo) : ViewModel() {
    /** Caché observable que el repositorio refresca al iniciar sesión y tras cada cambio. */
    val instrumentos: StateFlow<List<Instrumento>> = repositorio.catalogo
}
