package com.psicoevalua.mpaz.data

import com.psicoevalua.mpaz.domain.model.Instrumento

sealed interface ResultadoCodigo {
    /** Solo entrega el id de la aplicación: nunca puntajes ni resultados. */
    data class Valido(val aplicacionId: Int) : ResultadoCodigo
    data object Invalido : ResultadoCodigo
    data object Vencido : ResultadoCodigo
    data object Usado : ResultadoCodigo
    data class Error(val mensaje: String) : ResultadoCodigo
}

/**
 * Interfaz MÍNIMA para el estudiante (confidencialidad).
 * NO tiene funciones para leer puntajes, observaciones ni auditoría.
 *
 * El servidor identifica la aplicación desde el token: no se envía `aplicacionId` en las rutas.
 */
interface RepositorioEstudiante {
    suspend fun validarCodigo(codigo: String): ResultadoCodigo

    /** Carga (o reutiliza) la actividad con instrucciones, preguntas y respuestas ya guardadas. */
    suspend fun instrumentoAsignado(): Instrumento?

    /** Respuestas ya guardadas en el servidor: preguntaId → opción. */
    fun respuestasGuardadas(): Map<Int, Int>

    /** La aplicación pasa a EN_DESARROLLO y el código queda usado. */
    suspend fun comenzar()
    suspend fun guardarRespuesta(preguntaId: Int, opcionIndex: Int)

    /** La aplicación pasa a FINALIZADA y el token del alumno se descarta. */
    suspend fun finalizar()

    fun limpiarSesion()
}
