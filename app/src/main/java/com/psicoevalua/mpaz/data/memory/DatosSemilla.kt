package com.psicoevalua.mpaz.data.memory

import com.psicoevalua.mpaz.core.CodigoGenerator
import com.psicoevalua.mpaz.domain.model.*

/** Datos 100 % ficticios que se cargan en memoria cada vez que inicia la app (RF-18). */
object DatosSemilla {
    // Cuenta del psicólogo demo (se inserta en Room solo la primera vez)
    const val USUARIO_DEMO = "psic.demo"
    const val CLAVE_DEMO = "demo1234"
    const val NOMBRE_DEMO = "Psic. Demo"

    private val frecuencia = listOf("Nunca", "A veces", "Casi siempre", "Siempre")
    private val reglaSuma = ReglaPuntaje(
        descripcion = "Regla simulada: cada opción suma de 1 a 4 puntos y se suman todos los ítems.",
        puntosPorOpcion = listOf(1, 2, 3, 4)
    )

    private fun preguntas(vararg textos: String): List<Pregunta> =
        textos.mapIndexed { i, t -> Pregunta(id = i + 1, texto = t, opciones = frecuencia) }

    val instrumentos: List<Instrumento> = listOf(
        Instrumento(
            id = 1,
            nombre = "Hábitos de estudio (ficticio)",
            tipo = "Cuestionario educativo",
            nivelEdad = "5.º a 8.º básico",
            minutos = 10,
            escalaTexto = "Nunca … Siempre (4 niveles)",
            estado = EstadoInstrumento.DISPONIBLE,
            instrucciones = "Lee cada frase y elige la opción que mejor te describa. No hay respuestas buenas ni malas.",
            regla = reglaSuma,
            permitePuntaje = true,
            preguntas = preguntas(
                "Reviso mis tareas antes de entregarlas.",
                "Estudio en un lugar tranquilo.",
                "Repaso mis apuntes antes de una prueba.",
                "Organizo mi tiempo para estudiar.",
                "Pido ayuda cuando no entiendo algo.",
                "Empiezo mis tareas con tiempo.",
                "Mantengo ordenados mis útiles y cuadernos.",
                "Me concentro durante la clase.",
                "Hago un resumen de lo que aprendo.",
                "Dejo el celular lejos cuando estudio.",
                "Anoto las fechas de mis pruebas.",
                "Repaso lo aprendido al terminar de estudiar."
            )
        ),
        Instrumento(
            id = 2,
            nombre = "Escala simulada A",
            tipo = "Escala psicométrica (simulada)",
            nivelEdad = "3.º a 6.º básico",
            minutos = 6,
            escalaTexto = "Nunca … Siempre (4 niveles)",
            estado = EstadoInstrumento.DISPONIBLE,
            instrucciones = "Marca qué tan seguido te pasa cada frase. Esta escala es inventada para probar la app.",
            regla = reglaSuma,
            permitePuntaje = true,
            preguntas = preguntas(
                "Me gusta participar en clases.",
                "Trabajo bien con mis compañeros.",
                "Me siento a gusto en mi sala.",
                "Cuando algo me cuesta, sigo intentando.",
                "Escucho con atención a mi profesor o profesora.",
                "Termino lo que empiezo.",
                "Me gusta aprender cosas nuevas.",
                "Respeto los turnos para hablar."
            )
        ),
        Instrumento(
            id = 3,
            nombre = "Prueba estandarizada X",
            tipo = "Prueba psicométrica (estructura simulada)",
            nivelEdad = "Referencial",
            minutos = 15,
            escalaTexto = "Sin contenido protegido",
            estado = EstadoInstrumento.PENDIENTE_AUTORIZACION,
            instrucciones = "Estructura simulada. Requiere autorización institucional y licencia para usarse.",
            regla = null,
            permitePuntaje = false,
            preguntas = emptyList()
        ),
        Instrumento(
            id = 4,
            nombre = "Escala simulada B",
            tipo = "Escala psicométrica (simulada)",
            nivelEdad = "Referencial",
            minutos = 8,
            escalaTexto = "No disponible",
            estado = EstadoInstrumento.NO_DISPONIBLE,
            instrucciones = "Instrumento no disponible por el momento.",
            regla = null,
            permitePuntaje = false,
            preguntas = emptyList()
        )
    )

    val estudiantes: List<Estudiante> = listOf(
        Estudiante("EST-001", "5.º B"),
        Estudiante("EST-002", "7.º A"),
        Estudiante("EST-003", "6.º A"),
        Estudiante("EST-004", "8.º B")
    )

    /** Aplicaciones de ejemplo en distintos estados. */
    fun aplicaciones(codigos: CodigoGenerator): List<Aplicacion> {
        val ahora = System.currentTimeMillis()
        val min = 60_000L
        val habitos = instrumentos.first { it.id == 1 }

        fun respuestas(hasta: Int = habitos.preguntas.size) =
            habitos.preguntas.take(hasta).map { Respuesta(it.id, (it.id * 7 + 1) % it.opciones.size) }

        return listOf(
            Aplicacion(
                id = 1, instrumentoId = 1, estudianteId = "EST-001", codigo = codigos.generar(),
                creadaEn = ahora - 20 * min, venceEn = ahora + 30 * min, usado = true,
                estado = EstadoAplicacion.EN_DESARROLLO, inicio = ahora - 10 * min,
                respuestas = respuestas(8)
            ),
            Aplicacion(
                id = 2, instrumentoId = 1, estudianteId = "EST-002", codigo = codigos.generar(),
                creadaEn = ahora - 60 * min, venceEn = ahora + 30 * min, usado = true,
                estado = EstadoAplicacion.FINALIZADA, inicio = ahora - 50 * min, fin = ahora - 38 * min,
                respuestas = respuestas()
            ),
            Aplicacion(
                id = 3, instrumentoId = 1, estudianteId = "EST-003", codigo = codigos.generar(),
                creadaEn = ahora - 90 * min, venceEn = ahora + 30 * min, usado = true,
                estado = EstadoAplicacion.REVISADA, inicio = ahora - 80 * min, fin = ahora - 68 * min,
                respuestas = respuestas(),
                observaciones = listOf(Observacion("Observación de prueba (ficticia).", "21-10-2026", "10:15", USUARIO_DEMO))
            ),
            Aplicacion(
                id = 4, instrumentoId = 2, estudianteId = "EST-004", codigo = codigos.generar(),
                creadaEn = ahora - 5 * min, venceEn = ahora + 30 * min
            )
        )
    }
}
