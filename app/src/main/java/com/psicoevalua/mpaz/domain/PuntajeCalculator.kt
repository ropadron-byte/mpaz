package com.psicoevalua.mpaz.domain

import com.psicoevalua.mpaz.domain.model.Instrumento
import com.psicoevalua.mpaz.domain.model.Respuesta

/** Puntaje de prueba. Siempre debe mostrarse con el aviso de que no es interpretación profesional. */
data class Puntaje(
    val obtenido: Int,
    val maximo: Int,
)

/**
 * Calcula el puntaje de prueba con la regla propia del instrumento simulado (RF-15).
 *
 * Regla: cada opción vale su posición + 1 (la primera vale 1). Las preguntas marcadas como
 * invertidas en el instrumento se puntúan al revés. El máximo es (n.º de preguntas × n.º de niveles).
 * Lógica pura, sin dependencias de Android.
 */
class PuntajeCalculator {

    /** Devuelve null cuando el instrumento no permite puntaje (RF-08). */
    fun calcular(instrumento: Instrumento, respuestas: List<Respuesta>): Puntaje? {
        if (!instrumento.permitePuntaje) return null
        val niveles = instrumento.escala.size
        if (niveles == 0) return null

        val idsValidos = instrumento.preguntas.map { it.id }.toSet()
        val obtenido = respuestas
            .filter { it.preguntaId in idsValidos }
            .sumOf { r ->
                val indice = r.opcionIndex.coerceIn(0, niveles - 1)
                if (r.preguntaId in instrumento.preguntasInvertidas) niveles - indice else indice + 1
            }
        return Puntaje(obtenido = obtenido, maximo = instrumento.preguntas.size * niveles)
    }
}
