package com.psicoevalua.mpaz.data.remote

import com.psicoevalua.mpaz.core.formatoFecha
import com.psicoevalua.mpaz.core.formatoHora
import com.psicoevalua.mpaz.domain.model.Aplicacion
import com.psicoevalua.mpaz.domain.model.AplicacionVista
import com.psicoevalua.mpaz.domain.model.EstadoAplicacion
import com.psicoevalua.mpaz.domain.model.EstadoInstrumento
import com.psicoevalua.mpaz.domain.model.Estudiante
import com.psicoevalua.mpaz.domain.model.Instrumento
import com.psicoevalua.mpaz.domain.model.Observacion
import com.psicoevalua.mpaz.domain.model.Pregunta
import com.psicoevalua.mpaz.domain.model.Puntaje
import com.psicoevalua.mpaz.domain.model.ReglaPuntaje
import com.psicoevalua.mpaz.domain.model.Respuesta
import com.psicoevalua.mpaz.domain.model.Revision

internal fun Long.aInt(): Int = toInt()

internal fun String.aEstadoInstrumento(): EstadoInstrumento =
    runCatching { EstadoInstrumento.valueOf(this) }.getOrDefault(EstadoInstrumento.NO_DISPONIBLE)

internal fun String.aEstadoAplicacion(): EstadoAplicacion =
    runCatching { EstadoAplicacion.valueOf(this) }.getOrDefault(EstadoAplicacion.PENDIENTE)

private fun List<String>.opcionesODefecto(): List<String> =
    if (isEmpty()) listOf("Nunca", "A veces", "Casi siempre", "Siempre") else this

// ───────────── Instrumentos ─────────────

internal fun InstrumentoResumenDto.aDominio(): Instrumento = Instrumento(
    id = id.aInt(),
    nombre = nombre,
    tipo = tipo,
    nivelEdad = nivelEdad,
    minutos = minutos,
    escalaTexto = "",
    estado = estado.aEstadoInstrumento(),
    instrucciones = "",
    preguntas = emptyList(),
    regla = null,
    permitePuntaje = permitePuntaje,
    totalPreguntas = totalPreguntas
)

internal fun InstrumentoDetalleDto.aDominio(): Instrumento {
    val textos = opciones.map { it.texto }.opcionesODefecto()
    val preguntasDominio = preguntas.sortedBy { it.orden }.map {
        Pregunta(it.id.aInt(), it.texto, textos)
    }
    val regla = if (permitePuntaje) {
        ReglaPuntaje(
            descripcion = reglaDescripcion ?: "Puntaje de prueba.",
            puntosPorOpcion = opciones.map { it.puntos }.ifEmpty { listOf(1, 2, 3, 4) }
        )
    } else null
    return Instrumento(
        id = id.aInt(),
        nombre = nombre,
        tipo = tipo,
        nivelEdad = nivelEdad,
        minutos = minutos,
        escalaTexto = escalaTexto,
        estado = estado.aEstadoInstrumento(),
        instrucciones = instrucciones,
        preguntas = preguntasDominio,
        regla = regla,
        permitePuntaje = permitePuntaje,
        totalPreguntas = preguntasDominio.size
    )
}

// ───────────── Aplicaciones ─────────────

internal fun AplicacionResumenDto.aVista(
    catalogo: List<Instrumento>,
    estudiantes: List<Estudiante>,
    codigoConocido: String?
): AplicacionVista {
    val instrumento = catalogo.firstOrNull { it.id == instrumentoId.aInt() }
        ?: Instrumento(
            id = instrumentoId.aInt(), nombre = instrumentoNombre, tipo = "", nivelEdad = "",
            minutos = 0, escalaTexto = "", estado = EstadoInstrumento.NO_DISPONIBLE,
            instrucciones = "", preguntas = emptyList(), regla = null,
            permitePuntaje = false, totalPreguntas = totalPreguntas
        )
    val estudiante = estudiantes.firstOrNull { it.id == estudianteId } ?: Estudiante(estudianteId, curso)
    val aplicacion = Aplicacion(
        id = id.aInt(),
        instrumentoId = instrumentoId.aInt(),
        estudianteId = estudianteId,
        codigo = codigoConocido.orEmpty(),
        creadaEn = creadaEn,
        venceEn = venceEn,
        usado = usado,
        estado = estado.aEstadoAplicacion(),
        respuestas = emptyList(),
        observaciones = emptyList(),
        respondidas = respondidas,
        totalPreguntas = totalPreguntas
    )
    return AplicacionVista(aplicacion, instrumento, estudiante)
}

