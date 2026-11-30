package com.psicoevalua.mpaz.data.session

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.psicoevalua.mpaz.domain.model.Rol
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "sesion")

data class Sesion(
    val usuarioId: Long,
    val rol: Rol,
    val inicio: Long,
    val expiraEn: Long,
    val nombreUsuario: String,
    val nombreVisible: String,
    val token: String
)

/**
 * Guarda la sesión del psicólogo (token JWT + datos mínimos) y el token temporal del estudiante.
 *
 * El token vive en memoria para que el interceptor lo use en cada petición. Solo se persiste en
 * DataStore cuando el psicólogo marca «Mantener sesión iniciada»; el token del estudiante nunca
 * se guarda en disco.
 */
class SessionManager(private val context: Context) {

    @Volatile
    var tokenPsicologo: String? = null
        private set

    @Volatile
    var tokenEstudiante: String? = null
        private set

    @Volatile
    var aplicacionEstudianteId: Long? = null
        private set

    /** Sesión vigente en memoria, para que el perfil muestre horarios aunque no se persista. */
    private val _sesionActual = MutableStateFlow<Sesion?>(null)
    val sesionActual: StateFlow<Sesion?> = _sesionActual.asStateFlow()

    private val keyToken = stringPreferencesKey("token")
    private val keyId = longPreferencesKey("usuario_id")
    private val keyRol = stringPreferencesKey("rol")
    private val keyInicio = longPreferencesKey("inicio")
    private val keyExpira = longPreferencesKey("expira_en")
    private val keyNombreUsuario = stringPreferencesKey("nombre_usuario")
    private val keyNombreVisible = stringPreferencesKey("nombre_visible")
    private val keyMantener = booleanPreferencesKey("mantener")

    suspend fun guardarSesion(
        token: String,
        usuarioId: Long,
        rol: Rol,
        nombreUsuario: String,
        nombreVisible: String,
        inicio: Long,
        expiraEn: Long,
        mantener: Boolean
    ) {
        tokenPsicologo = token
        _sesionActual.value = Sesion(
            usuarioId = usuarioId,
            rol = rol,
            inicio = inicio,
            expiraEn = expiraEn,
            nombreUsuario = nombreUsuario,
            nombreVisible = nombreVisible,
            token = token
        )
        if (!mantener) {
            context.dataStore.edit { it.clear() }
            return
        }
        context.dataStore.edit {
            it[keyToken] = token
            it[keyId] = usuarioId
            it[keyRol] = rol.name
            it[keyInicio] = inicio
            it[keyExpira] = expiraEn
            it[keyNombreUsuario] = nombreUsuario
            it[keyNombreVisible] = nombreVisible
            it[keyMantener] = true
        }
    }

    /** Emite null si no hay sesión recordada, si no se pidió mantenerla o si ya venció. */
    fun sesion(): Flow<Sesion?> = context.dataStore.data.map { p ->
        if (p[keyMantener] != true) return@map null
        val token = p[keyToken] ?: return@map null
        val id = p[keyId] ?: return@map null
        val rolTexto = p[keyRol] ?: return@map null
        val inicio = p[keyInicio] ?: return@map null
        val expiraEn = p[keyExpira] ?: return@map null
        val rol = runCatching { Rol.valueOf(rolTexto) }.getOrNull() ?: return@map null
        if (System.currentTimeMillis() >= expiraEn) return@map null
        Sesion(
            usuarioId = id,
            rol = rol,
            inicio = inicio,
            expiraEn = expiraEn,
            nombreUsuario = p[keyNombreUsuario].orEmpty(),
            nombreVisible = p[keyNombreVisible].orEmpty(),
            token = token
        )
    }

    /** Recupera el token persistido en memoria para que el interceptor lo use. */
    fun activarSesionRecordada(sesion: Sesion) {
        tokenPsicologo = sesion.token
        _sesionActual.value = sesion
    }

    fun guardarTokenEstudiante(token: String, aplicacionId: Long) {
        tokenEstudiante = token
        aplicacionEstudianteId = aplicacionId
    }

    fun limpiarEstudiante() {
        tokenEstudiante = null
        aplicacionEstudianteId = null
    }

    suspend fun cerrarSesion() {
        tokenPsicologo = null
        _sesionActual.value = null
        context.dataStore.edit { it.clear() }
    }

    /** Token que corresponde al endpoint: el del alumno para /estudiante, el del psicólogo para el resto. */
    fun tokenParaRuta(ruta: String): String? =
        if (ruta.startsWith("/api/v1/estudiante")) tokenEstudiante else tokenPsicologo

    companion object {
        const val DURACION_MS = 8L * 60 * 60 * 1000 // 8 horas (informativo)
    }
}
