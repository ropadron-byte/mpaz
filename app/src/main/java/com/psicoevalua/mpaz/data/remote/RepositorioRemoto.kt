package com.psicoevalua.mpaz.data.remote

import com.psicoevalua.mpaz.data.RepositorioEstudiante
import com.psicoevalua.mpaz.data.RepositorioPsicologo
import com.psicoevalua.mpaz.data.ResultadoCodigo
import com.psicoevalua.mpaz.data.session.SessionManager
import com.psicoevalua.mpaz.domain.model.Aplicacion
import com.psicoevalua.mpaz.domain.model.AplicacionVista
import com.psicoevalua.mpaz.domain.model.EstadoAplicacion
import com.psicoevalua.mpaz.domain.model.Estudiante
import com.psicoevalua.mpaz.domain.model.Instrumento
import com.psicoevalua.mpaz.domain.model.Observacion
import com.psicoevalua.mpaz.domain.model.RegistroAuditoria
import com.psicoevalua.mpaz.domain.model.ResumenInstrumento
import com.psicoevalua.mpaz.domain.model.Revision
import com.psicoevalua.mpaz.domain.model.Rol
import com.psicoevalua.mpaz.domain.model.UsuarioActivo
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update

/**
 * Única implementación de ambos repositorios: habla con la API y mantiene una caché observable
 * para que las pantallas no tengan que hacer peticiones en cada recomposición.
 *
 * Regla de confidencialidad: las rutas del alumno nunca reciben un `aplicacionId`; el servidor
 * lo deduce del token.
 */
