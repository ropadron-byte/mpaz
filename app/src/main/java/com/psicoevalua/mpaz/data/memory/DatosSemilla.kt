package com.psicoevalua.mpaz.data.memory

import com.psicoevalua.mpaz.domain.model.Aplicacion
import com.psicoevalua.mpaz.domain.model.EstadoAplicacion
import com.psicoevalua.mpaz.domain.model.EstadoInstrumento
import com.psicoevalua.mpaz.domain.model.Estudiante
import com.psicoevalua.mpaz.domain.model.Instrumento
import com.psicoevalua.mpaz.domain.model.Observacion
import com.psicoevalua.mpaz.domain.model.Pregunta
import com.psicoevalua.mpaz.domain.model.Respuesta

/** Conjunto de datos ficticios con el que arranca el repositorio en memoria. */
data class DatosIniciales(
    val instrumentos: List<Instrumento>,
    val estudiantes: List<Estudiante>,
    val aplicaciones: List<Aplicacion>,
)

/**
 * Datos 100 % ficticios (RF-18). Se cargan en memoria cada vez que se inicia la app.
 * Los instrumentos son propios o simulados: no copian pruebas protegidas.
 */
object DatosSemilla {

    // Cuenta demo del psicólogo (se siembra en Room una sola vez).
    const val DEMO_USUARIO = "psic.demo"
    const val DEMO_CONTRASENA = "Demo2026"
    const val DEMO_NOMBRE_VISIBLE = "Psic. Demo"

    /** Vigencia de un código temporal: 30 minutos. */
    const val VIGENCIA_CODIGO_MS = 30L * 60 * 1000

    const val ID_HABITOS = "habitos"
    const val ID_ESCALA_A = "escala_a"
    const val ID_PRUEBA_X = "prueba_x"
    const val ID_ESCALA_B = "escala_b"

    private const val MINUTO = 60_000L
    private const val HORA = 60 * MINUTO
    private const val DIA = 24 * HORA

    fun generar(ahora: Long): DatosIniciales {
        val habitos = habitos()
        val escalaA = escalaA()
        val instrumentos = listOf(habitos, escalaA, pruebaX(), escalaB())

        val estudiantes = listOf(
            Estudiante("EST-001", "5.º B"),
            Estudiante("EST-002", "6.º A"),
            Estudiante("EST-003", "7.º C"),
            Estudiante("EST-004", "5.º A"),
            Estudiante("EST-005", "8.º B"),
            Estudiante("EST-006", "6.º B"),
        )

        val aplicaciones = listOf(
            // En desarrollo: 8 de 12 respuestas.
            aplicacion(
                id = "APL-001", instrumento = habitos, estudiante = "EST-001", codigo = "H4BT-7KQ2",
                creadaEn = ahora - 20 * MINUTO, estado = EstadoAplicacion.EN_DESARROLLO,
                inicio = ahora - 15 * MINUTO, respondidas = 8, variante = 1,
            ),
            // Finalizada (sin puntaje: la Escala A no lo permite).
            aplicacion(
                id = "APL-002", instrumento = escalaA, estudiante = "EST-002", codigo = "M3PZ-8RWN",
                creadaEn = ahora - DIA, estado = EstadoAplicacion.FINALIZADA,
                inicio = ahora - DIA + 5 * MINUTO, fin = ahora - DIA + 12 * MINUTO,
                respondidas = escalaA.preguntas.size, variante = 2,
            ),
            // Revisada, con una observación.
            aplicacion(
                id = "APL-003", instrumento = habitos, estudiante = "EST-003", codigo = "T6VC-2LXD",
                creadaEn = ahora - 3 * HORA, estado = EstadoAplicacion.REVISADA,
                inicio = ahora - 3 * HORA + 4 * MINUTO, fin = ahora - 3 * HORA + 14 * MINUTO,
                respondidas = habitos.preguntas.size, variante = 3,
                observaciones = listOf(
                    Observacion(
                        texto = "Observación de prueba: el estudiante trabajó con calma y terminó dentro del tiempo.",
                        fechaHora = ahora - 2 * HORA,
                        usuario = DEMO_USUARIO,
                    ),
                ),
            ),
            // Pendientes, con código vigente (útil para probar el flujo del estudiante).
            aplicacion(
                id = "APL-004", instrumento = habitos, estudiante = "EST-004", codigo = "ABCD-2345",
                creadaEn = ahora, estado = EstadoAplicacion.PENDIENTE,
            ),
            aplicacion(
                id = "APL-005", instrumento = escalaA, estudiante = "EST-005", codigo = "WXYZ-6789",
                creadaEn = ahora, estado = EstadoAplicacion.PENDIENTE,
            ),
            // Finalizada con puntaje.
            aplicacion(
                id = "APL-006", instrumento = habitos, estudiante = "EST-006", codigo = "K9NF-5GJE",
                creadaEn = ahora - 2 * DIA, estado = EstadoAplicacion.FINALIZADA,
                inicio = ahora - 2 * DIA + 6 * MINUTO, fin = ahora - 2 * DIA + 15 * MINUTO,
                respondidas = habitos.preguntas.size, variante = 0,
            ),
        )
        return DatosIniciales(instrumentos, estudiantes, aplicaciones)
    }

