package com.psicoevalua.mpaz.core

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val local = Locale("es", "CL")

fun Long.formatoHora(): String = SimpleDateFormat("HH:mm", local).format(Date(this))
fun Long.formatoFecha(): String = SimpleDateFormat("dd-MM-yyyy", local).format(Date(this))
fun Long.formatoFechaHora(): String = SimpleDateFormat("dd-MM HH:mm", local).format(Date(this))
