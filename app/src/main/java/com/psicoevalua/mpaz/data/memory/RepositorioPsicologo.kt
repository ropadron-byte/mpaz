package com.psicoevalua.mpaz.data.memory

import com.psicoevalua.mpaz.domain.model.Aplicacion
import com.psicoevalua.mpaz.domain.model.AplicacionVista
import com.psicoevalua.mpaz.domain.model.Estudiante
import com.psicoevalua.mpaz.domain.model.Instrumento
import com.psicoevalua.mpaz.domain.model.RegistroAuditoria
import com.psicoevalua.mpaz.domain.model.Revision
import com.psicoevalua.mpaz.domain.model.UsuarioActivo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * Todo lo que puede hacer el psicólogo. Las funciones (salvo las de sesión) exigen un psicólogo con
 * sesión abierta y registran auditoría en cada consulta o modificación (RF-17).
 */
interface RepositorioPsicologo {
    // Sesión (quién es el responsable que queda en la auditoría)
    val usuarioActivo: StateFlow<UsuarioActivo?>
    fun iniciarSesion(usuario: UsuarioActivo)      // login manual: registra "Inició sesión"
    fun restaurarSesion(usuario: UsuarioActivo)    // sesión recordada: no registra nada
    fun cerrarSesion()

    // Catálogo
    fun instrumentos(): List<Instrumento>
    fun estudiantes(): List<Estudiante>
    fun detalleInstrumento(id: Int): Instrumento?  // registra la consulta
    fun catalogo(): Flow<List<Instrumento>>        // se actualiza al crear o modificar
    fun crearInstrumento(nuevo: Instrumento): Instrumento
    fun modificarInstrumento(editado: Instrumento)

    fun tieneAplicacionesIniciadas(instrumentoId: Int): Boolean  // bloquea editar sus preguntas

    // Aplicaciones (monitor, historial y código)
    fun aplicaciones(): Flow<List<AplicacionVista>>
    fun aplicacion(id: Int): Flow<AplicacionVista?>
    fun crearAplicacion(instrumentoId: Int, estudianteId: String): Aplicacion
    fun renovarCodigo(aplicacionId: Int)

    // Revisión
    fun revision(aplicacionId: Int): Flow<Revision?>
    fun registrarConsulta(aplicacionId: Int)       // registra que se abrieron las respuestas
    fun marcarRevisada(aplicacionId: Int)
    fun guardarObservacion(aplicacionId: Int, texto: String)

    // Auditoría
    fun auditoria(): Flow<List<RegistroAuditoria>>
}
