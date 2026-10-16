package com.psicoevalua.mpaz.data.memory

/*
 * Implementación única de RepositorioPsicologo y RepositorioEstudiante.
 * Estado en MutableStateFlow (instrumentos, estudiantes, aplicaciones, auditoría); se inicializa con DatosSemilla.
 * Debe: generar el código con CodigoGenerator, aplicar expiración de 30 min y uso único,
 * cambiar estados automáticamente (PENDIENTE → EN_DESARROLLO → FINALIZADA → REVISADA, RF-16),
 * calcular el puntaje con PuntajeCalculator y registrar auditoría. Se reinicia al cerrar la app.
 */
