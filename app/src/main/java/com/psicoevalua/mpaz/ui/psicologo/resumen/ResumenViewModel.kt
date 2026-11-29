package com.psicoevalua.mpaz.ui.psicologo.resumen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.psicoevalua.mpaz.data.memory.RepositorioPsicologo
import com.psicoevalua.mpaz.domain.PuntajeCalculator
import com.psicoevalua.mpaz.domain.model.EstadoAplicacion
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class ResumenInstrumento(
    val nombre: String,
    val finalizadas: Int,
    val revisadas: Int,
    val promedio: Double?,   // null si el instrumento no permite puntaje
    val maximo: Int?,
    val minimoObtenido: Int?,
    val maximoObtenido: Int?
)

/** Resume, por instrumento, las aplicaciones que ya terminaron el estudiante (finalizadas o revisadas). */
class ResumenViewModel(repositorio: RepositorioPsicologo) : ViewModel() {

    private val calculadora = PuntajeCalculator()

    val resumen: StateFlow<List<ResumenInstrumento>> = repositorio.aplicaciones()
        .map { lista ->
            lista
                .filter {
                    it.aplicacion.estado == EstadoAplicacion.FINALIZADA ||
                            it.aplicacion.estado == EstadoAplicacion.REVISADA
                }
                .groupBy { it.instrumento.id }
                .map { (_, vistas) ->
                    val instrumento = vistas.first().instrumento
                    val puntajes = vistas.mapNotNull { calculadora.calcular(instrumento, it.aplicacion.respuestas) }
                    ResumenInstrumento(
                        nombre = instrumento.nombre,
                        finalizadas = vistas.size,
                        revisadas = vistas.count { it.aplicacion.estado == EstadoAplicacion.REVISADA },
                        promedio = if (puntajes.isEmpty()) null else puntajes.map { it.obtenido }.average(),
                        maximo = puntajes.firstOrNull()?.maximo,
                        minimoObtenido = puntajes.minOfOrNull { it.obtenido },
                        maximoObtenido = puntajes.maxOfOrNull { it.obtenido }
                    )
                }
                .sortedBy { it.nombre }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}

