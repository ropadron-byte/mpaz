package com.psicoevalua.mpaz.domain.model

/** Estado de una aplicación; cambia automáticamente según el avance (RF-06, RF-16). */
enum class EstadoAplicacion(val etiqueta: String) {
    PENDIENTE("Pendiente"),
    EN_DESARROLLO("En desarrollo"),
    FINALIZADA("Finalizada"),
    REVISADA("Revisada"),
}

/** Respuesta a una pregunta: [opcionIndex] es la posición dentro de [Instrumento.escala]. */
data class Respuesta(
    val preguntaId: Int,
    val opcionIndex: Int,
)

/**
 * Aplicación de un instrumento a un estudiante (RF-04 a RF-07).
 * Todos los instantes son milisegundos desde epoch.
 *
 * @property codigo código temporal de acceso (RF-05).
 * @property usado true cuando el estudiante ya comenzó: el código sirve una sola vez.
 */
data class Aplicacion(
    val id: String,
    val instrumentoId: String,
    val estudianteId: String,
    val codigo: String,
    val creadaEn: Long,
    val venceEn: Long,
    val usado: Boolean,
    val estado: EstadoAplicacion,
    val inicio: Long? = null,
    val fin: Long? = null,
    val respuestas: List<Respuesta> = emptyList(),
    val observaciones: List<Observacion> = emptyList(),
) {
    /** El código sigue sin usarse pero ya pasó su hora de vencimiento. */
    fun codigoVencido(ahora: Long): Boolean = !usado && estado == EstadoAplicacion.PENDIENTE && ahora > venceEn

    /** Ya hay respuestas completas y el estudiante terminó. */
    val finalizada: Boolean
        get() = estado == EstadoAplicacion.FINALIZADA || estado == EstadoAplicacion.REVISADA
}
