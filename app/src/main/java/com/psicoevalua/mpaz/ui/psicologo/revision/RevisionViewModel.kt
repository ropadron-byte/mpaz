package com.psicoevalua.mpaz.ui.psicologo.revision

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.psicoevalua.mpaz.data.memory.RepositorioPsicologo
import com.psicoevalua.mpaz.data.memory.Revision
import com.psicoevalua.mpaz.domain.model.EstadoAplicacion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class FilaRespuesta(
    val numero: Int,
    val pregunta: String,
    val respuesta: String,
)

data class RevisionUi(
    /** null si la aplicación no existe o todavía no finaliza. */
    val revision: Revision?,
    val filas: List<FilaRespuesta>,
    val estado: EstadoAplicacion?,
)

/**
 * Pantalla 09 · Respuestas y puntaje (RF-07, RF-08).
 * Al crearse registra la consulta en la auditoría; marcar como revisada cambia el estado (RF-16).
 */
class RevisionViewModel(
    private val repo: RepositorioPsicologo,
    private val usuario: String,
    private val id: String,
) : ViewModel() {

    private val _ui = MutableStateFlow(cargar())
    val ui: StateFlow<RevisionUi> = _ui.asStateFlow()

    fun marcarRevisada() {
        if (repo.marcarRevisada(usuario, id)) {
            _ui.update { it.copy(estado = repo.aplicacion(id)?.estado) }
        }
    }

    private fun cargar(): RevisionUi {
        val revision = repo.consultarRevision(usuario, id) ?: return RevisionUi(null, emptyList(), null)
        val instrumento = revision.instrumento
        val porPregunta = revision.aplicacion.respuestas.associate { it.preguntaId to it.opcionIndex }
        val filas = instrumento.preguntas.mapIndexed { indice, pregunta ->
            val opcion = porPregunta[pregunta.id]?.let { instrumento.escala.getOrNull(it) }
            FilaRespuesta(indice + 1, pregunta.texto, opcion ?: "Sin respuesta")
        }
        return RevisionUi(revision, filas, revision.aplicacion.estado)
    }

    companion object {
        fun factory(repo: RepositorioPsicologo, usuario: String, id: String): ViewModelProvider.Factory =
            viewModelFactory { initializer { RevisionViewModel(repo, usuario, id) } }
    }
}
