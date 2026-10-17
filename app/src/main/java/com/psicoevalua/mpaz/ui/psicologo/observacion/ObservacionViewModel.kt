package com.psicoevalua.mpaz.ui.psicologo.observacion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.psicoevalua.mpaz.data.memory.RepositorioPsicologo
import com.psicoevalua.mpaz.domain.model.Observacion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ObservacionUi(
    val estudianteId: String,
    val texto: String = "",
    val guardadas: List<Observacion> = emptyList(),
    val mensaje: String? = null,
    val mensajeEsError: Boolean = false,
)

/** Pantalla 10 · Observación (RF-09): guarda una observación ficticia con fecha, hora y usuario. */
class ObservacionViewModel(
    private val repo: RepositorioPsicologo,
    private val usuario: String,
    private val id: String,
) : ViewModel() {

    private val _ui = MutableStateFlow(
        ObservacionUi(
            estudianteId = repo.aplicacion(id)?.estudianteId.orEmpty(),
            guardadas = repo.aplicacion(id)?.observaciones.orEmpty(),
        ),
    )
    val ui: StateFlow<ObservacionUi> = _ui.asStateFlow()

    fun onTexto(valor: String) = _ui.update { it.copy(texto = valor.take(MAX_CARACTERES), mensaje = null) }

    fun guardar() {
        if (repo.guardarObservacion(usuario, id, _ui.value.texto)) {
            _ui.update {
                it.copy(
                    texto = "",
                    guardadas = repo.aplicacion(id)?.observaciones.orEmpty(),
                    mensaje = "Observación guardada.",
                    mensajeEsError = false,
                )
            }
        } else {
            _ui.update {
                it.copy(mensaje = "Escribe una observación antes de guardar.", mensajeEsError = true)
            }
        }
    }

    companion object {
        const val MAX_CARACTERES = 500

        fun factory(repo: RepositorioPsicologo, usuario: String, id: String): ViewModelProvider.Factory =
            viewModelFactory { initializer { ObservacionViewModel(repo, usuario, id) } }
    }
}
