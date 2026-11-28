package com.psicoevalua.mpaz.data.memory

import com.psicoevalua.mpaz.core.CodigoGenerator
import com.psicoevalua.mpaz.core.formatoFecha
import com.psicoevalua.mpaz.core.formatoHora
import com.psicoevalua.mpaz.domain.PuntajeCalculator
import com.psicoevalua.mpaz.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** Implementación única de RepositorioPsicologo y RepositorioEstudiante. Se reinicia al cerrar la app. */
class RepositorioEnMemoria(
    private val puntajeCalculator: PuntajeCalculator,
    private val codigos: CodigoGenerator
) : RepositorioPsicologo, RepositorioEstudiante {

    companion object {
        const val VIGENCIA_CODIGO_MS = 30 * 60 * 1000L
    }

    private val _catalogo = MutableStateFlow(DatosSemilla.instrumentos)
    private val catalogo: List<Instrumento> get() = _catalogo.value
    private val alumnos = DatosSemilla.estudiantes
    private val _aplicaciones = MutableStateFlow(DatosSemilla.aplicaciones(codigos))
    private val _auditoria = MutableStateFlow<List<RegistroAuditoria>>(emptyList())
    private val _usuario = MutableStateFlow<UsuarioActivo?>(null)
    private var siguienteId = _aplicaciones.value.size + 1

    override val usuarioActivo: StateFlow<UsuarioActivo?> = _usuario.asStateFlow()

    // ───────────── Utilidades privadas ─────────────
    private fun exigirUsuario(): UsuarioActivo =
        _usuario.value ?: throw SecurityException("Solo el psicólogo puede realizar esta acción")

    private fun auditar(usuario: UsuarioActivo, accion: String) {
        val registro = RegistroAuditoria(System.currentTimeMillis(), usuario.nombreUsuario, accion)
        _auditoria.update { listOf(registro) + it }
    }

    private fun buscar(id: Int): Aplicacion? = _aplicaciones.value.firstOrNull { it.id == id }

    private fun actualizar(id: Int, cambio: (Aplicacion) -> Aplicacion) {
        _aplicaciones.update { lista -> lista.map { if (it.id == id) cambio(it) else it } }
    }

    private fun armar(a: Aplicacion) = AplicacionVista(
        aplicacion = a,
        instrumento = catalogo.first { it.id == a.instrumentoId },
        estudiante = alumnos.first { it.id == a.estudianteId }
    )

    private fun codigoNuevo(): String {
        val usados = _aplicaciones.value.map { it.codigo }.toSet()
        var codigo: String
        do { codigo = codigos.generar() } while (codigo in usados)
        return codigo
    }

    // ───────────── RepositorioPsicologo ─────────────
    override fun iniciarSesion(usuario: UsuarioActivo) {
        _usuario.value = usuario
        auditar(usuario, "Inició sesión")
    }

    override fun restaurarSesion(usuario: UsuarioActivo) {
        _usuario.value = usuario
    }

    override fun cerrarSesion() {
        _usuario.value?.let { auditar(it, "Cerró sesión") }
        _usuario.value = null
    }

    override fun instrumentos(): List<Instrumento> = catalogo
    override fun estudiantes(): List<Estudiante> = alumnos

    override fun catalogo(): Flow<List<Instrumento>> = _catalogo.asStateFlow()

    override fun crearInstrumento(nuevo: Instrumento): Instrumento {
        val usuario = exigirUsuario()
        require(nuevo.nombre.isNotBlank()) { "El instrumento necesita un nombre" }
        val id = (catalogo.maxOfOrNull { it.id } ?: 0) + 1
        val creado = nuevo.copy(id = id)
        _catalogo.update { it + creado }
        auditar(usuario, "Creó el instrumento ${creado.nombre}")
        return creado
    }

    override fun modificarInstrumento(editado: Instrumento) {
        val usuario = exigirUsuario()
        require(editado.nombre.isNotBlank()) { "El instrumento necesita un nombre" }
        if (catalogo.none { it.id == editado.id }) return
        _catalogo.update { lista -> lista.map { if (it.id == editado.id) editado else it } }
        auditar(usuario, "Modificó el instrumento ${editado.nombre}")
    }

    override fun tieneAplicacionesIniciadas(instrumentoId: Int): Boolean =
        _aplicaciones.value.any { it.instrumentoId == instrumentoId && it.estado != EstadoAplicacion.PENDIENTE }

    override fun detalleInstrumento(id: Int): Instrumento? {
        val usuario = exigirUsuario()
        val instrumento = catalogo.firstOrNull { it.id == id }
        if (instrumento != null) auditar(usuario, "Consultó el detalle de ${instrumento.nombre}")
        return instrumento
    }

    override fun aplicaciones(): Flow<List<AplicacionVista>> {
        exigirUsuario()
        return _aplicaciones.map { lista -> lista.map(::armar) }
    }

    override fun aplicacion(id: Int): Flow<AplicacionVista?> {
        exigirUsuario()
        return _aplicaciones.map { lista -> lista.firstOrNull { it.id == id }?.let(::armar) }
    }

    override fun crearAplicacion(instrumentoId: Int, estudianteId: String): Aplicacion {
        val usuario = exigirUsuario()
        val instrumento = catalogo.firstOrNull { it.id == instrumentoId } ?: error("El instrumento no existe")
        val estudiante = alumnos.firstOrNull { it.id == estudianteId } ?: error("El estudiante no existe")
        require(instrumento.estado == EstadoInstrumento.DISPONIBLE) { "El instrumento no está disponible" }

        val ahora = System.currentTimeMillis()
        val codigo = codigoNuevo()
        val nueva = Aplicacion(
            id = siguienteId++, instrumentoId = instrumentoId, estudianteId = estudianteId,
            codigo = codigo, creadaEn = ahora, venceEn = ahora + VIGENCIA_CODIGO_MS
        )
        _aplicaciones.update { it + nueva }
        auditar(usuario, "Creó aplicación de ${instrumento.nombre} para ${estudiante.id}")
        auditar(usuario, "Generó código ${codigo.take(4)}…")
        return nueva
    }

    override fun renovarCodigo(aplicacionId: Int) {
        val usuario = exigirUsuario()
        val app = buscar(aplicacionId) ?: return
        if (app.estado != EstadoAplicacion.PENDIENTE || app.usado) return
        val codigo = codigoNuevo()
        actualizar(aplicacionId) { it.copy(codigo = codigo, venceEn = System.currentTimeMillis() + VIGENCIA_CODIGO_MS) }
        auditar(usuario, "Renovó código ${codigo.take(4)}… de ${app.estudianteId}")
    }

    override fun revision(aplicacionId: Int): Flow<Revision?> {
        exigirUsuario()
        return _aplicaciones.map { lista ->
            lista.firstOrNull { it.id == aplicacionId }?.let { app ->
                val vista = armar(app)
                Revision(vista, puntajeCalculator.calcular(vista.instrumento, app.respuestas))
            }
        }
    }

    override fun registrarConsulta(aplicacionId: Int) {
        val usuario = exigirUsuario()
        val app = buscar(aplicacionId) ?: return
        if (app.estado != EstadoAplicacion.FINALIZADA && app.estado != EstadoAplicacion.REVISADA) return
        auditar(usuario, "Consultó respuestas ${app.estudianteId}")
    }

    override fun marcarRevisada(aplicacionId: Int) {
        val usuario = exigirUsuario()
        val app = buscar(aplicacionId) ?: return
        if (app.estado != EstadoAplicacion.FINALIZADA) return
        actualizar(aplicacionId) { it.copy(estado = EstadoAplicacion.REVISADA) }
        auditar(usuario, "Marcó como revisada ${app.estudianteId}")
    }

    override fun guardarObservacion(aplicacionId: Int, texto: String) {
        val usuario = exigirUsuario()
        val app = buscar(aplicacionId) ?: return
        if (app.estado != EstadoAplicacion.FINALIZADA && app.estado != EstadoAplicacion.REVISADA) return
        val ahora = System.currentTimeMillis()
        val obs = Observacion(texto, ahora.formatoFecha(), ahora.formatoHora(), usuario.nombreUsuario)
        actualizar(aplicacionId) { it.copy(observaciones = it.observaciones + obs) }
        auditar(usuario, "Guardó observación de ${app.estudianteId}")
    }

    override fun auditoria(): Flow<List<RegistroAuditoria>> {
        exigirUsuario()
        return _auditoria
    }

    // ───────────── RepositorioEstudiante (no devuelve resultados) ─────────────
    override fun validarCodigo(codigo: String): ResultadoCodigo {
        val buscado = codigos.normalizar(codigo)
        val app = _aplicaciones.value.firstOrNull { it.codigo == buscado } ?: return ResultadoCodigo.Invalido
        if (app.usado || app.estado != EstadoAplicacion.PENDIENTE) return ResultadoCodigo.Usado
        if (System.currentTimeMillis() > app.venceEn) return ResultadoCodigo.Vencido
        return ResultadoCodigo.Valido(app.id)
    }

    override fun instrumentoAsignado(aplicacionId: Int): Instrumento? =
        buscar(aplicacionId)?.let { app -> catalogo.firstOrNull { it.id == app.instrumentoId } }

    override fun comenzar(aplicacionId: Int) {
        // Solo una aplicación pendiente puede comenzar (evita reabrir una ya iniciada o finalizada)
        if (buscar(aplicacionId)?.estado != EstadoAplicacion.PENDIENTE) return
        actualizar(aplicacionId) {
            it.copy(estado = EstadoAplicacion.EN_DESARROLLO, usado = true, inicio = System.currentTimeMillis())
        }
    }

    override fun guardarRespuesta(aplicacionId: Int, preguntaId: Int, opcionIndex: Int) {
        val app = buscar(aplicacionId) ?: return
        if (app.estado != EstadoAplicacion.EN_DESARROLLO) return
        actualizar(aplicacionId) {
            it.copy(respuestas = it.respuestas.filterNot { r -> r.preguntaId == preguntaId } + Respuesta(preguntaId, opcionIndex))
        }
    }

    override fun finalizar(aplicacionId: Int) {
        val app = buscar(aplicacionId) ?: return
        if (app.estado != EstadoAplicacion.EN_DESARROLLO) return
        actualizar(aplicacionId) { it.copy(estado = EstadoAplicacion.FINALIZADA, fin = System.currentTimeMillis()) }
    }
}
