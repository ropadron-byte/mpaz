package com.psicoevalua.mpaz.domain.model

enum class EstadoInstrumento { DISPONIBLE, NO_DISPONIBLE, PENDIENTE_AUTORIZACION }

data class Pregunta(val id: Int, val texto: String, val opciones: List<String>)

/** Puntos que suma cada opción, según su posición (ej. [1, 2, 3, 4]). */
data class ReglaPuntaje(val descripcion: String, val puntosPorOpcion: List<Int>)

data class Instrumento(
    val id: Int,
    val nombre: String,
    val tipo: String,
    val nivelEdad: String,
    val minutos: Int,
    val escalaTexto: String,
    val estado: EstadoInstrumento,
    val instrucciones: String,
    val preguntas: List<Pregunta>,
    val regla: ReglaPuntaje?,
    val permitePuntaje: Boolean,
    /** El backend entrega el conteo aunque el listado no incluya las preguntas. */
    val totalPreguntas: Int = preguntas.size
)
