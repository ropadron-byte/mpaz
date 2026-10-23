package com.psicoevalua.mpaz.ui.psicologo.historial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.psicoevalua.mpaz.core.formatoFecha
import com.psicoevalua.mpaz.data.memory.RepositorioPsicologo
import com.psicoevalua.mpaz.domain.model.AplicacionVista
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HistorialUiState(
    val busqueda: String = "",
    val items: List<AplicacionVista> = emptyList(),
    val hayAplicaciones: Boolean = false
)

/** Filtra las aplicaciones de la sesión de uso actual según el texto de búsqueda (estudiante, fecha o instrumento). */
class HistorialViewModel(repositorio: RepositorioPsicologo) : ViewModel() {
    private val busqueda = MutableStateFlow("")

    val estado: StateFlow<HistorialUiState> = combine(busqueda, repositorio.aplicaciones()) { q, lista ->
        val texto = q.trim()
        val filtradas = lista
            .filter { v ->
                texto.isEmpty() || listOf(
                    v.estudiante.id,
                    v.estudiante.curso,
                    v.instrumento.nombre,
                    v.aplicacion.creadaEn.formatoFecha()
                ).any { it.contains(texto, ignoreCase = true) }
            }
            .sortedByDescending { it.aplicacion.creadaEn }
        HistorialUiState(q, filtradas, lista.isNotEmpty())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistorialUiState())

    fun onBusqueda(valor: String) {
        busqueda.value = valor
    }
}
