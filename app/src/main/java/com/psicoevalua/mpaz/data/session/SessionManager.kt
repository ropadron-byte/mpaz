package com.psicoevalua.mpaz.data.session

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.psicoevalua.mpaz.domain.model.Rol
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** DataStore de la sesión recordada. Se crea una sola vez por proceso. */
val Context.sesionDataStore: DataStore<Preferences> by preferencesDataStore(name = "sesion")

/** Sesión guardada: solo id, rol y fecha de inicio (nunca la contraseña). */
data class Sesion(
    val usuarioId: Long,
    val rol: Rol,
    val inicioMillis: Long,
)

/**
 * Sesión recordada con DataStore (RF-20, RF-21).
 * La sesión caduca a las 8 horas. El estudiante no tiene sesión guardada.
 */
class SessionManager(
    private val store: DataStore<Preferences>,
    private val reloj: () -> Long = System::currentTimeMillis,
) {

    suspend fun guardarSesion(usuarioId: Long, rol: Rol) {
        store.edit { prefs ->
            prefs[CLAVE_ID] = usuarioId
            prefs[CLAVE_ROL] = rol.name
            prefs[CLAVE_INICIO] = reloj()
        }
    }

    /** Emite la sesión vigente, o null si no hay sesión o ya caducó. */
    fun sesion(): Flow<Sesion?> = store.data.map { prefs ->
        val id = prefs[CLAVE_ID]
        val rol = prefs[CLAVE_ROL]?.let { r -> runCatching { Rol.valueOf(r) }.getOrNull() }
        val inicio = prefs[CLAVE_INICIO]
        if (id == null || rol == null || inicio == null) {
            null
        } else if (reloj() - inicio > DURACION_MS) {
            null
        } else {
            Sesion(id, rol, inicio)
        }
    }

    suspend fun sesionActual(): Sesion? = sesion().first()

    /** Borra solo la sesión guardada; los datos en memoria no se tocan. */
    suspend fun cerrarSesion() {
        store.edit { it.clear() }
    }

    companion object {
        /** 8 horas. */
        const val DURACION_MS = 8L * 60 * 60 * 1000
        private val CLAVE_ID = longPreferencesKey("usuario_id")
        private val CLAVE_ROL = stringPreferencesKey("rol")
        private val CLAVE_INICIO = longPreferencesKey("inicio")
    }
}
