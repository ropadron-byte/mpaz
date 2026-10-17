package com.psicoevalua.mpaz.domain.model

/**
 * Perfil de quien usa la app.
 * Se guarda en DataStore (SessionManager) y en la tabla de usuarios (como texto).
 */
enum class Rol { PSICOLOGO, ESTUDIANTE }

/**
 * Datos mínimos del psicólogo con sesión activa. Nunca incluye la contraseña ni su hash.
 * Vive en memoria (AppContainer.usuarioActual).
 */
data class UsuarioActual(
    val id: Long,
    val nombreUsuario: String,
    val nombreVisible: String,
)
