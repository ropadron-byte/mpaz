package com.psicoevalua.mpaz.ui.psicologo.observacion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.psicoevalua.mpaz.data.memory.RepositorioPsicologo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ObservacionUiState(
    val estudiante: String = "",
    val texto: String = ""
) {
    val puedeGuardar: Boolean get() = texto.isNotBlank()
}

class ObservacionViewModel(
    private val repositorio: RepositorioPsicologo,
    private val aplicacionId: Int
) : ViewModel() {

    companion object { const val MAX = 500 }

    private val _estado = MutableStateFlow(ObservacionUiState())
    val estado: StateFlow<ObservacionUiState> = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            val vista = repositorio.aplicacion(aplicacionId).first()
            _estado.update { it.copy(estudiante = vista?.estudiante?.id ?: "") }
        }
    }

    fun onTexto(t: String) = _estado.update { it.copy(texto = t.take(MAX)) }

    fun guardar(onListo: () -> Unit) {
        val e = _estado.value
        if (!e.puedeGuardar) return
        repositorio.guardarObservacion(aplicacionId, e.texto.trim())
        onListo()
    }
}
