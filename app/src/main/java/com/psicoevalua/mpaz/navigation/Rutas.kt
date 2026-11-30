package com.psicoevalua.mpaz.navigation

/** Nombres de ruta, iguales a las pantallas del documento. */
object Rutas {
    // Comunes
    const val BIENVENIDA = "Bienvenida"
    const val VERIFICACION_SESION = "VerificacionSesion"

    // Psicólogo
    const val LOGIN = "Login"
    const val INICIO = "Inicio"
    const val CATALOGO = "Catalogo"
    const val DETALLE = "Detalle/{id}"
    const val NUEVA_APLICACION = "NuevaAplicacion?instrumentoId={instrumentoId}"
    const val CODIGO = "Codigo/{id}"
    const val MONITOR = "Monitor"
    const val REVISION = "Revision/{id}"
    const val OBSERVACION = "Observacion/{id}"
    const val HISTORIAL = "Historial"
    const val AUDITORIA = "Auditoria"

    const val RESUMEN = "Resumen"

    const val PERFIL_PSICOLOGO = "PerfilPsicologo"

    const val FORMULARIO_INSTRUMENTO = "FormularioInstrumento?instrumentoId={instrumentoId}"

    // Estudiante
    const val INGRESO_CODIGO = "IngresoCodigo"
    const val INSTRUCCIONES = "Instrucciones/{id}"
    const val PREGUNTA = "Pregunta/{id}" // el número de pregunta se maneja dentro de la pantalla
    const val FINALIZACION = "Finalizacion"

    fun detalle(id: Int) = "Detalle/$id"
    fun nuevaAplicacion(instrumentoId: Int? = null) =
        if (instrumentoId == null) "NuevaAplicacion" else "NuevaAplicacion?instrumentoId=$instrumentoId"

    fun formularioInstrumento(instrumentoId: Int? = null) =
        if (instrumentoId == null) "FormularioInstrumento" else "FormularioInstrumento?instrumentoId=$instrumentoId"

    fun codigo(id: Int) = "Codigo/$id"
    fun revision(id: Int) = "Revision/$id"
    fun observacion(id: Int) = "Observacion/$id"
    fun instrucciones(id: Int) = "Instrucciones/$id"
    fun pregunta(id: Int) = "Pregunta/$id"
}
