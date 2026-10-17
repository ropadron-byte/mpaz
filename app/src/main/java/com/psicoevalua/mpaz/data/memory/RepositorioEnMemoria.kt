package com.psicoevalua.mpaz.data.memory

import com.psicoevalua.mpaz.core.CodigoGenerator
import com.psicoevalua.mpaz.domain.PuntajeCalculator
import com.psicoevalua.mpaz.domain.model.Aplicacion
import com.psicoevalua.mpaz.domain.model.EstadoAplicacion
import com.psicoevalua.mpaz.domain.model.EstadoInstrumento
import com.psicoevalua.mpaz.domain.model.Estudiante
import com.psicoevalua.mpaz.domain.model.Instrumento
import com.psicoevalua.mpaz.domain.model.Observacion
import com.psicoevalua.mpaz.domain.model.RegistroAuditoria
import com.psicoevalua.mpaz.domain.model.Respuesta
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Repositorio único en memoria: implementa la vista del psicólogo y la del estudiante.
 * Se reinicia al cerrar la app (aplicaciones, códigos, respuestas, puntajes, observaciones y auditoría).
 *
 * Los cambios de estado son automáticos (RF-16):
 * PENDIENTE → EN_DESARROLLO (al comenzar) → FINALIZADA (al enviar) → REVISADA (psicólogo).
 */
