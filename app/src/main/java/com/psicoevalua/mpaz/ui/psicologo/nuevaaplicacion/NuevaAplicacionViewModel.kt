package com.psicoevalua.mpaz.ui.psicologo.nuevaaplicacion

import androidx.lifecycle.ViewModel
import com.psicoevalua.mpaz.data.memory.RepositorioPsicologo
import com.psicoevalua.mpaz.domain.model.EstadoInstrumento
import com.psicoevalua.mpaz.domain.model.Estudiante
import com.psicoevalua.mpaz.domain.model.Instrumento
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class NuevaUiState(
    val instrumentos: List<Instrumento> = emptyList(),
    val estudiantes: List<Estudiante> = emptyList(),
    val instrumentoId: Int? = null,
    val estudianteId: String? = null,
    val error: String? = null
) {
    val listo: Boolean get() = instrumentoId != null && estudianteId != null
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
        val instrumentoId = e.instrumentoId ?: return
        val estudianteId = e.estudianteId ?: return
        try {
            onCreada(repositorio.crearAplicacion(instrumentoId, estudianteId).id)
        } catch (ex: Exception) {
            _estado.update { it.copy(error = ex.message ?: "No se pudo crear la aplicación.") }
        }
    }
}
