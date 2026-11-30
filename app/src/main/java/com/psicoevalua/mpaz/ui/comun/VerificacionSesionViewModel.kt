package com.psicoevalua.mpaz.ui.comun

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.psicoevalua.mpaz.data.RepositorioPsicologo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class DestinoInicial { INICIO, BIENVENIDA }

/**
 * Revisa si hay una sesión de psicólogo guardada en DataStore (RF-20). Si el token sigue siendo
 * válido para el backend, restaura el usuario y lleva a Inicio; si no, limpia y lleva a Bienvenida.
 */
class VerificacionSesionViewModel(
    private val repositorio: RepositorioPsicologo
) : ViewModel() {

    private val _destino = MutableStateFlow<DestinoInicial?>(null)
    val destino: StateFlow<DestinoInicial?> = _destino.asStateFlow()

    init {
        viewModelScope.launch {
            val activo = repositorio.restaurarSesion()
            _destino.value = if (activo != null) DestinoInicial.INICIO else DestinoInicial.BIENVENIDA
        }
    }
}
