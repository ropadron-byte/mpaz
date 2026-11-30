package com.psicoevalua.mpaz.domain.model

enum class EstadoAplicacion { PENDIENTE, EN_DESARROLLO, FINALIZADA, REVISADA }

data class Respuesta(val preguntaId: Int, val opcionIndex: Int)

data class Aplicacion(
    val id: Int,
    val instrumentoId: Int,
    val estudianteId: String,
    val codigo: String,
    val creadaEn: Long,
    val venceEn: Long,
    val usado: Boolean = false,
    val estado: EstadoAplicacion = EstadoAplicacion.PENDIENTE,
    val inicio: Long? = null,
    val fin: Long? = null,
    val respuestas: List<Respuesta> = emptyList(),
    val observaciones: List<Observacion> = emptyList(),
    /** Conteo que entrega el listado del backend (no incluye las respuestas). */
    val respondidas: Int = respuestas.size,
    val totalPreguntas: Int = 0
)
