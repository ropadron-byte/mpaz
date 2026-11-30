package com.psicoevalua.mpaz.ui.estudiante.ingreso

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.PantallaBase
import com.psicoevalua.mpaz.ui.componentes.Tarjeta
import com.psicoevalua.mpaz.ui.componentes.coloresCampo
import com.psicoevalua.mpaz.ui.componentes.formaCampo

/** Pantalla 13 · Ingreso con código (RF-11) y pantalla 14 como estado de error (RF-14). */
@Composable
fun IngresoScreen(vm: IngresoViewModel, onVolver: () -> Unit, onValido: (Int) -> Unit) {
    val s by vm.estado.collectAsState()

    // El código se escribe con la misma tipografía de marca, grande y con aire entre letras.
    // El alfabeto del código excluye 0/O y 1/I, así que no hace falta una fuente monoespaciada.
    val estiloCodigo = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 3.sp)

    PantallaBase("Ingresar", onVolver = onVolver) {
        val error = s.error
        if (error != null && s.codigo.isNotBlank()) {
            // Pantalla 14: código inválido, vencido o ya usado
            Tarjeta(
                colorFondo = MaterialTheme.colorScheme.errorContainer,
                colorBorde = MaterialTheme.colorScheme.error
            ) {
                Text(
                    error,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
            BotonGrande("Intentar de nuevo", onClick = vm::reintentar)
        } else {
            Text("Escribe el código que te dio tu psicólogo.", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = s.codigo,
                onValueChange = vm::onCodigo,
                placeholder = {
                    Text("____-____", style = estiloCodigo, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                },
                textStyle = estiloCodigo.copy(textAlign = TextAlign.Center),
                singleLine = true,
                isError = error != null,
                supportingText = { if (error != null) Text(error) },
                shape = formaCampo(),
                colors = coloresCampo(),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    keyboardType = KeyboardType.Ascii,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { vm.entrar(onValido) }),
                modifier = Modifier.fillMaxWidth()
            )
            BotonGrande(
                texto = if (s.cargando) "Validando…" else "Entrar",
                onClick = { vm.entrar(onValido) },
                enabled = !s.cargando
            )
        }
    }
}
