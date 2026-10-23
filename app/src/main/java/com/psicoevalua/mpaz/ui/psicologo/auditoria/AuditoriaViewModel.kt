package com.psicoevalua.mpaz.ui.psicologo.auditoria

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.psicoevalua.mpaz.data.memory.RepositorioPsicologo
import com.psicoevalua.mpaz.domain.model.RegistroAuditoria
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

/** Expone el registro de auditoría en memoria (el más reciente primero). Se reinicia al cerrar la app. */
class AuditoriaViewModel(repositorio: RepositorioPsicologo) : ViewModel() {
    val registros: StateFlow<List<RegistroAuditoria>> =
        repositorio.auditoria().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
