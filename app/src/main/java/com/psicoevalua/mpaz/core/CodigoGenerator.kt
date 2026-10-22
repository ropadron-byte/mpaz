package com.psicoevalua.mpaz.core

import java.security.SecureRandom

/** Código temporal XXXX-XXXX con SecureRandom, sin caracteres ambiguos (0/O, 1/I). */
class CodigoGenerator {
    private val random = SecureRandom()

    fun generar(): String {
        fun bloque() = (1..4).map { ALFABETO[random.nextInt(ALFABETO.length)] }.joinToString("")
        return "${bloque()}-${bloque()}"
    }

    /** Mayúsculas y guion opcional: "k7m29qx4" y "K7M2-9QX4" dan el mismo resultado. */
    fun normalizar(input: String): String {
        val limpio = input.filter { it.isLetterOrDigit() }.uppercase()
        return if (limpio.length == 8) "${limpio.take(4)}-${limpio.drop(4)}" else limpio
    }

    private companion object {
        const val ALFABETO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    }
}
