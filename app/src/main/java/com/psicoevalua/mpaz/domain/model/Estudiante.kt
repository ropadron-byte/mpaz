package com.psicoevalua.mpaz.domain.model

/**
 * Estudiante ficticio (RF-04). Solo se usa un identificador (ej. "EST-001") y el curso;
 * nunca nombres reales.
 */
data class Estudiante(
    val id: String,
    val curso: String,
) {
    /** Texto para listas y selectores: "EST-001 · 5.º B". */
    val etiqueta: String get() = "$id · $curso"
}
