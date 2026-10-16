package com.psicoevalua.mpaz.data.session

/*
 * Sesión recordada con DataStore (RF-20, RF-21).
 * Guarda SOLO: id de usuario, rol y fecha de inicio. Nunca la contraseña.
 * Debe tener: suspend fun guardarSesion(id, rol), fun sesion(): Flow<Sesion?> (devuelve null si pasaron 8 h),
 * suspend fun cerrarSesion() (borra solo DataStore, no los datos en memoria).
 * El estudiante NO tiene sesión guardada.
 */
