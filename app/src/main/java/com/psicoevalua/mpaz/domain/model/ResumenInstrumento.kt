package com.psicoevalua.mpaz.domain.model

/** Resumen por instrumento de las aplicaciones que ya terminaron el estudiante. */
data class ResumenInstrumento(
    val nombre: String,
    val finalizadas: Int,
    val revisadas: Int,
    val promedio: Double?,   // null si el instrumento no permite puntaje
    val maximo: Int?,
    val minimoObtenido: Int?,
    val maximoObtenido: Int?
)
