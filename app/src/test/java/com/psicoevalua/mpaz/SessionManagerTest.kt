package com.psicoevalua.mpaz

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.psicoevalua.mpaz.data.session.SessionManager
import com.psicoevalua.mpaz.domain.model.Rol
import java.io.File
import java.nio.file.Files
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class SessionManagerTest {

    private fun conSesion(bloque: suspend (SessionManager, () -> Unit) -> Unit) = runBlocking {
        val scope = CoroutineScope(Dispatchers.IO + Job())
        val carpeta = Files.createTempDirectory("mpaz-sesion").toFile()
        val store = PreferenceDataStoreFactory.create(scope = scope) { File(carpeta, "sesion.preferences_pb") }
        var ahora = 1_000_000L
        val manager = SessionManager(store) { ahora }
        try {
            bloque(manager) { ahora += SessionManager.DURACION_MS + 1 }
        } finally {
            scope.cancel()
            carpeta.deleteRecursively()
        }
    }

    @Test
    fun guarda_y_recupera_solo_id_rol_e_inicio() = conSesion { manager, _ ->
        assertNull(manager.sesionActual())
        manager.guardarSesion(7L, Rol.PSICOLOGO)
        val sesion = manager.sesionActual()
        assertNotNull(sesion)
        assertEquals(7L, sesion!!.usuarioId)
        assertEquals(Rol.PSICOLOGO, sesion.rol)
    }

    @Test
    fun la_sesion_caduca_pasadas_8_horas() = conSesion { manager, avanzarReloj ->
        manager.guardarSesion(1L, Rol.PSICOLOGO)
        assertNotNull(manager.sesionActual())
        avanzarReloj()
        assertNull(manager.sesionActual())
    }

    @Test
    fun cerrar_sesion_la_borra() = conSesion { manager, _ ->
        manager.guardarSesion(1L, Rol.PSICOLOGO)
        manager.cerrarSesion()
        assertNull(manager.sesionActual())
    }
}
