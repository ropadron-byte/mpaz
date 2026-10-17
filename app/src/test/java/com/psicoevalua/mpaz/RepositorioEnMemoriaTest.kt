package com.psicoevalua.mpaz

import com.psicoevalua.mpaz.core.CodigoGenerator
import com.psicoevalua.mpaz.data.memory.DatosSemilla
import com.psicoevalua.mpaz.data.memory.RepositorioEnMemoria
import com.psicoevalua.mpaz.data.memory.ResultadoCodigo
import com.psicoevalua.mpaz.domain.PuntajeCalculator
import com.psicoevalua.mpaz.domain.model.EstadoAplicacion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RepositorioEnMemoriaTest {

    private var ahora = 1_000_000_000L
    private val repo = RepositorioEnMemoria(CodigoGenerator(), PuntajeCalculator(), { ahora })
    private val psicologo = "psic.demo"

    @Test
    fun la_semilla_carga_datos_de_ejemplo() {
        val apps = repo.aplicaciones.value
        assertEquals(2, apps.count { it.estado == EstadoAplicacion.PENDIENTE })
        assertEquals(1, apps.count { it.estado == EstadoAplicacion.EN_DESARROLLO })
        assertEquals(3, apps.count { it.finalizada })
        assertTrue(repo.auditoria.value.isEmpty())
    }

    @Test
    fun solo_se_crean_aplicaciones_de_instrumentos_disponibles() {
        assertNull(repo.crearAplicacion(psicologo, DatosSemilla.ID_PRUEBA_X, "EST-001"))
        assertNull(repo.crearAplicacion(psicologo, DatosSemilla.ID_ESCALA_B, "EST-001"))
        assertNull(repo.crearAplicacion(psicologo, DatosSemilla.ID_HABITOS, "EST-999"))
        assertNotNull(repo.crearAplicacion(psicologo, DatosSemilla.ID_HABITOS, "EST-001"))
    }

    @Test
    fun el_codigo_se_valida_se_consume_y_vence() {
        val nueva = repo.crearAplicacion(psicologo, DatosSemilla.ID_HABITOS, "EST-001")!!
        assertEquals(ResultadoCodigo.Invalido, repo.validarCodigo("ZZZZ-ZZZZ"))
        assertEquals(ResultadoCodigo.Ok(nueva.id), repo.validarCodigo(nueva.codigo.lowercase()))

        assertTrue(repo.iniciarAplicacion(nueva.id))
        assertFalse(repo.iniciarAplicacion(nueva.id))
        assertEquals(ResultadoCodigo.Usado, repo.validarCodigo(nueva.codigo))

        val otra = repo.crearAplicacion(psicologo, DatosSemilla.ID_ESCALA_A, "EST-002")!!
        ahora += DatosSemilla.VIGENCIA_CODIGO_MS + 1
        assertEquals(ResultadoCodigo.Vencido, repo.validarCodigo(otra.codigo))
        assertFalse(repo.iniciarAplicacion(otra.id))
    }

    @Test
    fun flujo_completo_con_cambios_automaticos_de_estado() {
        val nueva = repo.crearAplicacion(psicologo, DatosSemilla.ID_HABITOS, "EST-001")!!
        assertEquals(EstadoAplicacion.PENDIENTE, repo.aplicacion(nueva.id)!!.estado)

        assertTrue(repo.iniciarAplicacion(nueva.id))
        assertEquals(EstadoAplicacion.EN_DESARROLLO, repo.aplicacion(nueva.id)!!.estado)

        val preguntas = repo.instrumento(DatosSemilla.ID_HABITOS)!!.preguntas
        preguntas.dropLast(1).forEach { assertTrue(repo.guardarRespuesta(nueva.id, it.id, 1)) }
        assertFalse("no debe finalizar incompleta", repo.finalizar(nueva.id))
        assertFalse("opción fuera de rango", repo.guardarRespuesta(nueva.id, preguntas.last().id, 9))

        assertTrue(repo.guardarRespuesta(nueva.id, preguntas.last().id, 2))
        assertTrue(repo.finalizar(nueva.id))
        assertEquals(EstadoAplicacion.FINALIZADA, repo.aplicacion(nueva.id)!!.estado)

        // El estudiante ya no puede ver ni cambiar nada.
        assertNull(repo.instrumentoAsignado(nueva.id))
        assertFalse(repo.guardarRespuesta(nueva.id, 1, 0))

        assertTrue(repo.marcarRevisada(psicologo, nueva.id))
        assertEquals(EstadoAplicacion.REVISADA, repo.aplicacion(nueva.id)!!.estado)
        assertFalse(repo.marcarRevisada(psicologo, nueva.id))
    }

    @Test
    fun la_revision_solo_existe_si_finalizo_y_el_puntaje_depende_del_instrumento() {
        val pendiente = repo.crearAplicacion(psicologo, DatosSemilla.ID_HABITOS, "EST-001")!!
        assertNull(repo.consultarRevision(psicologo, pendiente.id))

        val conPuntaje = repo.consultarRevision(psicologo, "APL-006")!!   // Hábitos, finalizada
        assertNotNull(conPuntaje.puntaje)
        val sinPuntaje = repo.consultarRevision(psicologo, "APL-002")!!   // Escala A, no permite puntaje
        assertNull(sinPuntaje.puntaje)
    }

    @Test
    fun las_observaciones_vacias_se_rechazan_y_las_validas_se_guardan_con_usuario() {
        assertFalse(repo.guardarObservacion(psicologo, "APL-002", "   "))
        assertTrue(repo.guardarObservacion(psicologo, "APL-002", "  Nota de prueba  "))
        val obs = repo.aplicacion("APL-002")!!.observaciones.last()
        assertEquals("Nota de prueba", obs.texto)
        assertEquals(psicologo, obs.usuario)
        // No se puede observar una aplicación que aún no finaliza.
        assertFalse(repo.guardarObservacion(psicologo, "APL-001", "no debería"))
    }

    @Test
    fun cada_consulta_y_modificacion_queda_en_la_auditoria_mas_reciente_primero() {
        repo.consultarInstrumento(psicologo, DatosSemilla.ID_HABITOS)
        ahora += 1000
        repo.consultarRevision(psicologo, "APL-002")
        val registros = repo.auditoria.value
        assertEquals(2, registros.size)
        assertTrue(registros.first().fechaHora > registros.last().fechaHora)
        assertTrue(registros.first().accion.contains("EST-002"))
    }
}
