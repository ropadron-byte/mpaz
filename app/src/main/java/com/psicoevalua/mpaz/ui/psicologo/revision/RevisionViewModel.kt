package com.psicoevalua.mpaz.ui.psicologo.revision

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.psicoevalua.mpaz.data.RepositorioPsicologo
import com.psicoevalua.mpaz.data.remote.ApiException
import com.psicoevalua.mpaz.domain.model.Revision
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RevisionUiState(
    val revision: Revision? = null,
    val cargando: Boolean = true,
    val marcando: Boolean = false,
    val error: String? = null
)

class RevisionViewModel(
    private val repositorio: RepositorioPsicologo,
    private val aplicacionId: Int
) : ViewModel() {

    private val _estado = MutableStateFlow(
        RevisionUiState(revision = repositorio.revisiones.value[aplicacionId])
    )
    val estado: StateFlow<RevisionUiState> = _estado.asStateFlow()

    init {
        // Mantiene la pantalla al día cuando se agrega una observación o se marca como revisada.
        viewModelScope.launch {
            repositorio.revisiones.collect { mapa ->
                _estado.update { it.copy(revision = mapa[aplicacionId]) }
            }
        }
        cargar()
    }

    private fun cargar() {
        viewModelScope.launch {
            try {
                repositorio.revision(aplicacionId)
                _estado.update { it.copy(cargando = false) }
            } catch (e: ApiException) {
                _estado.update { it.copy(cargando = false, error = e.message) }
            }
        }
    }

    fun marcarRevisada() {
        if (_estado.value.marcando) return
        viewModelScope.launch {
            _estado.update { it.copy(marcando = true, error = null) }
            try {
                repositorio.marcarRevisada(aplicacionId)
            } catch (e: ApiException) {
                _estado.update { it.copy(error = e.message) }
            } finally {
                _estado.update { it.copy(marcando = false) }
            }
        }
    }
}
