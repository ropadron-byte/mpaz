package com.psicoevalua.mpaz.ui.psicologo.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.psicoevalua.mpaz.di.AppContainer
import com.psicoevalua.mpaz.domain.model.Aplicacion
import com.psicoevalua.mpaz.domain.model.EstadoAplicacion
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ResumenInicio(
    val pendientes: Int,
    val enDesarrollo: Int,
    val finalizadas: Int,
)

/** Pantalla 03 · Inicio: contadores por estado y cierre de sesión (RF-21). */
class InicioViewModel(private val container: AppContainer) : ViewModel() {

    val nombre: String = container.usuarioActual.value?.nombreVisible.orEmpty()

    private val repo = container.repoPsicologo

    val resumen: StateFlow<ResumenInicio> = repo.aplicaciones
        .map { calcular(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), calcular(repo.aplicaciones.value))

    /**
     * Borra la sesión guardada y el usuario en memoria. Los datos en memoria se conservan para que
     * el estudiante pueda ingresar después con su código. La navegación al login la hace el guardia
     * de rutas al ver que ya no hay usuario.
     */
    fun cerrarSesion() {
        viewModelScope.launch {
            container.usuarioActual.value?.let { repo.registrarAccion(it.nombreUsuario, "Cerró sesión") }
            container.sessionManager.cerrarSesion()
            container.usuarioActual.value = null
        }
    }

    private fun calcular(lista: List<Aplicacion>) = ResumenInicio(
        pendientes = lista.count { it.estado == EstadoAplicacion.PENDIENTE },
        enDesarrollo = lista.count { it.estado == EstadoAplicacion.EN_DESARROLLO },
        finalizadas = lista.count { it.finalizada },
    )

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer { InicioViewModel(container) }
        }
    }
}
