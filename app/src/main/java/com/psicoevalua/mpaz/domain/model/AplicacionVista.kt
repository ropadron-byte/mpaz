package com.psicoevalua.mpaz.domain.model

/** Aplicación junto con su instrumento y estudiante, lista para mostrar. */
data class AplicacionVista(
    val aplicacion: Aplicacion,
    val instrumento: Instrumento,
    val estudiante: Estudiante
)

data class Puntaje(val obtenido: Int, val maximo: Int)

/** Lo que ve el psicólogo al revisar: la aplicación y su puntaje de prueba (si el instrumento lo permite). */
data class Revision(val vista: AplicacionVista, val puntaje: Puntaje?)
