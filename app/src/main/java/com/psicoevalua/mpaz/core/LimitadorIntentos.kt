package com.psicoevalua.mpaz.core

/**
 * Bloqueo temporal tras varios intentos de login fallidos (pantalla 02: «Tras 3 intentos fallidos, bloqueo temporal»).
 * Vive en AppContainer para que salir y volver a entrar a la pantalla no reinicie el contador.
 */
class LimitadorIntentos(
    private val maxIntentos: Int = 3,
    private val bloqueoMs: Long = 30_000L,
    private val reloj: () -> Long = System::currentTimeMillis,
) {
    private var fallos = 0
    private var bloqueadoHasta = 0L

    /** Segundos que faltan para poder intentar de nuevo; 0 si no hay bloqueo. */
    @Synchronized
    fun segundosDeBloqueo(): Int {
        val restante = bloqueadoHasta - reloj()
        return if (restante > 0) ((restante + 999) / 1000).toInt() else 0
    }

    @Synchronized
    fun registrarFallo() {
        fallos++
        if (fallos >= maxIntentos) {
            bloqueadoHasta = reloj() + bloqueoMs
            fallos = 0
        }
    }

    @Synchronized
    fun registrarExito() {
        fallos = 0
        bloqueadoHasta = 0L
    }

    @Synchronized
    fun intentosRestantes(): Int = maxIntentos - fallos
}
