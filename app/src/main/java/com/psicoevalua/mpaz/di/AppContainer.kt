package com.psicoevalua.mpaz.di

import android.content.Context
import com.psicoevalua.mpaz.core.CodigoGenerator
import com.psicoevalua.mpaz.core.PasswordHasher
import com.psicoevalua.mpaz.data.local.AppDatabase
import com.psicoevalua.mpaz.data.local.Usuario
import com.psicoevalua.mpaz.data.local.UsuarioDao
import com.psicoevalua.mpaz.data.memory.DatosSemilla
import com.psicoevalua.mpaz.data.memory.RepositorioEnMemoria
import com.psicoevalua.mpaz.data.memory.RepositorioEstudiante
import com.psicoevalua.mpaz.data.memory.RepositorioPsicologo
import com.psicoevalua.mpaz.data.session.SessionManager
import com.psicoevalua.mpaz.domain.PuntajeCalculator
import com.psicoevalua.mpaz.domain.model.Rol
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Singleton creado por MpazApplication. UN SOLO repositorio en memoria, expuesto con dos interfaces. */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val baseDatos: AppDatabase = AppDatabase.obtener(appContext)
    val usuarioDao: UsuarioDao = baseDatos.usuarioDao()
    val sessionManager = SessionManager(appContext)
    val passwordHasher = PasswordHasher()
    val codigoGenerator = CodigoGenerator()
    val puntajeCalculator = PuntajeCalculator()

    private val repositorio = RepositorioEnMemoria(puntajeCalculator, codigoGenerator)
    val repositorioPsicologo: RepositorioPsicologo = repositorio
    val repositorioEstudiante: RepositorioEstudiante = repositorio

    private val mutex = Mutex()

    init {
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch { asegurarSemilla() }
    }

    /** Siembra el psicólogo demo en Room una única vez (RF-18, RF-19). Se puede llamar muchas veces. */
    suspend fun asegurarSemilla() = mutex.withLock {
        if (usuarioDao.contar() == 0) {
            val hash = withContext(Dispatchers.Default) { passwordHasher.hash(DatosSemilla.CLAVE_DEMO) }
            usuarioDao.insertar(
                Usuario(
                    nombreUsuario = DatosSemilla.USUARIO_DEMO,
                    nombreVisible = DatosSemilla.NOMBRE_DEMO,
                    hashContrasena = hash,
                    rol = Rol.PSICOLOGO.name
                )
            )
        }
    }
}
