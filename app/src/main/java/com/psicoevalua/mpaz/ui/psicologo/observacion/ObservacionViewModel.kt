package com.psicoevalua.mpaz.ui.psicologo.observacion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.psicoevalua.mpaz.data.RepositorioPsicologo
import com.psicoevalua.mpaz.data.remote.ApiException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ObservacionUiState(
    val estudiante: String = "",
    val texto: String = "",
    val guardando: Boolean = false,
    val error: String? = null
) {
    val puedeGuardar: Boolean get() = texto.isNotBlank() && !guardando
}

class ObservacionViewModel(
    private val repositorio: RepositorioPsicologo,
    private val aplicacionId: Int
) : ViewModel() {

    companion object { const val MAX = 500 }

    private val _estado = MutableStateFlow(
        ObservacionUiState(
            estudiante = repositorio.aplicacion(aplicacionId)?.estudiante?.id.orEmpty()
        )
    )
    val estado: StateFlow<ObservacionUiState> = _estado.asStateFlow()

    fun onTexto(t: String) = _estado.update { it.copy(texto = t.take(MAX), error = null) }

    fun guardar(onListo: () -> Unit) {
        val e = _estado.value
        if (!e.puedeGuardar) return
        viewModelScope.launch {
            _estado.update { it.copy(guardando = true, error = null) }
            try {
                repositorio.guardarObservacion(aplicacionId, e.texto.trim())
                _estado.update { it.copy(guardando = false) }
                onListo()
            } catch (ex: ApiException) {
                _estado.update { it.copy(guardando = false, error = ex.message) }
            } catch (ex: Exception) {
                _estado.update {
                    it.copy(guardando = false, error = ex.message ?: "No se pudo guardar la observación.")
                }
            }
        }
    }
}
