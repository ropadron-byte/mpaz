package com.psicoevalua.mpaz.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

/** Base de datos de Room. Solo persiste la tabla de usuarios; todo lo demás vive en memoria. */
@Database(entities = [Usuario::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao
}
