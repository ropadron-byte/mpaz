package com.psicoevalua.mpaz.navigation

/**
 * Nombres de ruta, iguales a las pantallas del documento de requisitos.
 * Las rutas de resultados (Revision, Observacion, Historial, Auditoria) solo existen para el psicólogo.
 */
object Rutas {
    const val ARG_ID = "id"
    const val ARG_INSTRUMENTO = "instrumentoId"

    // Comunes
    const val Verificacion = "verificacion"
    const val Bienvenida = "bienvenida"

    // Psicólogo
    const val Login = "login"
    const val Inicio = "inicio"
    const val Catalogo = "catalogo"
    const val Detalle = "detalle/{$ARG_ID}"
    const val NuevaAplicacion = "nueva_aplicacion?$ARG_INSTRUMENTO={$ARG_INSTRUMENTO}"
    const val Codigo = "codigo/{$ARG_ID}"
    const val Monitor = "monitor"
    const val Revision = "revision/{$ARG_ID}"
    const val Observacion = "observacion/{$ARG_ID}"
    const val Historial = "historial"
    const val Auditoria = "auditoria"

    // Estudiante
    const val IngresoCodigo = "ingreso"
    const val Instrucciones = "instrucciones/{$ARG_ID}"
    const val Preguntas = "preguntas/{$ARG_ID}"
    const val Finalizacion = "finalizacion"

    fun detalle(id: String) = "detalle/$id"

    fun nuevaAplicacion(instrumentoId: String? = null) =
        if (instrumentoId == null) "nueva_aplicacion" else "nueva_aplicacion?$ARG_INSTRUMENTO=$instrumentoId"

    fun codigo(id: String) = "codigo/$id"
    fun revision(id: String) = "revision/$id"
    fun observacion(id: String) = "observacion/$id"
    fun instrucciones(id: String) = "instrucciones/$id"
    fun preguntas(id: String) = "preguntas/$id"
}
