package com.psicoevalua.mpaz.ui.psicologo.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.psicoevalua.mpaz.data.RepositorioPsicologo
import com.psicoevalua.mpaz.data.remote.ApiException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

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

/**
 * Autentica contra el backend. El bloqueo de 30 s tras 3 intentos fallidos es local (solo interfaz):
 * evita reintentos rápidos y se reinicia al reabrir la app.
 */
class LoginViewModel(
    private val repositorio: RepositorioPsicologo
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

            val ahora = System.currentTimeMillis()
            if (ahora < bloqueadoHasta) {
                _estado.update { it.copy(cargando = false) }
                iniciarCuentaAtras(((bloqueadoHasta - ahora + 999) / 1000).toInt())
                return@launch
            }

            try {
                repositorio.iniciarSesion(e.usuario.trim(), e.clave, e.mantener)
                intentosFallidos = 0
                _estado.update { it.copy(cargando = false, clave = "") }
                onExito()
            } catch (ex: ApiException) {
                if (ex.http == 401) {
                    registrarFallo()
                } else {
                    _estado.update { it.copy(cargando = false, error = ex.message) }
                }
            } catch (ex: Exception) {
                _estado.update {
                    it.copy(cargando = false, error = ex.message ?: "No se pudo iniciar sesión.")
                }
            }
        }
    }

    private fun registrarFallo() {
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
