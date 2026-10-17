package com.psicoevalua.mpaz.ui.psicologo.codigo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.psicoevalua.mpaz.data.memory.RepositorioPsicologo
import com.psicoevalua.mpaz.domain.model.Aplicacion
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn

data class CodigoUi(
    /** null si la aplicación no existe (por ejemplo, tras reiniciar la app). */
    val aplicacion: Aplicacion?,
    val estudiante: String,
    val instrumento: String,
    /** Segundos que faltan para que venza el código; 0 si ya venció o ya se usó. */
    val segundosRestantes: Long,
)

/** Pantalla 07 · Código temporal (RF-05): muestra el código y cuánto falta para que venza. */
class CodigoViewModel(
    private val repo: RepositorioPsicologo,
    private val id: String,
) : ViewModel() {

    private val cadaSegundo = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(1000)
        }
    }

    val ui: StateFlow<CodigoUi> = combine(repo.aplicaciones, cadaSegundo) { _, ahora -> armar(ahora) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), armar(System.currentTimeMillis()))

    private fun armar(ahora: Long): CodigoUi {
        val app = repo.aplicacion(id)
        val restante = if (app != null && !app.usado) ((app.venceEn - ahora) / 1000).coerceAtLeast(0) else 0L
        return CodigoUi(
            aplicacion = app,
            estudiante = app?.let { repo.estudiante(it.estudianteId)?.etiqueta ?: it.estudianteId }.orEmpty(),
            instrumento = app?.let { repo.instrumento(it.instrumentoId)?.nombre }.orEmpty(),
            segundosRestantes = restante,
        )
    }

    companion object {
        fun factory(repo: RepositorioPsicologo, id: String): ViewModelProvider.Factory = viewModelFactory {
            initializer { CodigoViewModel(repo, id) }
        }
    }
}