class RepositorioRemoto(
    private val api: ApiService,
    private val session: SessionManager
) : RepositorioPsicologo, RepositorioEstudiante {

    private val _usuarioActivo = MutableStateFlow<UsuarioActivo?>(null)
    private val _catalogo = MutableStateFlow<List<Instrumento>>(emptyList())
    private val _aplicaciones = MutableStateFlow<List<AplicacionVista>>(emptyList())
    private val _auditoria = MutableStateFlow<List<RegistroAuditoria>>(emptyList())
    private val _revisiones = MutableStateFlow<Map<Int, Revision>>(emptyMap())

    private var estudiantesCache: List<Estudiante> = emptyList()

    /** El backend solo entrega el código completo al crearlo o renovarlo. */
    private val codigosConocidos = mutableMapOf<Int, String>()

    private var actividadCache: ActividadDto? = null

    override val usuarioActivo: StateFlow<UsuarioActivo?> = _usuarioActivo.asStateFlow()
    override val catalogo: StateFlow<List<Instrumento>> = _catalogo.asStateFlow()
    override val aplicaciones: StateFlow<List<AplicacionVista>> = _aplicaciones.asStateFlow()
    override val auditoria: StateFlow<List<RegistroAuditoria>> = _auditoria.asStateFlow()
    override val revisiones: StateFlow<Map<Int, Revision>> = _revisiones.asStateFlow()

    // ───────────── Sesión ─────────────

    override suspend fun iniciarSesion(usuario: String, clave: String, mantener: Boolean): UsuarioActivo {
        val respuesta = llamar { api.login(LoginRequest(usuario.trim(), clave)) }
        val u = respuesta.usuario
        val activo = UsuarioActivo(u.id, u.nombreUsuario, u.nombreVisible)
        val ahora = System.currentTimeMillis()
        session.guardarSesion(
            token = respuesta.token,
            usuarioId = u.id,
            rol = Rol.PSICOLOGO,
            nombreUsuario = u.nombreUsuario,
            nombreVisible = u.nombreVisible,
            inicio = ahora,
            expiraEn = ahora + respuesta.expiraEn,
            mantener = mantener
        )
        _usuarioActivo.value = activo
        runCatching { precargar() }
        return activo
    }

    override suspend fun restaurarSesion(): UsuarioActivo? {
        val guardada = session.sesion().first() ?: return null
        if (guardada.rol != Rol.PSICOLOGO) {
            session.cerrarSesion()
            return null
        }
        session.activarSesionRecordada(guardada)
        return try {
            val u = llamar { api.perfil() }
            val activo = UsuarioActivo(u.id, u.nombreUsuario, u.nombreVisible)
            _usuarioActivo.value = activo
            runCatching { precargar() }
            activo
        } catch (e: ApiException) {
            if (e.http == 401 || e.http == 403) {
                session.cerrarSesion()
                _usuarioActivo.value = null
                null
            } else {
                // Sin conexión o error temporal: se conserva la sesión recordada.
                val activo = UsuarioActivo(guardada.usuarioId, guardada.nombreUsuario, guardada.nombreVisible)
                _usuarioActivo.value = activo
                activo
            }
        }
    }

    override suspend fun cerrarSesion() {
        runCatching { llamar { api.logout() } }
        session.cerrarSesion()
        _usuarioActivo.value = null
        _catalogo.value = emptyList()
        _aplicaciones.value = emptyList()
        _auditoria.value = emptyList()
        _revisiones.value = emptyMap()
        codigosConocidos.clear()
    }

    private suspend fun precargar() = coroutineScope {
        val instrumentos = async { llamar { api.instrumentos() } }
        val estudiantes = async { llamar { api.estudiantes() } }
        val aplicaciones = async { llamar { api.aplicaciones(0, 100) } }
        val auditoria = async { llamar { api.auditoria(0, 50) } }

        _catalogo.value = instrumentos.await().map { it.aDominio() }
        estudiantesCache = estudiantes.await().map { Estudiante(it.id, it.curso) }
        _aplicaciones.value = aplicaciones.await().contenido.map { it.aVista(_catalogo.value, estudiantesCache, codigosConocidos[it.id.aInt()]) }
        _auditoria.value = auditoria.await().contenido.map {
            RegistroAuditoria(it.fechaHora, it.usuario, it.detalle?.takeIf { d -> d.isNotBlank() } ?: it.accion)
        }
    }

    // ───────────── Catálogo ─────────────

    override fun instrumentos(): List<Instrumento> = _catalogo.value
    override fun estudiantes(): List<Estudiante> = estudiantesCache
    override fun aplicacion(id: Int): AplicacionVista? = _aplicaciones.value.firstOrNull { it.aplicacion.id == id }

    override suspend fun detalleInstrumento(id: Int): Instrumento? {
        val instrumento = llamar { api.instrumento(id.toLong()) }.aDominio()
        fusionarInstrumento(instrumento)
        return instrumento
    }

    override suspend fun crearInstrumento(nuevo: Instrumento): Instrumento {
        val creado = llamar { api.crearInstrumento(nuevo.aRequest()) }.aDominio()
        fusionarInstrumento(creado)
        return creado
    }

    override suspend fun modificarInstrumento(editado: Instrumento) {
        val actualizado = llamar { api.editarInstrumento(editado.id.toLong(), editado.aRequest()) }.aDominio()
        fusionarInstrumento(actualizado)
    }

    override fun tieneAplicacionesIniciadas(instrumentoId: Int): Boolean =
        _aplicaciones.value.any {
            it.aplicacion.instrumentoId == instrumentoId && it.aplicacion.estado != EstadoAplicacion.PENDIENTE
        }

    private fun fusionarInstrumento(instrumento: Instrumento) {
        _catalogo.update { lista ->
            if (lista.any { it.id == instrumento.id }) lista.map { if (it.id == instrumento.id) instrumento else it }
            else lista + instrumento
        }
    }

    private fun Instrumento.aRequest(): InstrumentoRequest {
        val textos = preguntas.firstOrNull()?.opciones
            ?.takeIf { it.isNotEmpty() }
            ?: listOf("Nunca", "A veces", "Casi siempre", "Siempre")
        val puntos = regla?.puntosPorOpcion ?: List(textos.size) { 0 }
        return InstrumentoRequest(
            nombre = nombre,
            tipo = tipo,
            nivelEdad = nivelEdad,
            minutos = minutos,
            escalaTexto = escalaTexto,
            estado = estado.name,
            instrucciones = instrucciones,
            permitePuntaje = permitePuntaje,
            reglaDescripcion = if (permitePuntaje) {
                regla?.descripcion?.takeIf { it.isNotBlank() } ?: "Puntaje de prueba."
            } else null,
            opciones = textos.mapIndexed { i, texto -> OpcionRequest(texto, puntos.getOrElse(i) { 0 }) },
            preguntas = preguntas.map { PreguntaRequest(it.texto) }
        )
    }

    // ───────────── Aplicaciones ─────────────

    override suspend fun crearAplicacion(instrumentoId: Int, estudianteId: String): Aplicacion {
        val creada = llamar {
            api.crearAplicacion(CrearAplicacionRequest(instrumentoId.toLong(), estudianteId))
        }
        creada.codigo?.let { codigosConocidos[creada.id.aInt()] = it }
        val app = creada.aAplicacion(_catalogo.value)
        runCatching { recargarAplicaciones() }
        if (_aplicaciones.value.none { it.aplicacion.id == app.id }) {
            // Si la recarga falló, al menos la aplicación recién creada queda visible con su código.
            _aplicaciones.update { it + creada.aVista(_catalogo.value, estudiantesCache) }
        }
        return app
    }

    override suspend fun renovarCodigo(aplicacionId: Int) {
        val renovada = llamar { api.renovarCodigo(aplicacionId.toLong()) }
        renovada.codigo?.let { codigosConocidos[aplicacionId] = it }
        _aplicaciones.update { lista ->
            lista.map { vista ->
                if (vista.aplicacion.id != aplicacionId) vista
                else vista.copy(
                    aplicacion = vista.aplicacion.copy(
                        codigo = renovada.codigo.orEmpty(),
                        venceEn = renovada.venceEn
                    )
                )
            }
        }
    }

    override fun codigoConocido(aplicacionId: Int): String? = codigosConocidos[aplicacionId]

    private suspend fun recargarAplicaciones() {
        _aplicaciones.value = llamar { api.aplicaciones(0, 100) }.contenido.map {
            it.aVista(_catalogo.value, estudiantesCache, codigosConocidos[it.id.aInt()])
        }
    }

    // ───────────── Revisión ─────────────

    override suspend fun revision(aplicacionId: Int): Revision? {
        val revision = llamar { api.aplicacion(aplicacionId.toLong()) }
            .aRevision(codigosConocidos[aplicacionId])
        _revisiones.update { it + (aplicacionId to revision) }
        return revision
    }

    override suspend fun marcarRevisada(aplicacionId: Int) {
        val revision = llamar { api.revisar(aplicacionId.toLong()) }
            .aRevision(codigosConocidos[aplicacionId])
        _revisiones.update { it + (aplicacionId to revision) }
        runCatching { recargarAplicaciones() }
    }

    override suspend fun guardarObservacion(aplicacionId: Int, texto: String) {
        llamar { api.observacion(aplicacionId.toLong(), ObservacionRequest(texto)) }
        // Vuelve a cargar la revisión para que la pantalla muestre la observación al regresar.
        runCatching { revision(aplicacionId) }
    }

    override suspend fun recargarAuditoria() {
        _auditoria.value = llamar { api.auditoria(0, 50) }.contenido.map {
            RegistroAuditoria(it.fechaHora, it.usuario, it.detalle?.takeIf { d -> d.isNotBlank() } ?: it.accion)
        }
    }

    override suspend fun resumenResultados(): List<ResumenInstrumento> {
        val terminadas = _aplicaciones.value.filter {
            it.aplicacion.estado == EstadoAplicacion.FINALIZADA ||
                it.aplicacion.estado == EstadoAplicacion.REVISADA
        }
        if (terminadas.isEmpty()) return emptyList()

        // El listado no trae puntajes: se consulta el detalle de cada aplicación terminada.
        val revisadas = coroutineScope {
            terminadas.map { vista ->
                async {
                    vista.aplicacion.id to runCatching { revision(vista.aplicacion.id) }.getOrNull()
                }
            }.awaitAll()
        }.toMap()

        return terminadas
            .groupBy { it.instrumento.id }
            .map { (_, vistas) ->
                val instrumento = vistas.first().instrumento
                val puntajes = vistas.mapNotNull { revisadas[it.aplicacion.id]?.puntaje }
                ResumenInstrumento(
                    nombre = instrumento.nombre,
                    finalizadas = vistas.size,
                    revisadas = vistas.count { it.aplicacion.estado == EstadoAplicacion.REVISADA },
                    promedio = if (puntajes.isEmpty()) null else puntajes.map { it.obtenido }.average(),
                    maximo = puntajes.firstOrNull()?.maximo,
                    minimoObtenido = puntajes.minOfOrNull { it.obtenido },
                    maximoObtenido = puntajes.maxOfOrNull { it.obtenido }
                )
            }
            .sortedBy { it.nombre }
    }

    // ───────────── Estudiante ─────────────

    override suspend fun validarCodigo(codigo: String): ResultadoCodigo = try {
        val acceso = llamar { api.acceso(AccesoRequest(codigo)) }
        session.guardarTokenEstudiante(acceso.token, acceso.aplicacionId)
        actividadCache = null
        ResultadoCodigo.Valido(acceso.aplicacionId.aInt())
    } catch (e: ApiException) {
        when (e.codigo) {
            "CODIGO_INVALIDO" -> ResultadoCodigo.Invalido
            "CODIGO_VENCIDO" -> ResultadoCodigo.Vencido
            "CODIGO_USADO" -> ResultadoCodigo.Usado
            else -> ResultadoCodigo.Error(e.message)
        }
    }

    override suspend fun instrumentoAsignado(): Instrumento? {
        val actividad = actividadCache ?: llamar { api.actividad() }.also { actividadCache = it }
        return actividad.aInstrumento()
    }

    override fun respuestasGuardadas(): Map<Int, Int> =
        actividadCache?.preguntas
            ?.mapNotNull { p -> p.respuestaIndex?.let { p.id.aInt() to it } }
            ?.toMap()
            .orEmpty()

    override suspend fun comenzar() {
        actividadCache = llamar { api.iniciarActividad() }
    }

    override suspend fun guardarRespuesta(preguntaId: Int, opcionIndex: Int) {
        llamar { api.responder(RespuestaRequest(preguntaId.toLong(), opcionIndex)) }
        val actual = actividadCache ?: return
        val preguntas = actual.preguntas.map {
            if (it.id.aInt() == preguntaId) it.copy(respuestaIndex = opcionIndex) else it
        }
        actividadCache = actual.copy(
            preguntas = preguntas,
            respondidas = preguntas.count { it.respuestaIndex != null }
        )
    }

    override suspend fun finalizar() {
        llamar { api.finalizarActividad() }
        limpiarSesion()
    }

    override fun limpiarSesion() {
        session.limpiarEstudiante()
        actividadCache = null
    }

    // ───────────── Utilidad ─────────────

    private suspend fun <T> llamar(bloque: suspend () -> T): T =
        try {
            bloque()
        } catch (e: Throwable) {
            throw errorApi(e)
        }
}
