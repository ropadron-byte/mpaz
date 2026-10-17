package com.psicoevalua.mpaz.ui.psicologo.catalogo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.psicoevalua.mpaz.data.memory.RepositorioPsicologo
import com.psicoevalua.mpaz.domain.model.Instrumento
import kotlinx.coroutines.flow.StateFlow

/** Pantalla 04 · Catálogo (RF-02): expone la lista de instrumentos con su estado. */
class CatalogoViewModel(repo: RepositorioPsicologo) : ViewModel() {

    val instrumentos: StateFlow<List<Instrumento>> = repo.instrumentos

    companion object {
        fun factory(repo: RepositorioPsicologo): ViewModelProvider.Factory = viewModelFactory {
            initializer { CatalogoViewModel(repo) }
        }
    }
}
