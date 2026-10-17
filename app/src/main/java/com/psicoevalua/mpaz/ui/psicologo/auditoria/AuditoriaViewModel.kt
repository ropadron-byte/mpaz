package com.psicoevalua.mpaz.ui.psicologo.auditoria

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.psicoevalua.mpaz.data.memory.RepositorioPsicologo
import com.psicoevalua.mpaz.domain.model.RegistroAuditoria
import kotlinx.coroutines.flow.StateFlow

/** Pantalla 12 · Auditoría (RF-17): expone el registro en memoria, más reciente primero. */
class AuditoriaViewModel(repo: RepositorioPsicologo) : ViewModel() {

    val registros: StateFlow<List<RegistroAuditoria>> = repo.auditoria

    companion object {
        fun factory(repo: RepositorioPsicologo): ViewModelProvider.Factory = viewModelFactory {
            initializer { AuditoriaViewModel(repo) }
        }
    }
}
