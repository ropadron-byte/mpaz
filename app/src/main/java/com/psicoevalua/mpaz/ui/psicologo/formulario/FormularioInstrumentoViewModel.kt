package com.psicoevalua.mpaz.ui.psicologo.formulario

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.psicoevalua.mpaz.data.RepositorioPsicologo
import com.psicoevalua.mpaz.data.remote.ApiException
import com.psicoevalua.mpaz.domain.model.EstadoInstrumento
import com.psicoevalua.mpaz.domain.model.Instrumento
import com.psicoevalua.mpaz.domain.model.Pregunta
import com.psicoevalua.mpaz.domain.model.ReglaPuntaje
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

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
    val cargando: Boolean = false,
    val guardando: Boolean = false,
    val error: String? = null
) {
    val minutosNumero: Int? get() = minutos.toIntOrNull()?.takeIf { it > 0 }

    val puedeGuardar: Boolean
        get() = !cargando && !guardando && nombre.isNotBlank() && tipo.isNotBlank() &&
                nivelEdad.isNotBlank() && minutosNumero != null && instrucciones.isNotBlank()
}

/**
 * Sirve para crear (instrumentoId = null) y para modificar un instrumento existente.
 * Al editar se carga el detalle completo desde la API. Si el instrumento ya tiene aplicaciones
 * iniciadas, sus preguntas no se pueden cambiar: las respuestas guardadas dejarían de coincidir.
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

    private val idOriginal: Int? = instrumentoId
    private var original: Instrumento? = null

    val esEdicion: Boolean = instrumentoId != null

    private val _estado = MutableStateFlow(
        if (esEdicion) FormularioUiState(cargando = true) else FormularioUiState()
    )
    val estado: StateFlow<FormularioUiState> = _estado.asStateFlow()

    init {
        if (instrumentoId != null) cargar(instrumentoId)
    }

    private fun cargar(id: Int) {
        viewModelScope.launch {
            try {
                val detalle = repositorio.detalleInstrumento(id)
                if (detalle == null) {
                    _estado.update {
                        it.copy(cargando = false, error = "No se encontró el instrumento.")
                    }
                    return@launch
                }
                original = detalle
                _estado.value = FormularioUiState(
                    nombre = detalle.nombre,
                    tipo = detalle.tipo,
                    nivelEdad = detalle.nivelEdad,
                    minutos = detalle.minutos.toString(),
                    escalaTexto = detalle.escalaTexto,
                    instrucciones = detalle.instrucciones,
                    estado = detalle.estado,
                    preguntas = detalle.preguntas,
                    preguntasBloqueadas = repositorio.tieneAplicacionesIniciadas(detalle.id),
                    cargando = false
                )
            } catch (e: ApiException) {
                _estado.update { it.copy(cargando = false, error = e.message) }
            }
        }
    }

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

        if (esEdicion && original == null) {
            _estado.update { it.copy(error = "No se pudo cargar el instrumento. Vuelve a intentarlo.") }
            return
        }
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
            id = idOriginal ?: 0, // al crear, el backend asigna el id real
            nombre = e.nombre.trim(),
            tipo = e.tipo.trim(),
            nivelEdad = e.nivelEdad.trim(),
            minutos = minutos,
            escalaTexto = e.escalaTexto.trim(),
            estado = e.estado,
            instrucciones = e.instrucciones.trim(),
            preguntas = preguntas,
            regla = regla,
            permitePuntaje = regla != null,
            totalPreguntas = preguntas.size
        )

        viewModelScope.launch {
            _estado.update { it.copy(guardando = true, error = null) }
            try {
                if (idOriginal == null) repositorio.crearInstrumento(datos)
                else repositorio.modificarInstrumento(datos)
                _estado.update { it.copy(guardando = false) }
                onListo()
            } catch (ex: ApiException) {
                _estado.update { it.copy(guardando = false, error = ex.message) }
            } catch (ex: Exception) {
                _estado.update {
                    it.copy(guardando = false, error = ex.message ?: "No se pudo guardar el instrumento.")
                }
            }
        }
    }
}
