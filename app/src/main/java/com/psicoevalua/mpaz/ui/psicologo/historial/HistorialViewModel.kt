package com.psicoevalua.mpaz.ui.psicologo.historial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.psicoevalua.mpaz.data.memory.RepositorioPsicologo
import com.psicoevalua.mpaz.domain.model.Aplicacion
import com.psicoevalua.mpaz.domain.model.Instrumento
import com.psicoevalua.mpaz.ui.componentes.formatearFecha
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class ItemHistorial(
    val aplicacion: Aplicacion,
    val instrumento: String,
    val fecha: String,
)

/** Pantalla 11 · Historial (RF-10): aplicaciones de la sesión de uso actual, con búsqueda. */
class HistorialViewModel(repo: RepositorioPsicologo) : ViewModel() {

    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    val items: StateFlow<List<ItemHistorial>> = combine(repo.aplicaciones, repo.instrumentos, _busqueda) { apps, inst, texto ->
        armar(apps, inst, texto)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        armar(repo.aplicaciones.value, repo.instrumentos.value, ""),
    )

    fun onBusqueda(texto: String) {
        _busqueda.value = texto
    }

    /** Busca por estudiante, fecha (dd-MM) o nombre del instrumento. */
    private fun armar(apps: List<Aplicacion>, instrumentos: List<Instrumento>, texto: String): List<ItemHistorial> {
        val buscado = texto.trim().lowercase()
        return apps
            .sortedByDescending { it.creadaEn }
            .map { app ->
                ItemHistorial(
                    aplicacion = app,
                    instrumento = instrumentos.firstOrNull { it.id == app.instrumentoId }?.nombre ?: app.instrumentoId,
                    fecha = formatearFecha(app.creadaEn),
                )
            }
            .filter { item ->
                buscado.isEmpty() ||
                    item.aplicacion.estudianteId.lowercase().contains(buscado) ||
                    item.fecha.contains(buscado) ||
                    item.instrumento.lowercase().contains(buscado)
            }
    }

    companion object {
        fun factory(repo: RepositorioPsicologo): ViewModelProvider.Factory = viewModelFactory {
            initializer { HistorialViewModel(repo) }
        }
    }
}
