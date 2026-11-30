package com.psicoevalua.mpaz.ui.estudiante.instrucciones

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.psicoevalua.mpaz.data.RepositorioEstudiante
import com.psicoevalua.mpaz.data.remote.ApiException
import com.psicoevalua.mpaz.domain.model.Instrumento
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class InstruccionesUiState(
    val instrumento: Instrumento? = null,
    val cargando: Boolean = true,
    val comenzando: Boolean = false,
    val error: String? = null
)

/** Carga solo el instrumento asignado a la aplicación; «Comenzar» pone la aplicación en desarrollo. */
class InstruccionesViewModel(
    private val repositorio: RepositorioEstudiante
) : ViewModel() {

    private val _estado = MutableStateFlow(InstruccionesUiState())
    val estado: StateFlow<InstruccionesUiState> = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                _estado.update {
                    it.copy(instrumento = repositorio.instrumentoAsignado(), cargando = false)
                }
            } catch (e: ApiException) {
                _estado.update { it.copy(cargando = false, error = e.message) }
            }
        }
    }

    fun comenzar(onListo: () -> Unit) {
        if (_estado.value.comenzando || _estado.value.cargando) return
        viewModelScope.launch {
            _estado.update { it.copy(comenzando = true, error = null) }
            try {
                repositorio.comenzar()
                _estado.update { it.copy(comenzando = false) }
                onListo()
            } catch (e: ApiException) {
                _estado.update { it.copy(comenzando = false, error = e.message) }
            }
        }
    }
}
