package com.psicoevalua.mpaz.domain.model

/*
 * Modelo de una aplicación de instrumento a un estudiante (RF-04 a RF-07, RF-16):
 * - data class Aplicacion(id, instrumentoId, estudianteId, codigo, creadaEn, venceEn, usado, estado,
 *   inicio, fin, respuestas: List<Respuesta>, observaciones: List<Observacion>).
 * - enum class EstadoAplicacion { PENDIENTE, EN_DESARROLLO, FINALIZADA, REVISADA }.
 * - data class Respuesta(preguntaId, opcionIndex).
 * Los estados cambian automáticamente según el avance (RF-16).
 */
