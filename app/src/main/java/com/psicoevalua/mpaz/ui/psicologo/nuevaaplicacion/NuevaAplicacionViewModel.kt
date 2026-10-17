package com.psicoevalua.mpaz.ui.psicologo.nuevaaplicacion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.psicoevalua.mpaz.data.memory.RepositorioPsicologo
import com.psicoevalua.mpaz.domain.model.EstadoInstrumento
import com.psicoevalua.mpaz.domain.model.Estudiante
import com.psicoevalua.mpaz.domain.model.Instrumento
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class NuevaAplicacionUiState(
    /** Solo instrumentos disponibles. */
    val instrumentos: List<Instrumento>,
    val estudiantes: List<Estudiante>,
    val instrumentoId: String? = null,
    val estudianteId: String? = null,
    val error: String? = null,
    /** Se llena al crear; la pantalla navega y luego lo consume. */
    val aplicacionCreadaId: String? = null,
)

/** Pantalla 06 · Nueva aplicación (RF-04, RF-05). */
class NuevaAplicacionViewModel(
    private val repo: RepositorioPsicologo,
    private val usuario: String,
    instrumentoInicial: String?,
) : ViewModel() {

    private val _ui: MutableStateFlow<NuevaAplicacionUiState>

    init {
        val disponibles = repo.instrumentos.value.filter { it.estado == EstadoInstrumento.DISPONIBLE }
        _ui = MutableStateFlow(
            NuevaAplicacionUiState(
                instrumentos = disponibles,
                estudiantes = repo.estudiantes.value,
                instrumentoId = instrumentoInicial?.takeIf { id -> disponibles.any { it.id == id } },
            ),
        )
    }

    val ui: StateFlow<NuevaAplicacionUiState> = _ui.asStateFlow()

    fun elegirInstrumento(id: String) = _ui.update { it.copy(instrumentoId = id, error = null) }

    fun elegirEstudiante(id: String) = _ui.update { it.copy(estudianteId = id, error = null) }

    fun crear() {
        val estado = _ui.value
        val instrumentoId = estado.instrumentoId
        val estudianteId = estado.estudianteId
        if (instrumentoId == null || estudianteId == null) {
            _ui.update { it.copy(error = "Elige un instrumento y un estudiante.") }
            return
        }
        val aplicacion = repo.crearAplicacion(usuario, instrumentoId, estudianteId)
        if (aplicacion == null) {
            _ui.update { it.copy(error = "No se pudo crear la aplicación. Revisa que el instrumento esté disponible.") }
        } else {
            _ui.update { it.copy(aplicacionCreadaId = aplicacion.id) }
        }
    }

    /** Evita que al volver a esta pantalla se navegue de nuevo al código. */
    fun consumirAplicacionCreada() = _ui.update { it.copy(aplicacionCreadaId = null) }

    companion object {
        fun factory(repo: RepositorioPsicologo, usuario: String, instrumentoInicial: String?): ViewModelProvider.Factory =
            viewModelFactory { initializer { NuevaAplicacionViewModel(repo, usuario, instrumentoInicial) } }
    }
}
