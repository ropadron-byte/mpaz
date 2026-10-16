package com.psicoevalua.mpaz.di

/*
 * Contenedor de dependencias (singleton) creado por MpazApplication.
 * Debe construir y exponer: AppDatabase (Room), UsuarioDao, SessionManager (DataStore),
 * PasswordHasher, CodigoGenerator, PuntajeCalculator y UN SOLO RepositorioEnMemoria.
 * Debe exponer el repositorio como RepositorioPsicologo y como RepositorioEstudiante (misma instancia).
 * Al crearse, sembrar el usuario psicólogo en Room una única vez (RF-18, RF-19).
 */
