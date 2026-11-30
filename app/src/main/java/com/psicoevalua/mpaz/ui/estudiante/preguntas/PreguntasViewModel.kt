package com.psicoevalua.mpaz.ui.estudiante.preguntas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.psicoevalua.mpaz.data.RepositorioEstudiante
import com.psicoevalua.mpaz.data.remote.ApiException
import com.psicoevalua.mpaz.domain.model.Instrumento
import com.psicoevalua.mpaz.domain.model.Pregunta
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PreguntasUiState(
    val instrumento: Instrumento? = null,
    val indice: Int = 0,
    /** preguntaId → opción elegida. Vive solo aquí: el estudiante no recibe puntajes ni resultados. */
    val respuestas: Map<Int, Int> = emptyMap(),
    val cargando: Boolean = true,
    val finalizando: Boolean = false,
    val error: String? = null
) {
    val total: Int get() = instrumento?.preguntas?.size ?: 0
    val actual: Pregunta? get() = instrumento?.preguntas?.getOrNull(indice)
    val opcionActual: Int? get() = actual?.let { respuestas[it.id] }
    val esUltima: Boolean get() = indice >= total - 1
    val todasRespondidas: Boolean get() = instrumento?.preguntas?.all { it.id in respuestas } == true
}

/**
 * Mantiene la pregunta actual y las respuestas elegidas, las guarda en el backend y finaliza.
 * Al entrar reutiliza las respuestas ya guardadas para poder retomar una actividad en curso.
 */
class PreguntasViewModel(
    private val repositorio: RepositorioEstudiante
) : ViewModel() {

    private val _estado = MutableStateFlow(PreguntasUiState())
    val estado: StateFlow<PreguntasUiState> = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                val instrumento = repositorio.instrumentoAsignado()
                val guardadas = repositorio.respuestasGuardadas()
                val primeraSinResponder = instrumento
                    ?.preguntas
                    ?.indexOfFirst { it.id !in guardadas }
                    ?.takeIf { it >= 0 }
                    ?: 0
                _estado.value = PreguntasUiState(
                    instrumento = instrumento,
                    indice = primeraSinResponder,
                    respuestas = guardadas,
                    cargando = false
                )
            } catch (e: ApiException) {
                _estado.update { it.copy(cargando = false, error = e.message) }
            }
        }
    }

    fun elegir(opcionIndex: Int) {
        val s = _estado.value
        val pregunta = s.actual ?: return
        val anterior = s.respuestas[pregunta.id]

        // Se pinta de inmediato y se guarda en segundo plano para no frenar al estudiante.
        _estado.update {
            it.copy(respuestas = it.respuestas + (pregunta.id to opcionIndex), error = null)
        }
        viewModelScope.launch {
            try {
                repositorio.guardarRespuesta(pregunta.id, opcionIndex)
            } catch (e: ApiException) {
                _estado.update { actual ->
                    val respuestas = if (anterior == null) {
                        actual.respuestas - pregunta.id
                    } else {
                        actual.respuestas + (pregunta.id to anterior)
                    }
                    actual.copy(respuestas = respuestas, error = e.message)
                }
            }
        }
    }

    fun anterior() {
        _estado.update { if (it.indice > 0) it.copy(indice = it.indice - 1) else it }
    }

    /** Solo avanza si la pregunta actual ya tiene respuesta. */
    fun siguiente() {
        _estado.update {
            if (it.opcionActual != null && !it.esUltima) it.copy(indice = it.indice + 1) else it
        }
    }

    fun finalizar(onListo: () -> Unit) {
        val s = _estado.value
        if (!s.todasRespondidas || s.finalizando) return
        viewModelScope.launch {
            _estado.update { it.copy(finalizando = true, error = null) }
            try {
                repositorio.finalizar()
                _estado.update { it.copy(finalizando = false) }
                onListo()
            } catch (e: ApiException) {
                _estado.update { it.copy(finalizando = false, error = e.message) }
            }
        }
    }
}
