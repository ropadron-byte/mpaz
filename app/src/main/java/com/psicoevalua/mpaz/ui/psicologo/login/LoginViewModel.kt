package com.psicoevalua.mpaz.ui.psicologo.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.psicoevalua.mpaz.core.PasswordHasher
import com.psicoevalua.mpaz.data.local.UsuarioDao
import com.psicoevalua.mpaz.data.memory.RepositorioPsicologo
import com.psicoevalua.mpaz.data.session.SessionManager
import com.psicoevalua.mpaz.domain.model.Rol
import com.psicoevalua.mpaz.domain.model.UsuarioActivo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class LoginUiState(
    val usuario: String = "",
    val clave: String = "",
    val mantener: Boolean = false,
    val cargando: Boolean = false,
    val error: String? = null,
    val segundosBloqueo: Int = 0
) {
    val bloqueado: Boolean get() = segundosBloqueo > 0
}

class LoginViewModel(
    private val usuarioDao: UsuarioDao,
    private val passwordHasher: PasswordHasher,
    private val sessionManager: SessionManager,
    private val repositorio: RepositorioPsicologo,
    private val asegurarSemilla: suspend () -> Unit
) : ViewModel() {

    private companion object {
        const val MAX_INTENTOS = 3
        const val BLOQUEO_MS = 30_000L

        // Fuera del ViewModel para que volver a abrir el login no reinicie el bloqueo
        var intentosFallidos = 0
        var bloqueadoHasta = 0L
    }

    private val _estado = MutableStateFlow(LoginUiState())
    val estado: StateFlow<LoginUiState> = _estado.asStateFlow()
    private var cuentaAtras: Job? = null

    init {
        val restante = bloqueadoHasta - System.currentTimeMillis()
        if (restante > 0) iniciarCuentaAtras(((restante + 999) / 1000).toInt())
    }

    fun onUsuario(v: String) = _estado.update { it.copy(usuario = v, error = null) }
    fun onClave(v: String) = _estado.update { it.copy(clave = v, error = null) }
    fun onMantener(v: Boolean) = _estado.update { it.copy(mantener = v) }

    fun ingresar(onExito: () -> Unit) {
        val e = _estado.value
        if (e.cargando || e.bloqueado) return
        if (e.usuario.isBlank() || e.clave.isBlank()) {
            _estado.update { it.copy(error = "Escribe tu usuario y tu contraseña.") }
            return
        }

        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, error = null) }
            asegurarSemilla()

            val ahora = System.currentTimeMillis()
            if (ahora < bloqueadoHasta) {
                _estado.update { it.copy(cargando = false) }
                iniciarCuentaAtras(((bloqueadoHasta - ahora + 999) / 1000).toInt())
                return@launch
            }

            val usuario = usuarioDao.buscarPorNombre(e.usuario.trim())
            val correcto = usuario != null && usuario.rol == Rol.PSICOLOGO.name &&
                withContext(Dispatchers.Default) { passwordHasher.verify(e.clave, usuario.hashContrasena) }

            if (usuario == null || !correcto) {
                intentosFallidos++
                if (intentosFallidos >= MAX_INTENTOS) {
                    intentosFallidos = 0
                    bloqueadoHasta = System.currentTimeMillis() + BLOQUEO_MS
                    _estado.update { it.copy(cargando = false) }
                    iniciarCuentaAtras((BLOQUEO_MS / 1000).toInt())
                } else {
                    _estado.update {
                        it.copy(
                            cargando = false,
                            error = "Usuario o contraseña incorrectos. Intentos restantes: ${MAX_INTENTOS - intentosFallidos}."
                        )
                    }
                }
                return@launch
            }

            intentosFallidos = 0
            repositorio.iniciarSesion(UsuarioActivo(usuario.id, usuario.nombreUsuario, usuario.nombreVisible))
            if (e.mantener) sessionManager.guardarSesion(usuario.id, Rol.PSICOLOGO) else sessionManager.cerrarSesion()
            _estado.update { it.copy(cargando = false, clave = "") }
            onExito()
        }
    }

    private fun iniciarCuentaAtras(segundos: Int) {
        cuentaAtras?.cancel()
        cuentaAtras = viewModelScope.launch {
            for (s in segundos downTo 1) {
                _estado.update { it.copy(segundosBloqueo = s) }
                delay(1_000)
            }
            _estado.update { it.copy(segundosBloqueo = 0) }
        }
    }
}
