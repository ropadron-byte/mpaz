package com.psicoevalua.mpaz.ui.psicologo.perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.psicoevalua.mpaz.data.memory.RepositorioPsicologo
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

/** Datos de la cuenta del psicólogo con sesión abierta y de su sesión (dura 8 horas). */
class PerfilViewModel(
    private val repositorio: RepositorioPsicologo,
    private val sessionManager: SessionManager
) : ViewModel() {

    val estado: StateFlow<PerfilUiState> =
        combine(repositorio.usuarioActivo, sessionManager.sesion()) { usuario, sesion ->
            PerfilUiState(
                nombreVisible = usuario?.nombreVisible ?: "",
                nombreUsuario = usuario?.nombreUsuario ?: "",
                inicioSesion = sesion?.inicio,
                venceSesion = sesion?.inicio?.plus(SessionManager.DURACION_MS)
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PerfilUiState())

    /** Igual que en el Inicio: borra la sesión guardada y deja el usuario sin sesión abierta. */
    fun cerrarSesion(onListo: () -> Unit) {
        viewModelScope.launch {
            sessionManager.cerrarSesion()
            repositorio.cerrarSesion()
            onListo()
        }
    }
}