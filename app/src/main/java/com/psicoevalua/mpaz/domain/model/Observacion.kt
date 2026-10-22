package com.psicoevalua.mpaz.domain.model

/** Observación profesional ficticia; sin diagnósticos ni recomendaciones clínicas. */
data class Observacion(val texto: String, val fecha: String, val hora: String, val usuario: String)
