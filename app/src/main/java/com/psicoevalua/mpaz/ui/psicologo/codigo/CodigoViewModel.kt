package com.psicoevalua.mpaz.ui.psicologo.codigo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.psicoevalua.mpaz.data.RepositorioPsicologo
import com.psicoevalua.mpaz.data.remote.ApiException
import com.psicoevalua.mpaz.domain.model.AplicacionVista
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CodigoUiState(
    val vista: AplicacionVista? = null,
    val generando: Boolean = false,
    val error: String? = null
)

class CodigoViewModel(
    private val repositorio: RepositorioPsicologo,
    private val aplicacionId: Int
) : ViewModel() {

    private val _estado = MutableStateFlow(CodigoUiState(vista = repositorio.aplicacion(aplicacionId)))
    val estado: StateFlow<CodigoUiState> = _estado.asStateFlow()

    init {
        // La lista observable trae el código recién creado o renovado.
        viewModelScope.launch {
            repositorio.aplicaciones.collect { lista ->
                _estado.update { it.copy(vista = lista.firstOrNull { v -> v.aplicacion.id == aplicacionId }) }
            }
        }
    }

    fun renovar() {
        if (_estado.value.generando) return
        viewModelScope.launch {
            _estado.update { it.copy(generando = true, error = null) }
            try {
                repositorio.renovarCodigo(aplicacionId)
            } catch (e: ApiException) {
                _estado.update { it.copy(error = e.message) }
            } finally {
                _estado.update { it.copy(generando = false) }
            }
        }
    }
}
