package com.psicoevalua.mpaz.ui.psicologo.monitor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.psicoevalua.mpaz.data.memory.RepositorioPsicologo
import com.psicoevalua.mpaz.domain.model.AplicacionVista
import com.psicoevalua.mpaz.domain.model.EstadoAplicacion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

enum class FiltroMonitor(val etiqueta: String, val estado: EstadoAplicacion?) {
    TODAS("Todas", null),
    PENDIENTES("Pendientes", EstadoAplicacion.PENDIENTE),
    EN_DESARROLLO("En desarrollo", EstadoAplicacion.EN_DESARROLLO),
    FINALIZADAS("Finalizadas", EstadoAplicacion.FINALIZADA),
    REVISADAS("Revisadas", EstadoAplicacion.REVISADA)
}

data class MonitorUiState(
    val filtro: FiltroMonitor = FiltroMonitor.TODAS,
    val items: List<AplicacionVista> = emptyList()
)

class MonitorViewModel(repositorio: RepositorioPsicologo) : ViewModel() {
    private val filtro = MutableStateFlow(FiltroMonitor.TODAS)

    val estado: StateFlow<MonitorUiState> = combine(filtro, repositorio.aplicaciones()) { f, lista ->
        MonitorUiState(f, lista.filter { f.estado == null || it.aplicacion.estado == f.estado })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MonitorUiState())

    fun elegir(f: FiltroMonitor) {
        filtro.value = f
    }
}
