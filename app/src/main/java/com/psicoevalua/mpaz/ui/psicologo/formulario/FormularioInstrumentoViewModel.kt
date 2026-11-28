package com.psicoevalua.mpaz.ui.psicologo.formulario

import androidx.lifecycle.ViewModel
import com.psicoevalua.mpaz.data.memory.RepositorioPsicologo
import com.psicoevalua.mpaz.domain.model.EstadoInstrumento
import com.psicoevalua.mpaz.domain.model.Instrumento
import com.psicoevalua.mpaz.domain.model.Pregunta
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
    val error: String? = null
) {
    val minutosNumero: Int? get() = minutos.toIntOrNull()?.takeIf { it > 0 }

    val puedeGuardar: Boolean
        get() = nombre.isNotBlank() && tipo.isNotBlank() && nivelEdad.isNotBlank() &&
                minutosNumero != null && instrucciones.isNotBlank()
}

/**
 * Sirve para crear (instrumentoId = null) y para modificar un instrumento existente.
 * Al modificar se conservan las preguntas y la regla de puntaje que ya tenía.
 */
class FormularioInstrumentoViewModel(
    private val repositorio: RepositorioPsicologo,
    instrumentoId: Int?
) : ViewModel() {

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
                preguntas = it.preguntas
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

    fun guardar(onListo: () -> Unit) {
        val e = _estado.value
        val minutos = e.minutosNumero
        if (!e.puedeGuardar || minutos == null) return

        if (e.estado == EstadoInstrumento.DISPONIBLE && e.preguntas.isEmpty()) {
            _estado.update { it.copy(error = "Para dejarlo disponible necesita al menos una pregunta.") }
            return
        }

        val datos = Instrumento(
            id = original?.id ?: 0, // al crear, el repositorio asigna el id real
            nombre = e.nombre.trim(),
            tipo = e.tipo.trim(),
            nivelEdad = e.nivelEdad.trim(),
            minutos = minutos,
            escalaTexto = e.escalaTexto.trim(),
            estado = e.estado,
            instrucciones = e.instrucciones.trim(),
            preguntas = e.preguntas,
            regla = original?.regla,
            permitePuntaje = original?.permitePuntaje ?: false
        )

        try {
            if (original == null) repositorio.crearInstrumento(datos) else repositorio.modificarInstrumento(datos)
            onListo()
        } catch (ex: Exception) {
            _estado.update { it.copy(error = ex.message ?: "No se pudo guardar el instrumento.") }
        }
    }
}
