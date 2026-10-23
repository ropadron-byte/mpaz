package com.psicoevalua.mpaz.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** ÚNICA @Entity del proyecto (tabla "usuarios"). Nunca guarda la contraseña en texto plano. */
@Entity(tableName = "usuarios", indices = [Index(value = ["nombreUsuario"], unique = true)])
data class Usuario(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombreUsuario: String,
    val nombreVisible: String,
    val hashContrasena: String,
    val rol: String // Rol.name
)
