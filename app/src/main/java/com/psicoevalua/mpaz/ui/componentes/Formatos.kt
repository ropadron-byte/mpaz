package com.psicoevalua.mpaz.ui.componentes

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val LOCALE_CL: Locale = Locale.forLanguageTag("es-CL")

/** "16-10 10:31" */
fun formatearFechaHora(ms: Long): String = SimpleDateFormat("dd-MM HH:mm", LOCALE_CL).format(Date(ms))

/** "16-10" */
fun formatearFecha(ms: Long): String = SimpleDateFormat("dd-MM", LOCALE_CL).format(Date(ms))

/** "10:31" */
fun formatearHora(ms: Long): String = SimpleDateFormat("HH:mm", LOCALE_CL).format(Date(ms))
