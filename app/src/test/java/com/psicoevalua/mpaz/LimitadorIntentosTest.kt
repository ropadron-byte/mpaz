package com.psicoevalua.mpaz

import com.psicoevalua.mpaz.core.LimitadorIntentos
import org.junit.Assert.assertEquals
import org.junit.Test

class LimitadorIntentosTest {

    @Test
    fun bloquea_tras_tres_fallos_y_se_libera_con_el_tiempo() {
        var ahora = 0L
        val limitador = LimitadorIntentos(maxIntentos = 3, bloqueoMs = 30_000, reloj = { ahora })

        limitador.registrarFallo()
        limitador.registrarFallo()
        assertEquals(0, limitador.segundosDeBloqueo())
        assertEquals(1, limitador.intentosRestantes())

        limitador.registrarFallo()
        assertEquals(30, limitador.segundosDeBloqueo())

        ahora += 31_000
        assertEquals(0, limitador.segundosDeBloqueo())
    }

    @Test
    fun un_ingreso_correcto_reinicia_el_contador() {
        val limitador = LimitadorIntentos(reloj = { 0L })
        limitador.registrarFallo()
        limitador.registrarFallo()
        limitador.registrarExito()
        assertEquals(3, limitador.intentosRestantes())
    }
}
