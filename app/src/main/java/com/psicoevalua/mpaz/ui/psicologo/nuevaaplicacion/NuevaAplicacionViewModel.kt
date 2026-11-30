package com.psicoevalua.mpaz.ui.psicologo.nuevaaplicacion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.psicoevalua.mpaz.data.RepositorioPsicologo
import com.psicoevalua.mpaz.data.remote.ApiException
import com.psicoevalua.mpaz.domain.model.EstadoInstrumento
import com.psicoevalua.mpaz.domain.model.Estudiante
import com.psicoevalua.mpaz.domain.model.Instrumento
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NuevaUiState(
    val instrumentos: List<Instrumento> = emptyList(),
    val estudiantes: List<Estudiante> = emptyList(),
    val instrumentoId: Int? = null,
    val estudianteId: String? = null,
    val cargando: Boolean = false,
    val error: String? = null
) {
    val listo: Boolean get() = instrumentoId != null && estudianteId != null && !cargando
}

class NuevaAplicacionViewModel(
    private val repositorio: RepositorioPsicologo,
    instrumentoInicial: Int?
) : ViewModel() {

    private val disponibles = repositorio.instrumentos().filter { it.estado == EstadoInstrumento.DISPONIBLE }

    private val _estado = MutableStateFlow(
        NuevaUiState(
            instrumentos = disponibles,
            estudiantes = repositorio.estudiantes(),
            instrumentoId = instrumentoInicial?.takeIf { id -> disponibles.any { it.id == id } }
        )
    )
    val estado: StateFlow<NuevaUiState> = _estado.asStateFlow()

    fun elegirInstrumento(id: Int) = _estado.update { it.copy(instrumentoId = id, error = null) }
    fun elegirEstudiante(id: String) = _estado.update { it.copy(estudianteId = id, error = null) }

    fun crear(onCreada: (Int) -> Unit) {
        val e = _estado.value
        if (e.cargando) return
        val instrumentoId = e.instrumentoId ?: return
        val estudianteId = e.estudianteId ?: return

        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, error = null) }
            try {
                val creada = repositorio.crearAplicacion(instrumentoId, estudianteId)
                _estado.update { it.copy(cargando = false) }
                onCreada(creada.id)
            } catch (ex: ApiException) {
                _estado.update { it.copy(cargando = false, error = ex.message) }
            } catch (ex: Exception) {
                _estado.update {
                    it.copy(cargando = false, error = ex.message ?: "No se pudo crear la aplicación.")
                }
            }
        }
    }
}
