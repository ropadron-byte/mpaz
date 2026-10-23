package com.psicoevalua.mpaz.core

import at.favre.lib.crypto.bcrypt.BCrypt

/** Hash y verificación con BCrypt. Nunca se guarda ni se registra la contraseña en texto plano. */
class PasswordHasher {
    fun hash(plain: String): String = BCrypt.withDefaults().hashToString(10, plain.toCharArray())

    fun verify(plain: String, hash: String): Boolean =
        BCrypt.verifyer().verify(plain.toCharArray(), hash).verified
}
