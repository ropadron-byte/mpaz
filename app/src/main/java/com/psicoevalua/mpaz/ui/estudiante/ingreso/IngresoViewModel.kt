package com.psicoevalua.mpaz.ui.estudiante.ingreso

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.psicoevalua.mpaz.data.memory.RepositorioEstudiante
import com.psicoevalua.mpaz.data.memory.ResultadoCodigo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class IngresoUi(
    val codigo: String = "",
    /** Mensaje claro cuando el código es inválido, venció o ya se usó (RF-14). */
    val error: String? = null,
    /** Se llena cuando el código es válido; la pantalla navega y luego lo consume. */
    val aplicacionId: String? = null,
)

/** Pantallas 13 y 14 · Ingreso con código (RF-11, RF-14). Solo usa la vista del estudiante del repositorio. */
class IngresoViewModel(private val repo: RepositorioEstudiante) : ViewModel() {

    private val _ui = MutableStateFlow(IngresoUi())
    val ui: StateFlow<IngresoUi> = _ui.asStateFlow()

    fun onCodigo(valor: String) = _ui.update {
        it.copy(
            codigo = valor.uppercase().filter { c -> c.isLetterOrDigit() || c == '-' }.take(9),
            error = null,
        )
    }

    fun entrar() {
        val codigo = _ui.value.codigo
        if (codigo.isBlank()) {
            _ui.update { it.copy(error = "Escribe el código que te dio tu psicólogo.") }
            return
        }
        when (val resultado = repo.validarCodigo(codigo)) {
            is ResultadoCodigo.Ok -> _ui.update { it.copy(aplicacionId = resultado.aplicacionId, codigo = "") }
            ResultadoCodigo.Invalido -> _ui.update {
                it.copy(error = "Este código no es válido. Pide uno nuevo a tu psicólogo.")
            }
            ResultadoCodigo.Vencido -> _ui.update {
                it.copy(error = "Este código ya venció. Pide uno nuevo a tu psicólogo.")
            }
            ResultadoCodigo.Usado -> _ui.update {
                it.copy(error = "Este código ya se usó. Pide uno nuevo a tu psicólogo.")
            }
        }
    }

    fun reintentar() = _ui.update { IngresoUi() }

    /** Evita volver a navegar a las instrucciones al regresar a esta pantalla. */
    fun consumirIngreso() = _ui.update { it.copy(aplicacionId = null) }

    companion object {
        fun factory(repo: RepositorioEstudiante): ViewModelProvider.Factory = viewModelFactory {
            initializer { IngresoViewModel(repo) }
        }
    }
}
