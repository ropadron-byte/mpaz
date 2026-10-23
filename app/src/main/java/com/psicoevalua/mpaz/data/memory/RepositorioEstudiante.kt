package com.psicoevalua.mpaz.data.memory

import com.psicoevalua.mpaz.domain.model.Instrumento

sealed interface ResultadoCodigo {
    /** Solo entrega el id de la aplicación: nunca puntajes ni resultados. */
    data class Valido(val aplicacionId: Int) : ResultadoCodigo
    object Invalido : ResultadoCodigo
    object Vencido : ResultadoCodigo
    object Usado : ResultadoCodigo
}

/**
 * Interfaz MÍNIMA para el estudiante (confidencialidad).
 * NO tiene funciones para leer respuestas, puntajes, observaciones ni auditoría.
 */
interface RepositorioEstudiante {
    fun validarCodigo(codigo: String): ResultadoCodigo
    fun instrumentoAsignado(aplicacionId: Int): Instrumento?

    /** La aplicación pasa a EN_DESARROLLO y el código queda usado. */
    fun comenzar(aplicacionId: Int)
    fun guardarRespuesta(aplicacionId: Int, preguntaId: Int, opcionIndex: Int)

    /** La aplicación pasa a FINALIZADA. */
    fun finalizar(aplicacionId: Int)
}
