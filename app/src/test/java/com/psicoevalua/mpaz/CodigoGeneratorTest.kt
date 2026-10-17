package com.psicoevalua.mpaz

import com.psicoevalua.mpaz.core.CodigoGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CodigoGeneratorTest {

    private val generador = CodigoGenerator()

    @Test
    fun el_codigo_tiene_formato_XXXX_XXXX_sin_caracteres_ambiguos() {
        repeat(200) {
            val codigo = generador.generar()
            assertTrue(codigo, Regex("[A-HJ-NP-Z2-9]{4}-[A-HJ-NP-Z2-9]{4}").matches(codigo))
        }
    }

    @Test
    fun normaliza_mayusculas_y_guion() {
        assertEquals("K7M2-9QX4", generador.normalizar("k7m29qx4"))
        assertEquals("K7M2-9QX4", generador.normalizar(" k7m2-9qx4 "))
    }

    @Test
    fun un_codigo_incompleto_no_se_completa() {
        assertEquals("K7M2", generador.normalizar("k7m2"))
    }
}
