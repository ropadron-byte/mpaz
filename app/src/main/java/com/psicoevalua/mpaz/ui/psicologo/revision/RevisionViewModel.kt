package com.psicoevalua.mpaz.ui.psicologo.revision

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.psicoevalua.mpaz.data.memory.RepositorioPsicologo
import com.psicoevalua.mpaz.domain.model.Revision
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class RevisionViewModel(
    private val repositorio: RepositorioPsicologo,
    private val aplicacionId: Int
) : ViewModel() {

    init {
        repositorio.registrarConsulta(aplicacionId) // queda en la auditoría (RF-17)
    }

    val revision: StateFlow<Revision?> =
        repositorio.revision(aplicacionId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun marcarRevisada() = repositorio.marcarRevisada(aplicacionId)
}