class RepositorioEnMemoria(
    private val codigos: CodigoGenerator,
    private val puntajes: PuntajeCalculator,
    private val reloj: () -> Long = System::currentTimeMillis,
    semilla: DatosIniciales = DatosSemilla.generar(reloj()),
) : RepositorioPsicologo, RepositorioEstudiante {

    private val lock = Any()

    private val _instrumentos = MutableStateFlow(semilla.instrumentos)
    private val _estudiantes = MutableStateFlow(semilla.estudiantes)
    private val _aplicaciones = MutableStateFlow(semilla.aplicaciones)
    private val _auditoria = MutableStateFlow<List<RegistroAuditoria>>(emptyList())
    private var contador = semilla.aplicaciones.size

    override val instrumentos: StateFlow<List<Instrumento>> = _instrumentos.asStateFlow()
    override val estudiantes: StateFlow<List<Estudiante>> = _estudiantes.asStateFlow()
    override val aplicaciones: StateFlow<List<Aplicacion>> = _aplicaciones.asStateFlow()
    override val auditoria: StateFlow<List<RegistroAuditoria>> = _auditoria.asStateFlow()

    // ---------------------------------------------------------------- consultas

    override fun instrumento(id: String): Instrumento? = _instrumentos.value.firstOrNull { it.id == id }

    override fun estudiante(id: String): Estudiante? = _estudiantes.value.firstOrNull { it.id == id }

    override fun aplicacion(id: String): Aplicacion? = _aplicaciones.value.firstOrNull { it.id == id }

    override fun consultarInstrumento(usuario: String, id: String): Instrumento? {
        val instrumento = instrumento(id) ?: return null
        registrar(usuario, "Consultó instrumento ${instrumento.nombre}")
        return instrumento
    }

    // ------------------------------------------------------- vista del psicólogo

    override fun crearAplicacion(usuario: String, instrumentoId: String, estudianteId: String): Aplicacion? =
        synchronized(lock) {
            val instrumento = instrumento(instrumentoId) ?: return@synchronized null
            if (instrumento.estado != EstadoInstrumento.DISPONIBLE) return@synchronized null
            if (estudiante(estudianteId) == null) return@synchronized null

            val ahora = reloj()
            var codigo: String
            do {
                codigo = codigos.generar()
            } while (_aplicaciones.value.any { it.codigo == codigo })

            contador++
            val nueva = Aplicacion(
                id = "APL-%03d".format(contador),
                instrumentoId = instrumentoId,
                estudianteId = estudianteId,
                codigo = codigo,
                creadaEn = ahora,
                venceEn = ahora + DatosSemilla.VIGENCIA_CODIGO_MS,
                usado = false,
                estado = EstadoAplicacion.PENDIENTE,
            )
            _aplicaciones.update { it + nueva }
            registrar(usuario, "Generó código ${codigo.take(4)}… para $estudianteId")
            nueva
        }

    override fun consultarRevision(usuario: String, aplicacionId: String): Revision? {
        val app = aplicacion(aplicacionId) ?: return null
        if (!app.finalizada) return null
        val instrumento = instrumento(app.instrumentoId) ?: return null
        registrar(usuario, "Consultó respuestas ${app.estudianteId}")
        return Revision(
            aplicacion = app,
            instrumento = instrumento,
            estudiante = estudiante(app.estudianteId),
            puntaje = puntajes.calcular(instrumento, app.respuestas),
        )
    }

    override fun marcarRevisada(usuario: String, aplicacionId: String): Boolean = synchronized(lock) {
        val app = aplicacion(aplicacionId) ?: return@synchronized false
        if (app.estado != EstadoAplicacion.FINALIZADA) return@synchronized false
        actualizar(aplicacionId) { it.copy(estado = EstadoAplicacion.REVISADA) }
        registrar(usuario, "Marcó como revisada la aplicación de ${app.estudianteId}")
        true
    }

    override fun guardarObservacion(usuario: String, aplicacionId: String, texto: String): Boolean =
        synchronized(lock) {
            val limpio = texto.trim()
            if (limpio.isEmpty()) return@synchronized false
            val app = aplicacion(aplicacionId) ?: return@synchronized false
            if (!app.finalizada) return@synchronized false
            val observacion = Observacion(texto = limpio, fechaHora = reloj(), usuario = usuario)
            actualizar(aplicacionId) { it.copy(observaciones = it.observaciones + observacion) }
            registrar(usuario, "Guardó observación (${app.estudianteId})")
            true
        }

    override fun registrarAccion(usuario: String, accion: String) {
        registrar(usuario, accion)
    }

    // ------------------------------------------------------- vista del estudiante

    override fun validarCodigo(codigo: String): ResultadoCodigo {
        val normalizado = codigos.normalizar(codigo)
        val app = _aplicaciones.value.firstOrNull { it.codigo == normalizado }
            ?: return ResultadoCodigo.Invalido
        return when {
            app.usado || app.estado != EstadoAplicacion.PENDIENTE -> ResultadoCodigo.Usado
            reloj() > app.venceEn -> ResultadoCodigo.Vencido
            else -> {
                registrar(app.estudianteId, "Ingresó con su código")
                ResultadoCodigo.Ok(app.id)
            }
        }
    }

    override fun instrumentoAsignado(aplicacionId: String): InstrumentoAsignado? {
        val app = aplicacion(aplicacionId) ?: return null
        if (app.estado != EstadoAplicacion.PENDIENTE && app.estado != EstadoAplicacion.EN_DESARROLLO) return null
        val instrumento = instrumento(app.instrumentoId) ?: return null
        return InstrumentoAsignado(
            aplicacionId = app.id,
            nombre = instrumento.nombre,
            instrucciones = instrumento.instrucciones,
            minutos = instrumento.minutos,
            escala = instrumento.escala,
            preguntas = instrumento.preguntas,
            respuestasPrevias = app.respuestas.associate { it.preguntaId to it.opcionIndex },
        )
    }

    override fun iniciarAplicacion(aplicacionId: String): Boolean = synchronized(lock) {
        val app = aplicacion(aplicacionId) ?: return@synchronized false
        val ahora = reloj()
        if (app.usado || app.estado != EstadoAplicacion.PENDIENTE || ahora > app.venceEn) {
            return@synchronized false
        }
        actualizar(aplicacionId) {
            it.copy(usado = true, estado = EstadoAplicacion.EN_DESARROLLO, inicio = ahora)
        }
        registrar(app.estudianteId, "Comenzó la aplicación")
        true
    }

    override fun guardarRespuesta(aplicacionId: String, preguntaId: Int, opcionIndex: Int): Boolean =
        synchronized(lock) {
            val app = aplicacion(aplicacionId) ?: return@synchronized false
            if (app.estado != EstadoAplicacion.EN_DESARROLLO) return@synchronized false
            val instrumento = instrumento(app.instrumentoId) ?: return@synchronized false
            if (instrumento.preguntas.none { it.id == preguntaId }) return@synchronized false
            if (opcionIndex !in instrumento.escala.indices) return@synchronized false
            actualizar(aplicacionId) { actual ->
                actual.copy(
                    respuestas = actual.respuestas.filterNot { it.preguntaId == preguntaId } +
                        Respuesta(preguntaId, opcionIndex),
                )
            }
            true
        }

    override fun finalizar(aplicacionId: String): Boolean = synchronized(lock) {
        val app = aplicacion(aplicacionId) ?: return@synchronized false
        if (app.estado != EstadoAplicacion.EN_DESARROLLO) return@synchronized false
        val instrumento = instrumento(app.instrumentoId) ?: return@synchronized false
        val respondidas = app.respuestas.map { it.preguntaId }.toSet()
        if (instrumento.preguntas.any { it.id !in respondidas }) return@synchronized false
        actualizar(aplicacionId) { it.copy(estado = EstadoAplicacion.FINALIZADA, fin = reloj()) }
        registrar(app.estudianteId, "Finalizó la aplicación")
        true
    }

    // ------------------------------------------------------------------ privado

    private fun actualizar(id: String, cambio: (Aplicacion) -> Aplicacion) {
        _aplicaciones.update { lista -> lista.map { if (it.id == id) cambio(it) else it } }
    }

    private fun registrar(usuario: String, accion: String) {
        val linea = RegistroAuditoria(fechaHora = reloj(), usuario = usuario, accion = accion)
        _auditoria.update { listOf(linea) + it }
    }
}
