package com.psicoevalua.mpaz.ui.psicologo.resumen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.psicoevalua.mpaz.data.RepositorioPsicologo
import com.psicoevalua.mpaz.data.remote.ApiException
import com.psicoevalua.mpaz.domain.model.ResumenInstrumento
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Resume, por instrumento, las aplicaciones que ya terminaron el estudiante.
 * Los puntajes solo existen en el detalle de cada aplicación, así que el repositorio los consulta.
 */
class ResumenViewModel(
    private val repositorio: RepositorioPsicologo
) : ViewModel() {

    private val _resumen = MutableStateFlow<List<ResumenInstrumento>>(emptyList())
    val resumen: StateFlow<List<ResumenInstrumento>> = _resumen.asStateFlow()

    private val _cargando = MutableStateFlow(true)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                _resumen.value = repositorio.resumenResultados()
            } catch (e: ApiException) {
                _error.value = e.message
            } finally {
                _cargando.value = false
            }
        }
    }
}
