package com.psicoevalua.mpaz.domain.model

/** Estado del instrumento dentro del catálogo (RF-02). */
enum class EstadoInstrumento(val etiqueta: String) {
    DISPONIBLE("Disponible"),
    NO_DISPONIBLE("No disponible"),
    PENDIENTE_AUTORIZACION("Pendiente de autorización"),
}

/** Una pregunta del instrumento. Las opciones salen de [Instrumento.escala]. */
data class Pregunta(
    val id: Int,
    val texto: String,
)

/**
 * Instrumento ficticio (propio, público o simulado). Nunca una prueba protegida.
 *
 * @property escala etiquetas de las opciones de respuesta, de menor a mayor.
 * @property permitePuntaje si es false, el puntaje no se calcula ni se muestra (RF-08).
 * @property preguntasInvertidas ids de preguntas que se puntúan al revés (regla propia, RF-15).
 */
data class Instrumento(
    val id: String,
    val nombre: String,
    val tipo: String,
    val nivel: String,
    val minutos: Int,
    val instrucciones: String,
    val escala: List<String>,
    val preguntas: List<Pregunta>,
    val estado: EstadoInstrumento,
    val permitePuntaje: Boolean,
    val reglaPuntaje: String,
    val preguntasInvertidas: Set<Int> = emptySet(),
)
