package com.psicoevalua.mpaz.data.memory

import com.psicoevalua.mpaz.domain.model.Pregunta

/** Resultado de validar el código que escribe el estudiante (RF-11, RF-14). */
sealed interface ResultadoCodigo {
    data class Ok(val aplicacionId: String) : ResultadoCodigo
    data object Invalido : ResultadoCodigo
    data object Vencido : ResultadoCodigo
    data object Usado : ResultadoCodigo
}

/**
 * Lo único que el estudiante puede ver de su aplicación: sin regla de puntaje ni resultados.
 *
 * @property respuestasPrevias pregunta → opción elegida, para retomar si ya respondió algo.
 */
data class InstrumentoAsignado(
    val aplicacionId: String,
    val nombre: String,
    val instrucciones: String,
    val minutos: Int,
    val escala: List<String>,
    val preguntas: List<Pregunta>,
    val respuestasPrevias: Map<Int, Int>,
)

/**
 * Interfaz MÍNIMA para el estudiante (confidencialidad).
 * No tiene funciones para leer respuestas, puntajes, observaciones ni auditoría.
 * Solo las pantallas de ui/estudiante reciben esta interfaz.
 */
interface RepositorioEstudiante {

    /** Valida el código escrito (se normaliza solo). No lo consume: eso ocurre al comenzar. */
    fun validarCodigo(codigo: String): ResultadoCodigo

    /** Instrumento de la aplicación, solo mientras esté pendiente o en desarrollo. */
    fun instrumentoAsignado(aplicacionId: String): InstrumentoAsignado?

    /** Consume el código y pasa la aplicación a EN_DESARROLLO. false si ya no es válido. */
    fun iniciarAplicacion(aplicacionId: String): Boolean

    /** Guarda (o reemplaza) la respuesta de una pregunta. */
    fun guardarRespuesta(aplicacionId: String, preguntaId: Int, opcionIndex: Int): Boolean

    /** Envía las respuestas. false si falta alguna. */
    fun finalizar(aplicacionId: String): Boolean
}
