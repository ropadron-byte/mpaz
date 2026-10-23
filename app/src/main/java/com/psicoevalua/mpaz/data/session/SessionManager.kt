package com.psicoevalua.mpaz.data.session

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.psicoevalua.mpaz.domain.model.Rol
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "sesion")

data class Sesion(val usuarioId: Long, val rol: Rol, val inicio: Long)

/** Guarda SOLO id de usuario, rol y fecha de inicio. Nunca la contraseña. El estudiante no tiene sesión. */
class SessionManager(private val context: Context) {
    private val keyId = longPreferencesKey("usuario_id")
    private val keyRol = stringPreferencesKey("rol")
    private val keyInicio = longPreferencesKey("inicio")

    suspend fun guardarSesion(id: Long, rol: Rol) {
        context.dataStore.edit {
            it[keyId] = id
            it[keyRol] = rol.name
            it[keyInicio] = System.currentTimeMillis()
        }
    }

    /** Emite null si no hay sesión o si pasaron más de 8 horas. */
    fun sesion(): Flow<Sesion?> = context.dataStore.data.map { p ->
        val id = p[keyId]
        val rolTexto = p[keyRol]
        val inicio = p[keyInicio]
        if (id == null || rolTexto == null || inicio == null) return@map null
        val rol = runCatching { Rol.valueOf(rolTexto) }.getOrNull() ?: return@map null
        if (System.currentTimeMillis() - inicio > DURACION_MS) null else Sesion(id, rol, inicio)
    }

    /** Borra solo DataStore; no toca los datos en memoria. */
    suspend fun cerrarSesion() {
        context.dataStore.edit { it.clear() }
    }

    companion object {
        const val DURACION_MS = 8L * 60 * 60 * 1000 // 8 horas
    }
}
