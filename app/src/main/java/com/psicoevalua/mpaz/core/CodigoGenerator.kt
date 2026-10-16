package com.psicoevalua.mpaz.core

/*
 * Genera el código temporal de acceso (RF-05) con SecureRandom.
 * Formato XXXX-XXXX (ej. K7M2-9QX4), sin caracteres ambiguos (0/O, 1/I).
 * Debe tener: fun generar(): String  y  fun normalizar(input: String): String (mayúsculas, guion opcional).
 * La expiración (30 min) y el uso único los controla el repositorio, no esta clase.
 */
