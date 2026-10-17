package com.psicoevalua.mpaz.ui.estudiante.instrucciones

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

data class InstruccionesUi(
    /** null si la aplicación no existe o ya no está disponible para el estudiante. */
    val instrumento: InstrumentoAsignado?,
    val error: String? = null,
    val iniciada: Boolean = false,
)

/** Pantalla 15 · Instrucciones (RF-12): al comenzar se consume el código y la aplicación pasa a EN_DESARROLLO. */
class InstruccionesViewModel(
    private val repo: RepositorioEstudiante,
    private val id: String,
) : ViewModel() {

    private val _ui = MutableStateFlow(InstruccionesUi(repo.instrumentoAsignado(id)))
    val ui: StateFlow<InstruccionesUi> = _ui.asStateFlow()

    fun comenzar() {
        if (repo.iniciarAplicacion(id)) {
            _ui.update { it.copy(iniciada = true, error = null) }
        } else {
            _ui.update { it.copy(error = "Este código ya no es válido. Pide uno nuevo a tu psicólogo.") }
        }
    }

    fun consumirInicio() = _ui.update { it.copy(iniciada = false) }

    companion object {
        fun factory(repo: RepositorioEstudiante, id: String): ViewModelProvider.Factory = viewModelFactory {
            initializer { InstruccionesViewModel(repo, id) }
        }
    }
}
