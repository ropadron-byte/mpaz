package com.psicoevalua.mpaz.ui.estudiante.ingreso

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.PantallaBase

/** Pantalla 13 · Ingreso con código (RF-11) y pantalla 14 como estado de error (RF-14). */
@Composable
fun IngresoScreen(vm: IngresoViewModel, onVolver: () -> Unit, onValido: (Int) -> Unit) {
    val s by vm.estado.collectAsState()

    PantallaBase("Ingresar", onVolver = onVolver) {
        val error = s.error
        if (error != null && s.codigo.isNotBlank()) {
            // Pantalla 14: código inválido, vencido o ya usado
            Card(
                Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Text(
                    error,
                    modifier = Modifier.padding(16.dp),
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
                placeholder = { Text("____-____", fontFamily = FontFamily.Monospace, fontSize = 24.sp) },
                textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 24.sp, fontWeight = FontWeight.Bold),
                singleLine = true,
                isError = error != null,
                supportingText = { if (error != null) Text(error) },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    keyboardType = KeyboardType.Ascii,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { vm.entrar(onValido) }),
                modifier = Modifier.fillMaxWidth()
            )
            BotonGrande("Entrar", onClick = { vm.entrar(onValido) })
        }
    }
}
