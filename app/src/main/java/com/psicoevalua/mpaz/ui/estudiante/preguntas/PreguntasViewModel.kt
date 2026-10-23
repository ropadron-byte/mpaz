package com.psicoevalua.mpaz.ui.estudiante.preguntas

import androidx.lifecycle.ViewModel
import com.psicoevalua.mpaz.data.memory.RepositorioEstudiante
import com.psicoevalua.mpaz.domain.model.Instrumento
import com.psicoevalua.mpaz.domain.model.Pregunta
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class PreguntasUiState(
    val instrumento: Instrumento? = null,
    val indice: Int = 0,
    /** preguntaId → opción elegida. Vive solo aquí: el estudiante no puede leer respuestas del repositorio. */
    val respuestas: Map<Int, Int> = emptyMap()
) {
    val total: Int get() = instrumento?.preguntas?.size ?: 0
    val actual: Pregunta? get() = instrumento?.preguntas?.getOrNull(indice)
    val opcionActual: Int? get() = actual?.let { respuestas[it.id] }
    val esUltima: Boolean get() = indice >= total - 1
    val todasRespondidas: Boolean get() = instrumento?.preguntas?.all { it.id in respuestas } == true
}

/** Mantiene la pregunta actual y las respuestas elegidas, las guarda en el repositorio y finaliza la aplicación. */
class PreguntasViewModel(
    private val repositorio: RepositorioEstudiante,
    private val aplicacionId: Int
) : ViewModel() {

    private val _estado = MutableStateFlow(PreguntasUiState(instrumento = repositorio.instrumentoAsignado(aplicacionId)))
    val estado: StateFlow<PreguntasUiState> = _estado.asStateFlow()

    fun elegir(opcionIndex: Int) {
        val pregunta = _estado.value.actual ?: return
        repositorio.guardarRespuesta(aplicacionId, pregunta.id, opcionIndex)
        _estado.update { it.copy(respuestas = it.respuestas + (pregunta.id to opcionIndex)) }
    }

    fun anterior() {
        _estado.update { if (it.indice > 0) it.copy(indice = it.indice - 1) else it }
    }

    /** Solo avanza si la pregunta actual ya tiene respuesta. */
    fun siguiente() {
        _estado.update { if (it.opcionActual != null && !it.esUltima) it.copy(indice = it.indice + 1) else it }
    }

    fun finalizar(onListo: () -> Unit) {
        if (!_estado.value.todasRespondidas) return
        repositorio.finalizar(aplicacionId)
        onListo()
    }
}
