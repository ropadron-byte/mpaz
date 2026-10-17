package com.psicoevalua.mpaz.data.memory

import com.psicoevalua.mpaz.domain.Puntaje
import com.psicoevalua.mpaz.domain.model.Aplicacion
import com.psicoevalua.mpaz.domain.model.Estudiante
import com.psicoevalua.mpaz.domain.model.Instrumento
import com.psicoevalua.mpaz.domain.model.RegistroAuditoria
import kotlinx.coroutines.flow.StateFlow

/** Lo que ve el psicólogo al revisar una aplicación finalizada (RF-07, RF-08). */
data class Revision(
    val aplicacion: Aplicacion,
    val instrumento: Instrumento,
    val estudiante: Estudiante?,
    /** null si el instrumento no permite puntaje. */
    val puntaje: Puntaje?,
)

/**
 * Todo lo que puede hacer el psicólogo, incluido leer respuestas y resultados.
 * Solo las pantallas de ui/psicologo reciben esta interfaz.
 * Cada consulta o modificación registra una línea de auditoría (RF-17).
 */
interface RepositorioPsicologo {

    val instrumentos: StateFlow<List<Instrumento>>
    val estudiantes: StateFlow<List<Estudiante>>
    val aplicaciones: StateFlow<List<Aplicacion>>

    /** Más reciente primero. */
    val auditoria: StateFlow<List<RegistroAuditoria>>

    fun instrumento(id: String): Instrumento?
    fun estudiante(id: String): Estudiante?
    fun aplicacion(id: String): Aplicacion?

    /** Devuelve el instrumento y registra la consulta (RF-03). */
    fun consultarInstrumento(usuario: String, id: String): Instrumento?

    /**
     * Crea una aplicación y su código temporal (RF-04, RF-05).
     * Devuelve null si el instrumento no está disponible o el estudiante no existe.
     */
    fun crearAplicacion(usuario: String, instrumentoId: String, estudianteId: String): Aplicacion?

    /** Respuestas y puntaje; solo si la aplicación ya finalizó. Registra la consulta. */
    fun consultarRevision(usuario: String, aplicacionId: String): Revision?

    /** FINALIZADA → REVISADA. Devuelve false si no corresponde. */
    fun marcarRevisada(usuario: String, aplicacionId: String): Boolean

    /** Guarda una observación (RF-09). Devuelve false si el texto está vacío o la aplicación no finalizó. */
    fun guardarObservacion(usuario: String, aplicacionId: String, texto: String): Boolean

    /** Registra una acción cualquiera en la auditoría (inicio y cierre de sesión, etc.). */
    fun registrarAccion(usuario: String, accion: String)
}
