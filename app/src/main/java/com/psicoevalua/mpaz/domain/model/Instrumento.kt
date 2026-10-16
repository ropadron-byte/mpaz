package com.psicoevalua.mpaz.domain.model

/*
 * Clases simples (SIN @Entity) del instrumento (RF-02, RF-03):
 * - data class Instrumento(id, nombre, tipo, nivelEdad, minutos, escalaTexto, estado, preguntas, regla de puntaje, permitePuntaje).
 * - data class Pregunta(id, texto, opciones: List<String>).
 * - enum class EstadoInstrumento { DISPONIBLE, NO_DISPONIBLE, PENDIENTE_AUTORIZACION }.
 * Solo instrumentos propios, públicos o simulados. Nada de pruebas protegidas.
 */
