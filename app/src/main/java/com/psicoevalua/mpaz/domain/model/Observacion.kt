package com.psicoevalua.mpaz.domain.model

/**
 * Observación profesional ficticia (RF-09). Se guarda con fecha, hora y usuario.
 * No contiene diagnósticos ni recomendaciones clínicas automáticas.
 *
 * @property fechaHora milisegundos desde epoch.
 */
data class Observacion(
    val texto: String,
    val fechaHora: Long,
    val usuario: String,
)
