package com.psicoevalua.mpaz.ui.comun

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.psicoevalua.mpaz.di.AppContainer
import com.psicoevalua.mpaz.domain.model.Rol
import com.psicoevalua.mpaz.domain.model.UsuarioActual
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface DestinoInicial {
    data object Cargando : DestinoInicial
    data object Inicio : DestinoInicial
    data object Bienvenida : DestinoInicial
}

/**
 * Pantalla de arranque (RF-20): lee la sesión guardada en DataStore.
 * Sesión válida → Inicio del psicólogo; sin sesión o caducada (8 h) → Bienvenida.
 */
class VerificacionSesionViewModel(private val container: AppContainer) : ViewModel() {

    private val _destino = MutableStateFlow<DestinoInicial>(DestinoInicial.Cargando)
    val destino: StateFlow<DestinoInicial> = _destino.asStateFlow()

    init {
        viewModelScope.launch {
            container.inicializacion.join()
            val sesion = container.sessionManager.sesionActual()
            val usuario = if (sesion != null && sesion.rol == Rol.PSICOLOGO) {
                container.usuarioDao.buscarPorId(sesion.usuarioId)
            } else {
                null
            }
            if (usuario != null) {
                container.usuarioActual.value = UsuarioActual(
                    id = usuario.id,
                    nombreUsuario = usuario.nombreUsuario,
                    nombreVisible = usuario.nombreVisible,
                )
                _destino.value = DestinoInicial.Inicio
            } else {
                // Sesión inexistente, caducada o de un usuario que ya no existe: se limpia.
                container.sessionManager.cerrarSesion()
                _destino.value = DestinoInicial.Bienvenida
            }
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer { VerificacionSesionViewModel(container) }
        }
    }
}
