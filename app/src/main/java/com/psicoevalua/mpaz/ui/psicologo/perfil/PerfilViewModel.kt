package com.psicoevalua.mpaz.ui.psicologo.perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.psicoevalua.mpaz.data.RepositorioPsicologo
import com.psicoevalua.mpaz.data.session.SessionManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PerfilUiState(
    val nombreVisible: String = "",
    val nombreUsuario: String = "",
    val inicioSesion: Long? = null,
    val venceSesion: Long? = null
)

/** Datos de la cuenta del psicólogo con sesión abierta y el vencimiento del token. */
class PerfilViewModel(
    private val repositorio: RepositorioPsicologo,
    sessionManager: SessionManager
) : ViewModel() {

    val estado: StateFlow<PerfilUiState> =
        combine(repositorio.usuarioActivo, sessionManager.sesionActual) { usuario, sesion ->
            PerfilUiState(
                nombreVisible = usuario?.nombreVisible ?: "",
                nombreUsuario = usuario?.nombreUsuario ?: "",
                inicioSesion = sesion?.inicio,
                venceSesion = sesion?.expiraEn
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PerfilUiState())

    /** Borra el token guardado y la caché de la sesión. */
    fun cerrarSesion(onListo: () -> Unit) {
        viewModelScope.launch {
            repositorio.cerrarSesion()
            onListo()
        }
    }
}
