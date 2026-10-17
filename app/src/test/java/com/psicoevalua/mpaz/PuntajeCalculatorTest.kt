package com.psicoevalua.mpaz

import com.psicoevalua.mpaz.domain.PuntajeCalculator
import com.psicoevalua.mpaz.domain.model.EstadoInstrumento
import com.psicoevalua.mpaz.domain.model.Instrumento
import com.psicoevalua.mpaz.domain.model.Pregunta
import com.psicoevalua.mpaz.domain.model.Respuesta
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PuntajeCalculatorTest {

    private fun instrumento(permitePuntaje: Boolean = true, invertidas: Set<Int> = emptySet()) = Instrumento(
        id = "t",
        nombre = "Test",
        tipo = "Test",
        nivel = "Test",
        minutos = 1,
        instrucciones = "",
        escala = listOf("a", "b", "c", "d"),
        preguntas = (1..3).map { Pregunta(it, "p$it") },
        estado = EstadoInstrumento.DISPONIBLE,
        permitePuntaje = permitePuntaje,
        reglaPuntaje = "",
        preguntasInvertidas = invertidas,
    )

    @Test
    fun suma_la_posicion_mas_uno() {
        val puntaje = PuntajeCalculator().calcular(
            instrumento(),
            listOf(Respuesta(1, 0), Respuesta(2, 1), Respuesta(3, 3)),
        )!!
        assertEquals(1 + 2 + 4, puntaje.obtenido)
        assertEquals(12, puntaje.maximo)
    }

    @Test
    fun las_preguntas_invertidas_se_puntuan_al_reves() {
        val puntaje = PuntajeCalculator().calcular(
            instrumento(invertidas = setOf(2)),
            listOf(Respuesta(1, 3), Respuesta(2, 3), Respuesta(3, 3)),
        )!!
        // 4 + (4 - 3 = 1) + 4
        assertEquals(9, puntaje.obtenido)
    }

    @Test
    fun sin_puntaje_si_el_instrumento_no_lo_permite() {
        assertNull(PuntajeCalculator().calcular(instrumento(permitePuntaje = false), listOf(Respuesta(1, 0))))
    }

    @Test
    fun ignora_respuestas_de_preguntas_que_no_existen() {
        val puntaje = PuntajeCalculator().calcular(instrumento(), listOf(Respuesta(1, 0), Respuesta(99, 3)))!!
        assertEquals(1, puntaje.obtenido)
    }
}
