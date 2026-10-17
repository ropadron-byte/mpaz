package com.psicoevalua.mpaz.ui.psicologo.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.psicoevalua.mpaz.di.AppContainer
import com.psicoevalua.mpaz.domain.model.UsuarioActual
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
    val contrasena: String = "",
    val mantenerSesion: Boolean = false,
    val cargando: Boolean = false,
    val error: String? = null,
    /** Mayor que 0 mientras dure el bloqueo temporal por intentos fallidos. */
    val segundosBloqueo: Int = 0,
    val exito: Boolean = false,
)

/**
 * Login del psicólogo (RF-01, RF-19, RF-20).
 * Valida contra Room + BCrypt; tras 3 intentos fallidos bloquea unos segundos.
 */
class LoginViewModel(private val container: AppContainer) : ViewModel() {

    private val limitador = container.limitadorLogin
    private val _ui = MutableStateFlow(LoginUiState(segundosBloqueo = limitador.segundosDeBloqueo()))
    val ui: StateFlow<LoginUiState> = _ui.asStateFlow()

    private var cuentaRegresiva: Job? = null

    init {
        if (_ui.value.segundosBloqueo > 0) iniciarCuentaRegresiva()
    }

    fun onUsuario(valor: String) = _ui.update { it.copy(usuario = valor, error = null) }

    fun onContrasena(valor: String) = _ui.update { it.copy(contrasena = valor, error = null) }

    fun onMantenerSesion(valor: Boolean) = _ui.update { it.copy(mantenerSesion = valor) }

    fun ingresar() {
        val estado = _ui.value
        if (estado.cargando || estado.exito) return

        val bloqueo = limitador.segundosDeBloqueo()
        if (bloqueo > 0) {
            _ui.update { it.copy(segundosBloqueo = bloqueo) }
            iniciarCuentaRegresiva()
            return
        }
        if (estado.usuario.isBlank() || estado.contrasena.isEmpty()) {
            _ui.update { it.copy(error = "Escribe tu usuario y tu contraseña.") }
            return
        }

        _ui.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            container.inicializacion.join()
            val usuario = container.usuarioDao.buscarPorNombre(estado.usuario.trim())
            val correcto = usuario != null && withContext(Dispatchers.Default) {
                container.passwordHasher.verify(estado.contrasena, usuario.hashContrasena)
            }

            if (correcto && usuario != null) {
                limitador.registrarExito()
                container.usuarioActual.value = UsuarioActual(
                    id = usuario.id,
                    nombreUsuario = usuario.nombreUsuario,
                    nombreVisible = usuario.nombreVisible,
                )
                if (estado.mantenerSesion) {
                    container.sessionManager.guardarSesion(usuario.id, usuario.rolEnum())
                }
                container.repoPsicologo.registrarAccion(usuario.nombreUsuario, "Inició sesión")
                _ui.update { it.copy(cargando = false, contrasena = "", exito = true) }
            } else {
                limitador.registrarFallo()
                val nuevoBloqueo = limitador.segundosDeBloqueo()
                if (nuevoBloqueo > 0) {
                    _ui.update {
                        it.copy(cargando = false, contrasena = "", error = null, segundosBloqueo = nuevoBloqueo)
                    }
                    iniciarCuentaRegresiva()
                } else {
                    val quedan = limitador.intentosRestantes()
                    _ui.update {
                        it.copy(
                            cargando = false,
                            contrasena = "",
                            error = "Usuario o contraseña incorrectos. " +
                                "Te quedan $quedan ${if (quedan == 1) "intento" else "intentos"}.",
                        )
                    }
                }
            }
        }
    }

    private fun iniciarCuentaRegresiva() {
        cuentaRegresiva?.cancel()
        cuentaRegresiva = viewModelScope.launch {
            while (true) {
                val segundos = limitador.segundosDeBloqueo()
                _ui.update { it.copy(segundosBloqueo = segundos) }
                if (segundos <= 0) break
                delay(1000)
            }
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer { LoginViewModel(container) }
        }
    }
}
