package com.psicoevalua.mpaz.domain

import com.psicoevalua.mpaz.domain.model.Instrumento
import com.psicoevalua.mpaz.domain.model.Puntaje
import com.psicoevalua.mpaz.domain.model.Respuesta

/** Lógica pura (sin Android). Devuelve null si el instrumento no permite puntaje (RF-08). */
class PuntajeCalculator {
    fun calcular(instrumento: Instrumento, respuestas: List<Respuesta>): Puntaje? {
        val regla = instrumento.regla
        if (!instrumento.permitePuntaje || regla == null) return null

        val porPregunta = respuestas.associateBy { it.preguntaId }
        val obtenido = instrumento.preguntas.sumOf { p ->
            val r = porPregunta[p.id]
            if (r == null) 0 else regla.puntosPorOpcion.getOrElse(r.opcionIndex) { 0 }
        }
        val maximoPorItem = regla.puntosPorOpcion.maxOrNull() ?: 0
        return Puntaje(obtenido, maximoPorItem * instrumento.preguntas.size)
    }
}
