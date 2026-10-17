package com.psicoevalua.mpaz.core

import at.favre.lib.crypto.bcrypt.BCrypt

/**
 * Hash y verificación de contraseñas con BCrypt (RF-19).
 * La contraseña nunca se guarda ni se registra en texto plano.
 */
class PasswordHasher(private val costo: Int = 10) {

    fun hash(plain: String): String = BCrypt.withDefaults().hashToString(costo, plain.toCharArray())

    fun verify(plain: String, hash: String): Boolean =
        BCrypt.verifyer().verify(plain.toCharArray(), hash).verified
}
