package com.psicoevalua.mpaz.core

import java.security.SecureRandom

/**
 * Genera el código temporal de acceso (RF-05) con [SecureRandom].
 * Formato XXXX-XXXX (ej. K7M2-9QX4), sin caracteres ambiguos (0/O, 1/I).
 * La expiración y el uso único los controla el repositorio.
 */
class CodigoGenerator(private val random: SecureRandom = SecureRandom()) {

    fun generar(): String {
        val sb = StringBuilder()
        repeat(LARGO) { sb.append(ALFABETO[random.nextInt(ALFABETO.length)]) }
        return sb.substring(0, 4) + "-" + sb.substring(4)
    }

    /** Pasa lo que escribió el estudiante a mayúsculas y le agrega el guion si corresponde. */
    fun normalizar(input: String): String {
        val limpio = input.uppercase().filter { it.isLetterOrDigit() }
        return if (limpio.length == LARGO) limpio.take(4) + "-" + limpio.drop(4) else limpio
    }

    private companion object {
        const val LARGO = 8
        const val ALFABETO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    }
}
