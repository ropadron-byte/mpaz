package com.psicoevalua.mpaz.ui.psicologo.login

/*
 * Valida contra UsuarioDao + PasswordHasher (RF-19). Cuenta los intentos fallidos y aplica bloqueo temporal.
 * Si «Mantener sesión» está marcada, guarda la sesión en SessionManager (RF-20).
 */
