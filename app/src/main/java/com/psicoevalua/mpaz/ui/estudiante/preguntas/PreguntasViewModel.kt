package com.psicoevalua.mpaz.ui.estudiante.preguntas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.psicoevalua.mpaz.data.memory.InstrumentoAsignado
import com.psicoevalua.mpaz.data.memory.RepositorioEstudiante
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class PreguntasUi(
    /** null si la aplicación no está disponible (por ejemplo, tras reiniciar la app). */
    val instrumento: InstrumentoAsignado?,
    val indice: Int = 0,
    /** pregunta → opción elegida. */
    val respuestas: Map<Int, Int> = emptyMap(),
    val finalizada: Boolean = false,
    val error: String? = null,
) {
    val total: Int get() = instrumento?.preguntas?.size ?: 0
    val faltantes: Int get() = total - (instrumento?.preguntas?.count { it.id in respuestas } ?: 0)
}

/** Pantalla 16 · Preguntas (RF-12): navega entre preguntas, guarda cada respuesta y finaliza. */
class PreguntasViewModel(
    private val repo: RepositorioEstudiante,
    private val id: String,
) : ViewModel() {

    private val _ui = MutableStateFlow(inicial())
    val ui: StateFlow<PreguntasUi> = _ui.asStateFlow()

    private fun inicial(): PreguntasUi {
        val instrumento = repo.instrumentoAsignado(id)
        return PreguntasUi(instrumento = instrumento, respuestas = instrumento?.respuestasPrevias.orEmpty())
    }

    fun seleccionar(opcion: Int) {
        val estado = _ui.value
        val pregunta = estado.instrumento?.preguntas?.getOrNull(estado.indice) ?: return
        if (repo.guardarRespuesta(id, pregunta.id, opcion)) {
            _ui.update { it.copy(respuestas = it.respuestas + (pregunta.id to opcion), error = null) }
        } else {
            _ui.update { it.copy(error = "No se pudo guardar tu respuesta. Avisa a tu psicólogo.") }
        }
    }

    fun siguiente() = _ui.update { it.copy(indice = (it.indice + 1).coerceAtMost((it.total - 1).coerceAtLeast(0))) }

    fun anterior() = _ui.update { it.copy(indice = (it.indice - 1).coerceAtLeast(0)) }

    fun finalizar() {
        if (_ui.value.faltantes > 0) return
        if (repo.finalizar(id)) {
            _ui.update { it.copy(finalizada = true, error = null) }
        } else {
            _ui.update { it.copy(error = "No se pudieron enviar tus respuestas. Avisa a tu psicólogo.") }
        }
    }

    companion object {
        fun factory(repo: RepositorioEstudiante, id: String): ViewModelProvider.Factory = viewModelFactory {
            initializer { PreguntasViewModel(repo, id) }
        }
    }
}
