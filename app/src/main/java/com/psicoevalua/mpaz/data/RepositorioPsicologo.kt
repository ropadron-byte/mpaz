package com.psicoevalua.mpaz.data

import com.psicoevalua.mpaz.domain.model.Aplicacion
import com.psicoevalua.mpaz.domain.model.AplicacionVista
import com.psicoevalua.mpaz.domain.model.Estudiante
import com.psicoevalua.mpaz.domain.model.Instrumento
import com.psicoevalua.mpaz.domain.model.RegistroAuditoria
import com.psicoevalua.mpaz.domain.model.ResumenInstrumento
import com.psicoevalua.mpaz.domain.model.Revision
import com.psicoevalua.mpaz.domain.model.UsuarioActivo
import kotlinx.coroutines.flow.StateFlow

/**
 * Todo lo que puede hacer el psicólogo contra la API.
 *
 * Las lecturas salen de una caché local que se refresca tras cada operación, para que las
 * pantallas puedan seguir observando `StateFlow`. Las escrituras son `suspend`.
 */
interface RepositorioPsicologo {
    val usuarioActivo: StateFlow<UsuarioActivo?>
    val catalogo: StateFlow<List<Instrumento>>
    val aplicaciones: StateFlow<List<AplicacionVista>>
    val auditoria: StateFlow<List<RegistroAuditoria>>
    val revisiones: StateFlow<Map<Int, Revision>>

    // Sesión
    suspend fun iniciarSesion(usuario: String, clave: String, mantener: Boolean): UsuarioActivo
    suspend fun restaurarSesion(): UsuarioActivo?
    suspend fun cerrarSesion()

    // Catálogo
    fun instrumentos(): List<Instrumento>
    fun estudiantes(): List<Estudiante>
    fun aplicacion(id: Int): AplicacionVista?
    suspend fun detalleInstrumento(id: Int): Instrumento?
    suspend fun crearInstrumento(nuevo: Instrumento): Instrumento
    suspend fun modificarInstrumento(editado: Instrumento)
    fun tieneAplicacionesIniciadas(instrumentoId: Int): Boolean

    // Aplicaciones
    suspend fun crearAplicacion(instrumentoId: Int, estudianteId: String): Aplicacion
    suspend fun renovarCodigo(aplicacionId: Int)

    /** El backend solo entrega el código al crearlo o renovarlo; nunca se puede volver a leer. */
    fun codigoConocido(aplicacionId: Int): String?

    // Revisión y observaciones
    suspend fun revision(aplicacionId: Int): Revision?
    suspend fun marcarRevisada(aplicacionId: Int)
    suspend fun guardarObservacion(aplicacionId: Int, texto: String)

    // Auditoría y resumen
    suspend fun recargarAuditoria()
    suspend fun resumenResultados(): List<ResumenInstrumento>
}
