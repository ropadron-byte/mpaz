package com.psicoevalua.mpaz.ui.estudiante.ingreso

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.psicoevalua.mpaz.core.CodigoGenerator
import com.psicoevalua.mpaz.data.RepositorioEstudiante
import com.psicoevalua.mpaz.data.ResultadoCodigo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class IngresoUiState(
    val codigo: String = "",
    val cargando: Boolean = false,
    val error: String? = null
) {
    val puedeEntrar: Boolean get() = codigo.length == 8 && !cargando
}

/** Normaliza el código con CodigoGenerator y lo valida contra la API (solo recibe el id de la aplicación). */
class IngresoViewModel(
    private val repositorio: RepositorioEstudiante,
    private val codigos: CodigoGenerator
) : ViewModel() {

    private val _estado = MutableStateFlow(IngresoUiState())
    val estado: StateFlow<IngresoUiState> = _estado.asStateFlow()

    /** Deja solo letras y números en mayúscula (máx. 8) y agrega el guion: XXXX-XXXX. */
    fun onCodigo(valor: String) {
        val limpio = valor.filter { it.isLetterOrDigit() }.uppercase().take(8)
        val formateado = if (limpio.length > 4) "${limpio.take(4)}-${limpio.drop(4)}" else limpio
        _estado.update { it.copy(codigo = formateado, error = null) }
    }

    fun entrar(onValido: (Int) -> Unit) {
        val texto = _estado.value.codigo
        if (_estado.value.cargando) return
        if (texto.isBlank()) {
            _estado.update { it.copy(error = "Escribe el código que te dio tu psicólogo.") }
            return
        }

        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, error = null) }
            when (val r = repositorio.validarCodigo(codigos.normalizar(texto))) {
                is ResultadoCodigo.Valido -> {
                    _estado.update { it.copy(cargando = false) }
                    onValido(r.aplicacionId)
                }
                ResultadoCodigo.Invalido -> _estado.update {
                    it.copy(cargando = false, error = "Este código no es válido. Pide uno nuevo a tu psicólogo.")
                }
                ResultadoCodigo.Vencido -> _estado.update {
                    it.copy(cargando = false, error = "Este código ya venció. Pide uno nuevo a tu psicólogo.")
                }
                ResultadoCodigo.Usado -> _estado.update {
                    it.copy(cargando = false, error = "Este código ya se usó. Pide uno nuevo a tu psicólogo.")
                }
                is ResultadoCodigo.Error -> _estado.update {
                    it.copy(cargando = false, error = r.mensaje)
                }
            }
        }
    }

    fun reintentar() {
        _estado.value = IngresoUiState()
    }
}
