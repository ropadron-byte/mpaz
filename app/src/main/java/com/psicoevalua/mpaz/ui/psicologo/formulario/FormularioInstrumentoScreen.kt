package com.psicoevalua.mpaz.ui.psicologo.formulario

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.psicoevalua.mpaz.domain.model.EstadoInstrumento
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.PantallaBase
import com.psicoevalua.mpaz.ui.componentes.SelectorDesplegable
import com.psicoevalua.mpaz.ui.componentes.Tarjeta
import com.psicoevalua.mpaz.ui.componentes.VarianteBoton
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
        if (s.cargando) {
            CircularProgressIndicator()
            Text("Cargando instrumento…")
            return@PantallaBase
        }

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

        Text("Preguntas (${s.preguntas.size})", style = MaterialTheme.typography.titleMedium)

        if (s.preguntasBloqueadas) {
            Tarjeta {
                Text(
                    "Este instrumento ya tiene aplicaciones iniciadas o finalizadas, " +
                            "por eso sus preguntas no se pueden cambiar. Los demás datos sí.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        s.preguntas.forEachIndexed { n, p ->
            key(p.id) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = p.texto,
                        onValueChange = { vm.onPregunta(p.id, it) },
                        label = { Text("Pregunta ${n + 1}") },
                        enabled = !s.preguntasBloqueadas,
                        minLines = 1,
                        shape = formaCampo(),
                        colors = coloresCampo(),
                        modifier = Modifier.weight(1f)
                    )
                    if (!s.preguntasBloqueadas) {
                        TextButton(onClick = { vm.quitarPregunta(p.id) }) {
                            Text("Quitar", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }

        if (!s.preguntasBloqueadas) {
            BotonGrande("Agregar pregunta", onClick = vm::agregarPregunta, variante = VarianteBoton.SECUNDARIO)
        }

        s.error?.let {
            Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
        }

        BotonGrande(
            texto = if (s.guardando) "Guardando…" else "Guardar",
            onClick = { vm.guardar(onGuardado) },
            enabled = s.puedeGuardar
        )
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