package com.psicoevalua.mpaz.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.psicoevalua.mpaz.domain.model.Rol

/**
 * ÚNICA entidad de Room (tabla "usuarios") (RF-19).
 * Guarda el hash BCrypt de la contraseña, nunca el texto plano.
 * El rol se guarda como texto (nombre del enum [Rol]).
 */
@Entity(
    tableName = "usuarios",
    indices = [Index(value = ["nombreUsuario"], unique = true)],
)
data class Usuario(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombreUsuario: String,
    val nombreVisible: String,
    val hashContrasena: String,
    val rol: String,
) {
    fun rolEnum(): Rol = runCatching { Rol.valueOf(rol) }.getOrDefault(Rol.PSICOLOGO)
}
