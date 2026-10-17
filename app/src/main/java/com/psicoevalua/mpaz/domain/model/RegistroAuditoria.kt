package com.psicoevalua.mpaz.domain.model

/**
 * Una línea del registro de auditoría (RF-17): fecha y hora, usuario y acción.
 * La lista vive en memoria y se reinicia al cerrar la app.
 *
 * @property fechaHora milisegundos desde epoch.
 * @property usuario psicólogo (ej. "psic.demo") o identificador del estudiante (ej. "EST-001").
 */
data class RegistroAuditoria(
    val fechaHora: Long,
    val usuario: String,
    val accion: String,
)
