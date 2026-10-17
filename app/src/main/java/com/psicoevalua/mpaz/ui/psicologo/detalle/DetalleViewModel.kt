package com.psicoevalua.mpaz.ui.psicologo.detalle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.psicoevalua.mpaz.data.memory.RepositorioPsicologo
import com.psicoevalua.mpaz.domain.model.Instrumento

/** Pantalla 05 · Detalle (RF-03): carga el instrumento y registra la consulta en la auditoría. */
class DetalleViewModel(
    repo: RepositorioPsicologo,
    usuario: String,
    id: String,
) : ViewModel() {

    val instrumento: Instrumento? = repo.consultarInstrumento(usuario, id)

    companion object {
        fun factory(repo: RepositorioPsicologo, usuario: String, id: String): ViewModelProvider.Factory =
            viewModelFactory { initializer { DetalleViewModel(repo, usuario, id) } }
    }
}
