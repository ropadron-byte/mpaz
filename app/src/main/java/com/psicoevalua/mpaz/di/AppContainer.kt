package com.psicoevalua.mpaz.di

import android.content.Context
import androidx.room.Room
import com.psicoevalua.mpaz.core.CodigoGenerator
import com.psicoevalua.mpaz.core.LimitadorIntentos
import com.psicoevalua.mpaz.core.PasswordHasher
import com.psicoevalua.mpaz.data.local.AppDatabase
import com.psicoevalua.mpaz.data.local.Usuario
import com.psicoevalua.mpaz.data.local.UsuarioDao
import com.psicoevalua.mpaz.data.memory.DatosSemilla
import com.psicoevalua.mpaz.data.memory.RepositorioEnMemoria
import com.psicoevalua.mpaz.data.memory.RepositorioEstudiante
import com.psicoevalua.mpaz.data.memory.RepositorioPsicologo
import com.psicoevalua.mpaz.data.session.SessionManager
import com.psicoevalua.mpaz.data.session.sesionDataStore
import com.psicoevalua.mpaz.domain.PuntajeCalculator
import com.psicoevalua.mpaz.domain.model.Rol
import com.psicoevalua.mpaz.domain.model.UsuarioActual
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

/**
 * Contenedor de dependencias (singleton), creado una sola vez por [com.psicoevalua.mpaz.MpazApplication].
 *
 * Un único repositorio en memoria se comparte entre psicólogo y estudiante, pero se entrega
 * con dos tipos distintos: así el estudiante nunca llega a las funciones de lectura de resultados.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // --- Persistente: único Room (usuarios) + DataStore (sesión)
    private val database: AppDatabase =
        Room.databaseBuilder(appContext, AppDatabase::class.java, "mpaz.db").build()
    val usuarioDao: UsuarioDao = database.usuarioDao()
    val sessionManager = SessionManager(appContext.sesionDataStore)

    // --- Reglas y utilidades
    val passwordHasher = PasswordHasher()
    val codigoGenerator = CodigoGenerator()
    val puntajeCalculator = PuntajeCalculator()
    val limitadorLogin = LimitadorIntentos()

    // --- Repositorio en memoria, expuesto con dos interfaces distintas
    private val repositorio = RepositorioEnMemoria(codigoGenerator, puntajeCalculator)
    val repoPsicologo: RepositorioPsicologo = repositorio
    val repoEstudiante: RepositorioEstudiante = repositorio

    /** Psicólogo con sesión activa. Es null mientras nadie haya iniciado sesión. */
    val usuarioActual = MutableStateFlow<UsuarioActual?>(null)

    /** Nombre de usuario para la auditoría y las observaciones. */
    val nombreUsuarioActual: String
        get() = usuarioActual.value?.nombreUsuario ?: "desconocido"

    /** Termina cuando la cuenta demo ya está sembrada en Room; el login debe esperarla. */
    val inicializacion: Job = scope.launch { sembrarCuentaDemo() }

    private suspend fun sembrarCuentaDemo() {
        if (usuarioDao.contar() == 0) {
            usuarioDao.insertar(
                Usuario(
                    nombreUsuario = DatosSemilla.DEMO_USUARIO,
                    nombreVisible = DatosSemilla.DEMO_NOMBRE_VISIBLE,
                    hashContrasena = passwordHasher.hash(DatosSemilla.DEMO_CONTRASENA),
                    rol = Rol.PSICOLOGO.name,
                ),
            )
        }
    }
}
