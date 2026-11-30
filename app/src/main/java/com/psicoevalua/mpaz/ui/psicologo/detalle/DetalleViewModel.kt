package com.psicoevalua.mpaz.ui.psicologo.detalle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.psicoevalua.mpaz.data.RepositorioPsicologo
import com.psicoevalua.mpaz.data.remote.ApiException
import com.psicoevalua.mpaz.domain.model.Instrumento
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Muestra el detalle completo del instrumento. El listado del catálogo no incluye las preguntas,
 * así que el detalle se pide aparte y se conserva mientras la pantalla esté abierta.
 */
class DetalleViewModel(
    private val repositorio: RepositorioPsicologo,
    private val instrumentoId: Int
) : ViewModel() {

    private val _instrumento = MutableStateFlow(repositorio.instrumentos().firstOrNull { it.id == instrumentoId })
    val instrumento: StateFlow<Instrumento?> = _instrumento.asStateFlow()

    private val _cargando = MutableStateFlow(true)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                repositorio.detalleInstrumento(instrumentoId)?.let { _instrumento.value = it }
            } catch (e: ApiException) {
                _error.value = e.message
            } finally {
                _cargando.value = false
            }
        }
    }
}
