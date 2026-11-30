package com.psicoevalua.mpaz.ui.psicologo.auditoria

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.psicoevalua.mpaz.data.RepositorioPsicologo
import com.psicoevalua.mpaz.domain.model.RegistroAuditoria
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Auditoría del backend, del registro más reciente al más antiguo. */
class AuditoriaViewModel(private val repositorio: RepositorioPsicologo) : ViewModel() {

    val registros: StateFlow<List<RegistroAuditoria>> = repositorio.auditoria

    init {
        viewModelScope.launch {
            runCatching { repositorio.recargarAuditoria() }
        }
    }
}
