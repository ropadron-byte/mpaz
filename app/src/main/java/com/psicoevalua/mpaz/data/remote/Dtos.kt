package com.psicoevalua.mpaz.data.remote

import kotlinx.serialization.Serializable

/*
 * DTOs que reflejan exactamente el contrato de `mpaz_backend/docs/api.md`.
 * Las fechas llegan como epoch millis (Long) y los estados como texto.
 */

@Serializable
data class LoginRequest(val usuario: String, val contrasena: String)

@Serializable
data class UsuarioDto(
    val id: Long,
    val nombreUsuario: String,
    val nombreVisible: String
)

@Serializable
data class LoginResponse(
    val token: String,
    val tipo: String = "Bearer",
    val expiraEn: Long,
    val usuario: UsuarioDto
)

@Serializable
data class EstudianteDto(val id: String, val curso: String)

// ───────────── Instrumentos ─────────────

@Serializable
data class InstrumentoResumenDto(
    val id: Long,
    val nombre: String,
    val tipo: String,
    val nivelEdad: String,
    val minutos: Int,
    val estado: String,
    val permitePuntaje: Boolean,
    val totalPreguntas: Int = 0
)

@Serializable
data class OpcionDto(val orden: Int = 0, val texto: String, val puntos: Int = 0)

@Serializable
data class PreguntaDto(val id: Long = 0, val orden: Int = 0, val texto: String)

@Serializable
data class InstrumentoDetalleDto(
    val id: Long,
    val nombre: String,
    val tipo: String,
    val nivelEdad: String,
    val minutos: Int,
    val escalaTexto: String = "",
    val estado: String,
    val instrucciones: String = "",
    val permitePuntaje: Boolean = false,
    val reglaDescripcion: String? = null,
    val opciones: List<OpcionDto> = emptyList(),
    val preguntas: List<PreguntaDto> = emptyList()
)

@Serializable
data class OpcionRequest(val texto: String, val puntos: Int)

@Serializable
data class PreguntaRequest(val texto: String)

@Serializable
data class InstrumentoRequest(
    val nombre: String,
    val tipo: String,
    val nivelEdad: String,
    val minutos: Int,
    val escalaTexto: String,
    val estado: String,
    val instrucciones: String,
    val permitePuntaje: Boolean,
    val reglaDescripcion: String? = null,
    val opciones: List<OpcionRequest>,
    val preguntas: List<PreguntaRequest>
)

// ───────────── Aplicaciones (psicólogo) ─────────────

@Serializable
data class AplicacionResumenDto(
    val id: Long,
    val estudianteId: String,
    val curso: String,
    val instrumentoId: Long,
    val instrumentoNombre: String,
    val estado: String,
    val creadaEn: Long,
    val venceEn: Long,
    val usado: Boolean = false,
    val respondidas: Int = 0,
    val totalPreguntas: Int = 0
)

@Serializable
data class PaginaAplicacionesDto(
    val contenido: List<AplicacionResumenDto> = emptyList(),
    val pagina: Int = 0,
    val tamanio: Int = 0,
    val totalElementos: Long = 0,
    val totalPaginas: Int = 0
)

@Serializable
data class CrearAplicacionRequest(val instrumentoId: Long, val estudianteId: String)

@Serializable
data class AplicacionCreadaDto(
    val id: Long,
    val estudianteId: String,
    val curso: String,
    val instrumentoId: Long,
    val instrumentoNombre: String,
    val estado: String,
    val creadaEn: Long,
    val venceEn: Long,
    val codigo: String? = null
)

@Serializable
data class PuntajeDto(val obtenido: Int, val maximo: Int)

@Serializable
data class InstrumentoRevisionDto(
    val id: Long,
    val nombre: String,
    val tipo: String,
    val nivelEdad: String,
    val minutos: Int,
    val escalaTexto: String = "",
    val instrucciones: String = "",
    val permitePuntaje: Boolean = false,
    val reglaDescripcion: String? = null
)

@Serializable
data class PreguntaRevisionDto(
    val id: Long,
    val orden: Int = 0,
    val texto: String,
    val opciones: List<String> = emptyList(),
    val respuestaIndex: Int? = null,
    val respuestaTexto: String? = null
)

@Serializable
data class ObservacionDto(
    val texto: String,
    val fechaHora: Long,
    val usuario: String
)

@Serializable
data class RevisionDto(
    val id: Long,
    val estudiante: EstudianteDto,
    val instrumento: InstrumentoRevisionDto,
    val estado: String,
    val creadaEn: Long,
    val inicio: Long? = null,
    val fin: Long? = null,
    val puntaje: PuntajeDto? = null,
    val preguntas: List<PreguntaRevisionDto> = emptyList(),
    val observaciones: List<ObservacionDto> = emptyList()
)

@Serializable
data class ObservacionRequest(val texto: String)

// ───────────── Auditoría ─────────────

@Serializable
data class AuditoriaDto(
    val id: Long,
    val fechaHora: Long,
    val usuario: String,
    val aplicacionId: Long? = null,
    val accion: String,
    val detalle: String? = null
)

@Serializable
data class PaginaAuditoriaDto(
    val contenido: List<AuditoriaDto> = emptyList(),
    val pagina: Int = 0,
    val tamanio: Int = 0,
    val totalElementos: Long = 0,
    val totalPaginas: Int = 0
)

// ───────────── Estudiante ─────────────

@Serializable
data class AccesoRequest(val codigo: String)

@Serializable
data class InstrumentoEstudianteDto(
    val id: Long,
    val nombre: String,
    val tipo: String,
    val nivelEdad: String,
    val minutos: Int,
    val escalaTexto: String = "",
    val instrucciones: String = "",
    val totalPreguntas: Int = 0
)

@Serializable
data class AccesoResponseDto(
    val token: String,
    val tipo: String = "Bearer",
    val expiraEn: Long,
    val aplicacionId: Long,
    val estado: String,
    val estudiante: EstudianteDto,
    val instrumento: InstrumentoEstudianteDto
)

@Serializable
data class PreguntaEstudianteDto(
    val id: Long,
    val orden: Int = 0,
    val texto: String,
    val opciones: List<String> = emptyList(),
    val respuestaIndex: Int? = null
)

@Serializable
data class ActividadDto(
    val aplicacionId: Long,
    val estado: String,
    val inicio: Long? = null,
    val fin: Long? = null,
    val estudiante: EstudianteDto,
    val instrumento: InstrumentoEstudianteDto,
    val preguntas: List<PreguntaEstudianteDto> = emptyList(),
    val respondidas: Int = 0
)

@Serializable
data class RespuestaRequest(val preguntaId: Long, val opcionIndex: Int)

@Serializable
data class RespuestaDto(val preguntaId: Long, val opcionIndex: Int)

@Serializable
data class FinalizacionDto(
    val aplicacionId: Long,
    val estado: String,
    val mensaje: String = ""
)

// ───────────── Error uniforme del backend ─────────────

@Serializable
data class ErrorDto(
    val status: Int = 0,
    val codigo: String? = null,
    val mensaje: String? = null,
    val error: String? = null
)
