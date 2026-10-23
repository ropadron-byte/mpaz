package com.psicoevalua.mpaz.ui.comun

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.psicoevalua.mpaz.data.local.UsuarioDao
import com.psicoevalua.mpaz.data.memory.RepositorioPsicologo
import com.psicoevalua.mpaz.data.session.SessionManager
import com.psicoevalua.mpaz.domain.model.Rol
import com.psicoevalua.mpaz.domain.model.UsuarioActivo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

enum class DestinoInicial { INICIO, BIENVENIDA }

/**
 * Lee la sesión guardada en DataStore (RF-20). Si es válida (existe y no pasaron 8 h) y el usuario
 * sigue en Room, restaura la sesión en memoria y el destino es Inicio; si no, Bienvenida.
 */
class VerificacionSesionViewModel(
    private val sessionManager: SessionManager,
    private val usuarioDao: UsuarioDao,
    private val repositorio: RepositorioPsicologo
) : ViewModel() {

    private val _destino = MutableStateFlow<DestinoInicial?>(null)
    val destino: StateFlow<DestinoInicial?> = _destino.asStateFlow()

    init {
        viewModelScope.launch {
            val sesion = sessionManager.sesion().first()
            val usuario = if (sesion != null && sesion.rol == Rol.PSICOLOGO) {
                usuarioDao.buscarPorId(sesion.usuarioId)
            } else null

            if (usuario != null && usuario.rol == Rol.PSICOLOGO.name) {
                repositorio.restaurarSesion(UsuarioActivo(usuario.id, usuario.nombreUsuario, usuario.nombreVisible))
                _destino.value = DestinoInicial.INICIO
            } else {
                sessionManager.cerrarSesion() // limpia sesiones caducadas o inconsistentes
                _destino.value = DestinoInicial.BIENVENIDA
            }
        }
    }
}
