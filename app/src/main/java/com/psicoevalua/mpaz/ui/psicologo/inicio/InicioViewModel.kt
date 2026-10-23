package com.psicoevalua.mpaz.ui.psicologo.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.psicoevalua.mpaz.data.memory.RepositorioPsicologo
import com.psicoevalua.mpaz.data.session.SessionManager
import com.psicoevalua.mpaz.domain.model.EstadoAplicacion
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class InicioUiState(
    val nombre: String = "",
    val pendientes: Int = 0,
    val enDesarrollo: Int = 0,
    val finalizadas: Int = 0
)

class InicioViewModel(
    private val repositorio: RepositorioPsicologo,
    private val sessionManager: SessionManager
) : ViewModel() {

    val estado: StateFlow<InicioUiState> =
        combine(repositorio.usuarioActivo, repositorio.aplicaciones()) { usuario, lista ->
            fun cuenta(e: EstadoAplicacion) = lista.count { it.aplicacion.estado == e }
            InicioUiState(
                nombre = usuario?.nombreVisible ?: "",
                pendientes = cuenta(EstadoAplicacion.PENDIENTE),
                enDesarrollo = cuenta(EstadoAplicacion.EN_DESARROLLO),
                finalizadas = cuenta(EstadoAplicacion.FINALIZADA)
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), InicioUiState())

    /** Borra solo la sesión de DataStore; los datos en memoria se conservan (RF-21). */
    fun cerrarSesion(onListo: () -> Unit) {
        viewModelScope.launch {
            sessionManager.cerrarSesion()
            repositorio.cerrarSesion()
            onListo()
        }
    }
}
