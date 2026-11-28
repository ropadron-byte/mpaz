package com.psicoevalua.mpaz.ui.psicologo.formulario

import androidx.lifecycle.ViewModel
import com.psicoevalua.mpaz.data.memory.RepositorioPsicologo
import com.psicoevalua.mpaz.domain.model.EstadoInstrumento
import com.psicoevalua.mpaz.domain.model.Instrumento
import com.psicoevalua.mpaz.domain.model.Pregunta
import com.psicoevalua.mpaz.domain.model.ReglaPuntaje
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class FormularioUiState(
    val nombre: String = "",
    val tipo: String = "",
    val nivelEdad: String = "",
    val minutos: String = "",
    val escalaTexto: String = "",
    val instrucciones: String = "",
    val estado: EstadoInstrumento = EstadoInstrumento.NO_DISPONIBLE,
    val preguntas: List<Pregunta> = emptyList(),
    val preguntasBloqueadas: Boolean = false,
    val error: String? = null
) {
    val minutosNumero: Int? get() = minutos.toIntOrNull()?.takeIf { it > 0 }

    val puedeGuardar: Boolean
        get() = nombre.isNotBlank() && tipo.isNotBlank() && nivelEdad.isNotBlank() &&
                minutosNumero != null && instrucciones.isNotBlank()
}

/**
 * Sirve para crear (instrumentoId = null) y para modificar un instrumento existente.
 * Si el instrumento ya tiene aplicaciones iniciadas, sus preguntas no se pueden cambiar:
 * las respuestas ya guardadas dejarían de coincidir.
 */
class FormularioInstrumentoViewModel(
    private val repositorio: RepositorioPsicologo,
    instrumentoId: Int?
) : ViewModel() {

    companion object {
        const val MAX_PREGUNTAS = 30
        val OPCIONES_DEFECTO = listOf("Nunca", "A veces", "Casi siempre", "Siempre")
        val REGLA_DEFECTO = ReglaPuntaje(
            descripcion = "Cada opción suma de 1 a 4 puntos y se suman todos los ítems.",
            puntosPorOpcion = listOf(1, 2, 3, 4)
        )
    }

    private val original: Instrumento? =
        instrumentoId?.let { id -> repositorio.instrumentos().firstOrNull { it.id == id } }

    val esEdicion: Boolean = original != null

    private val _estado = MutableStateFlow(
        original?.let {
            FormularioUiState(
                nombre = it.nombre,
                tipo = it.tipo,
                nivelEdad = it.nivelEdad,
                minutos = it.minutos.toString(),
                escalaTexto = it.escalaTexto,
                instrucciones = it.instrucciones,
                estado = it.estado,
                preguntas = it.preguntas,
                preguntasBloqueadas = repositorio.tieneAplicacionesIniciadas(it.id)
            )
        } ?: FormularioUiState()
    )
    val estado: StateFlow<FormularioUiState> = _estado.asStateFlow()

    fun onNombre(v: String) = _estado.update { it.copy(nombre = v.take(80), error = null) }
    fun onTipo(v: String) = _estado.update { it.copy(tipo = v.take(60), error = null) }
    fun onNivelEdad(v: String) = _estado.update { it.copy(nivelEdad = v.take(40), error = null) }
    fun onMinutos(v: String) = _estado.update { it.copy(minutos = v.filter(Char::isDigit).take(3), error = null) }
    fun onEscala(v: String) = _estado.update { it.copy(escalaTexto = v.take(80), error = null) }
    fun onInstrucciones(v: String) = _estado.update { it.copy(instrucciones = v.take(400), error = null) }
    fun onEstado(v: EstadoInstrumento) = _estado.update { it.copy(estado = v, error = null) }

    // ───────────── Preguntas ─────────────
    fun agregarPregunta() = _estado.update { s ->
        if (s.preguntasBloqueadas || s.preguntas.size >= MAX_PREGUNTAS) {
            s
        } else {
            // Las preguntas nuevas usan las mismas opciones que las que ya existen
            val opciones = s.preguntas.firstOrNull()?.opciones ?: OPCIONES_DEFECTO
            val id = (s.preguntas.maxOfOrNull { it.id } ?: 0) + 1
            s.copy(preguntas = s.preguntas + Pregunta(id, "", opciones), error = null)
        }
    }

    fun onPregunta(id: Int, texto: String) = _estado.update { s ->
        if (s.preguntasBloqueadas) s
        else s.copy(
            preguntas = s.preguntas.map { if (it.id == id) it.copy(texto = texto.take(200)) else it },
            error = null
        )
    }

    fun quitarPregunta(id: Int) = _estado.update { s ->
        if (s.preguntasBloqueadas) s
        else s.copy(preguntas = s.preguntas.filterNot { it.id == id }, error = null)
    }

    // ───────────── Guardar ─────────────
    fun guardar(onListo: () -> Unit) {
        val e = _estado.value
        val minutos = e.minutosNumero
        if (!e.puedeGuardar || minutos == null) return

        if (e.preguntas.any { it.texto.isBlank() }) {
            _estado.update { it.copy(error = "Hay preguntas sin texto. Complétalas o quítalas.") }
            return
        }
        if (e.estado == EstadoInstrumento.DISPONIBLE && e.preguntas.isEmpty()) {
            _estado.update { it.copy(error = "Para dejarlo disponible necesita al menos una pregunta.") }
            return
        }

        // Sin aplicaciones iniciadas se renumeran las preguntas (1, 2, 3…) por si se quitó alguna
        val preguntas = if (e.preguntasBloqueadas) e.preguntas
        else e.preguntas.mapIndexed { i, p -> p.copy(id = i + 1, texto = p.texto.trim()) }

        // Los instrumentos nuevos usan la regla por defecto, salvo que esperen autorización
        val regla = original?.regla
            ?: if (e.estado == EstadoInstrumento.PENDIENTE_AUTORIZACION) null else REGLA_DEFECTO

        val datos = Instrumento(
            id = original?.id ?: 0, // al crear, el repositorio asigna el id real
            nombre = e.nombre.trim(),
            tipo = e.tipo.trim(),
            nivelEdad = e.nivelEdad.trim(),
            minutos = minutos,
            escalaTexto = e.escalaTexto.trim(),
            estado = e.estado,
            instrucciones = e.instrucciones.trim(),
            preguntas = preguntas,
            regla = regla,
            permitePuntaje = regla != null
        )

        try {
            if (original == null) repositorio.crearInstrumento(datos) else repositorio.modificarInstrumento(datos)
            onListo()
        } catch (ex: Exception) {
            _estado.update { it.copy(error = ex.message ?: "No se pudo guardar el instrumento.") }
        }
    }
}