    private fun aplicacion(
        id: String,
        instrumento: Instrumento,
        estudiante: String,
        codigo: String,
        creadaEn: Long,
        estado: EstadoAplicacion,
        inicio: Long? = null,
        fin: Long? = null,
        respondidas: Int = 0,
        variante: Int = 0,
        observaciones: List<Observacion> = emptyList(),
    ): Aplicacion {
        val niveles = instrumento.escala.size
        val respuestas = instrumento.preguntas.take(respondidas).map { p ->
            Respuesta(p.id, (p.id * 2 + variante) % niveles)
        }
        return Aplicacion(
            id = id,
            instrumentoId = instrumento.id,
            estudianteId = estudiante,
            codigo = codigo,
            creadaEn = creadaEn,
            venceEn = creadaEn + VIGENCIA_CODIGO_MS,
            usado = estado != EstadoAplicacion.PENDIENTE,
            estado = estado,
            inicio = inicio,
            fin = fin,
            respuestas = respuestas,
            observaciones = observaciones,
        )
    }

    private fun habitos() = Instrumento(
        id = ID_HABITOS,
        nombre = "Hábitos de estudio (ficticio)",
        tipo = "Cuestionario educativo",
        nivel = "5.º a 8.º básico",
        minutos = 10,
        instrucciones = "Lee cada frase y elige la opción que mejor te describa. " +
            "No hay respuestas buenas ni malas.",
        escala = listOf("Nunca", "A veces", "Casi siempre", "Siempre"),
        preguntas = listOf(
            "Hago mis tareas en un lugar tranquilo.",
            "Planifico qué estudiar durante la semana.",
            "Repaso mis apuntes antes de una prueba.",
            "Empiezo a estudiar con tiempo, no a última hora.",
            "Me distraigo con el celular mientras estudio.",
            "Subrayo o resumo las ideas principales.",
            "Pregunto cuando no entiendo algo.",
            "Termino mis tareas antes de jugar o descansar.",
            "Dejo para el final los trabajos difíciles.",
            "Reviso mis errores después de una prueba.",
            "Tengo mi mochila y mis materiales listos para la clase.",
            "Descanso lo suficiente antes de rendir una prueba.",
        ).mapIndexed { i, texto -> Pregunta(i + 1, texto) },
        estado = EstadoInstrumento.DISPONIBLE,
        permitePuntaje = true,
        reglaPuntaje = "Regla propia simulada: Nunca = 1 … Siempre = 4. Las preguntas 5 y 9 se puntúan al revés. Máximo 48.",
        preguntasInvertidas = setOf(5, 9),
    )

    private fun escalaA() = Instrumento(
        id = ID_ESCALA_A,
        nombre = "Escala simulada A",
        tipo = "Escala de autorreporte simulada",
        nivel = "5.º a 8.º básico",
        minutos = 5,
        instrucciones = "Indica qué tan de acuerdo estás con cada frase. Responde con sinceridad: " +
            "no hay respuestas correctas.",
        escala = listOf(
            "Muy en desacuerdo",
            "En desacuerdo",
            "Ni de acuerdo ni en desacuerdo",
            "De acuerdo",
            "Muy de acuerdo",
        ),
        preguntas = listOf(
            "Me siento cómodo participando en clase.",
            "Puedo pedir ayuda cuando la necesito.",
            "Me cuesta concentrarme durante las clases.",
            "Me llevo bien con mis compañeros.",
            "Me siento tranquilo cuando tengo una prueba.",
            "Sé a quién acudir si tengo un problema en el colegio.",
        ).mapIndexed { i, texto -> Pregunta(i + 1, texto) },
        estado = EstadoInstrumento.DISPONIBLE,
        permitePuntaje = false,
        reglaPuntaje = "Sin puntaje: registro cualitativo para la revisión del psicólogo.",
    )

    private fun pruebaX() = Instrumento(
        id = ID_PRUEBA_X,
        nombre = "Prueba estandarizada X",
        tipo = "Prueba estandarizada (simulada)",
        nivel = "Por definir",
        minutos = 0,
        instrucciones = "Instrumento pendiente de autorización institucional. Aún no hay ítems cargados.",
        escala = emptyList(),
        preguntas = emptyList(),
        estado = EstadoInstrumento.PENDIENTE_AUTORIZACION,
        permitePuntaje = false,
        reglaPuntaje = "Por definir.",
    )

    private fun escalaB() = Instrumento(
        id = ID_ESCALA_B,
        nombre = "Escala simulada B",
        tipo = "Escala de autorreporte simulada",
        nivel = "Por definir",
        minutos = 0,
        instrucciones = "Instrumento no disponible por ahora.",
        escala = emptyList(),
        preguntas = emptyList(),
        estado = EstadoInstrumento.NO_DISPONIBLE,
        permitePuntaje = false,
        reglaPuntaje = "Por definir.",
    )
}
