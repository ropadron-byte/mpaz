package com.psicoevalua.mpaz.ui.psicologo.formulario

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import com.psicoevalua.mpaz.domain.model.EstadoInstrumento
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.PantallaBase
import com.psicoevalua.mpaz.ui.componentes.SelectorDesplegable
import com.psicoevalua.mpaz.ui.componentes.coloresCampo
import com.psicoevalua.mpaz.ui.componentes.formaCampo

@Composable
fun FormularioInstrumentoScreen(
    vm: FormularioInstrumentoViewModel,
    onVolver: () -> Unit,
    onGuardado: () -> Unit
) {
    val s by vm.estado.collectAsState()

    PantallaBase(
        titulo = if (vm.esEdicion) "Editar instrumento" else "Nuevo instrumento",
        onVolver = onVolver
    ) {
        Campo("Nombre", s.nombre, vm::onNombre)
        Campo("Tipo (ej. Cuestionario educativo)", s.tipo, vm::onTipo)
        Campo("Nivel de edad (ej. 5.º a 8.º básico)", s.nivelEdad, vm::onNivelEdad)
        Campo("Duración en minutos", s.minutos, vm::onMinutos, teclado = KeyboardType.Number)
        Campo("Escala de respuesta (ej. Nunca … Siempre)", s.escalaTexto, vm::onEscala)
        Campo("Instrucciones para el estudiante", s.instrucciones, vm::onInstrucciones, lineas = 4)

        SelectorDesplegable(
            etiqueta = "Estado",
            seleccionado = s.estado,
            opciones = EstadoInstrumento.values().toList(),
            texto = {
                when (it) {
                    EstadoInstrumento.DISPONIBLE -> "Disponible"
                    EstadoInstrumento.NO_DISPONIBLE -> "No disponible"
                    EstadoInstrumento.PENDIENTE_AUTORIZACION -> "Pendiente de autorización"
                }
            },
            onSeleccion = vm::onEstado
        )

        s.error?.let {
            Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
        }

        BotonGrande("Guardar", onClick = { vm.guardar(onGuardado) }, enabled = s.puedeGuardar)
    }
}

@Composable
private fun Campo(
    etiqueta: String,
    valor: String,
    onCambio: (String) -> Unit,
    teclado: KeyboardType = KeyboardType.Text,
    lineas: Int = 1
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        singleLine = lineas == 1,
        minLines = lineas,
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        shape = formaCampo(),
        colors = coloresCampo(),
        modifier = Modifier.fillMaxWidth()
    )
}