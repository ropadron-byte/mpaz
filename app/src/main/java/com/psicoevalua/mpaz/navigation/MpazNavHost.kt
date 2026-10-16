package com.psicoevalua.mpaz.navigation

/*
 * NavHost de Compose con dos grafos: psicólogo y estudiante.
 * Pantalla de inicio: VerificacionSesion (sesión válida → Inicio; si no → Bienvenida).
 * Las rutas de resultados (Revision, Observacion, Historial, Auditoria) solo existen en el grafo del psicólogo:
 * el estudiante nunca debe poder llegar a ellas.
 */