internal fun AplicacionCreadaDto.aAplicacion(catalogo: List<Instrumento>): Aplicacion {
    val total = catalogo.firstOrNull { it.id == instrumentoId.aInt() }?.totalPreguntas ?: 0
    return Aplicacion(
        id = id.aInt(),
        instrumentoId = instrumentoId.aInt(),
        estudianteId = estudianteId,
        codigo = codigo.orEmpty(),
        creadaEn = creadaEn,
        venceEn = venceEn,
        usado = false,
        estado = estado.aEstadoAplicacion(),
        respondidas = 0,
        totalPreguntas = total
    )
}

internal fun AplicacionCreadaDto.aVista(
    catalogo: List<Instrumento>,
    estudiantes: List<Estudiante>
): AplicacionVista {
    val instrumento = catalogo.firstOrNull { it.id == instrumentoId.aInt() }
        ?: Instrumento(
            id = instrumentoId.aInt(), nombre = instrumentoNombre, tipo = "", nivelEdad = "",
            minutos = 0, escalaTexto = "", estado = EstadoInstrumento.NO_DISPONIBLE,
            instrucciones = "", preguntas = emptyList(), regla = null,
            permitePuntaje = false, totalPreguntas = 0
        )
    val estudiante = estudiantes.firstOrNull { it.id == estudianteId } ?: Estudiante(estudianteId, curso)
    return AplicacionVista(aAplicacion(catalogo), instrumento, estudiante)
}

// ───────────── Revisión ─────────────

internal fun RevisionDto.aRevision(codigoConocido: String?): Revision {
    val preguntasDominio = preguntas.sortedBy { it.orden }.map {
        Pregunta(it.id.aInt(), it.texto, it.opciones.opcionesODefecto())
    }
    val instrumentoDominio = Instrumento(
        id = instrumento.id.aInt(),
        nombre = instrumento.nombre,
        tipo = instrumento.tipo,
        nivelEdad = instrumento.nivelEdad,
        minutos = instrumento.minutos,
        escalaTexto = instrumento.escalaTexto,
        estado = EstadoInstrumento.DISPONIBLE,
        instrucciones = instrumento.instrucciones,
        preguntas = preguntasDominio,
        regla = if (instrumento.permitePuntaje) {
            ReglaPuntaje(instrumento.reglaDescripcion ?: "Puntaje de prueba.", emptyList())
        } else null,
        permitePuntaje = instrumento.permitePuntaje,
        totalPreguntas = preguntasDominio.size
    )
    val respuestasDominio = preguntas.mapNotNull { p ->
        p.respuestaIndex?.let { Respuesta(p.id.aInt(), it) }
    }
    val observacionesDominio = observaciones.map {
        Observacion(it.texto, it.fechaHora.formatoFecha(), it.fechaHora.formatoHora(), it.usuario)
    }
    val aplicacion = Aplicacion(
        id = id.aInt(),
        instrumentoId = instrumento.id.aInt(),
        estudianteId = estudiante.id,
        codigo = codigoConocido.orEmpty(),
        creadaEn = creadaEn,
        venceEn = 0L,
        usado = true,
        estado = estado.aEstadoAplicacion(),
        inicio = inicio,
        fin = fin,
        respuestas = respuestasDominio,
        observaciones = observacionesDominio,
        respondidas = respuestasDominio.size,
        totalPreguntas = preguntasDominio.size
    )
    val puntajeDominio = puntaje?.let { Puntaje(it.obtenido, it.maximo) }
    return Revision(
        AplicacionVista(aplicacion, instrumentoDominio, Estudiante(estudiante.id, estudiante.curso)),
        puntajeDominio
    )
}

// ───────────── Estudiante ─────────────

internal fun ActividadDto.aInstrumento(): Instrumento {
    val preguntasDominio = preguntas.sortedBy { it.orden }.map {
        Pregunta(it.id.aInt(), it.texto, it.opciones.opcionesODefecto())
    }
    return Instrumento(
        id = instrumento.id.aInt(),
        nombre = instrumento.nombre,
        tipo = instrumento.tipo,
        nivelEdad = instrumento.nivelEdad,
        minutos = instrumento.minutos,
        escalaTexto = instrumento.escalaTexto,
        estado = EstadoInstrumento.DISPONIBLE,
        instrucciones = instrumento.instrucciones,
        preguntas = preguntasDominio,
        regla = null,
        permitePuntaje = false,
        totalPreguntas = if (preguntasDominio.isEmpty()) instrumento.totalPreguntas else preguntasDominio.size
    )
}
