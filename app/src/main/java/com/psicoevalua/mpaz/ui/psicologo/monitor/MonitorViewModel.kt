package com.psicoevalua.mpaz.ui.psicologo.monitor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.psicoevalua.mpaz.data.memory.RepositorioPsicologo
import com.psicoevalua.mpaz.domain.model.Aplicacion
import com.psicoevalua.mpaz.domain.model.EstadoAplicacion
import com.psicoevalua.mpaz.domain.model.Instrumento
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

enum class FiltroMonitor(val etiqueta: String) {
    TODAS("Todas"),
    PENDIENTES("Pendientes"),
    EN_DESARROLLO("En desarrollo"),
    FINALIZADAS("Finalizadas"),
}

data class ItemMonitor(
    val aplicacion: Aplicacion,
    val instrumento: String,
    val totalPreguntas: Int,
)

/** Pantalla 08 · Monitor (RF-06): lista de aplicaciones con estado y progreso, con filtros. */
class MonitorViewModel(private val repo: RepositorioPsicologo) : ViewModel() {

    private val _filtro = MutableStateFlow(FiltroMonitor.TODAS)
    val filtro: StateFlow<FiltroMonitor> = _filtro.asStateFlow()

    val items: StateFlow<List<ItemMonitor>> = combine(repo.aplicaciones, repo.instrumentos, _filtro) { apps, inst, f ->
        armar(apps, inst, f)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        armar(repo.aplicaciones.value, repo.instrumentos.value, FiltroMonitor.TODAS),
    )

    fun elegirFiltro(filtro: FiltroMonitor) {
        _filtro.value = filtro
    }

    private fun armar(apps: List<Aplicacion>, instrumentos: List<Instrumento>, filtro: FiltroMonitor): List<ItemMonitor> =
        apps
            .filter {
                when (filtro) {
                    FiltroMonitor.TODAS -> true
                    FiltroMonitor.PENDIENTES -> it.estado == EstadoAplicacion.PENDIENTE
                    FiltroMonitor.EN_DESARROLLO -> it.estado == EstadoAplicacion.EN_DESARROLLO
                    FiltroMonitor.FINALIZADAS -> it.finalizada
                }
            }
            .sortedByDescending { it.creadaEn }
            .map { app ->
                val instrumento = instrumentos.firstOrNull { it.id == app.instrumentoId }
                ItemMonitor(app, instrumento?.nombre ?: app.instrumentoId, instrumento?.preguntas?.size ?: 0)
            }

    companion object {
        fun factory(repo: RepositorioPsicologo): ViewModelProvider.Factory = viewModelFactory {
            initializer { MonitorViewModel(repo) }
        }
    }
}
