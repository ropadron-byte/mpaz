package com.psicoevalua.mpaz.ui.estudiante.ingreso

import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.Pantalla

/** Pantalla 13 · Ingreso con código. Si el código falla, muestra el mensaje de la pantalla 14. */
@Composable
fun IngresoScreen(
    viewModel: IngresoViewModel,
    onEntrar: (String) -> Unit,
    onBack: () -> Unit,
) {
    val ui by viewModel.ui.collectAsState()

    LaunchedEffect(ui.aplicacionId) {
        val id = ui.aplicacionId
        if (id != null) {
            viewModel.consumirIngreso()
            onEntrar(id)
        }
    }

    Pantalla(titulo = "Ingresar", onBack = onBack) {
        if (ui.error != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                ),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(ui.error.orEmpty(), style = MaterialTheme.typography.bodyLarge)
                }
            }
            BotonGrande(texto = "Intentar de nuevo", onClick = viewModel::reintentar)
        } else {
            Text(
                text = "Escribe el código que te dio tu psicólogo.",
                style = MaterialTheme.typography.bodyLarge,
            )
            OutlinedTextField(
                value = ui.codigo,
                onValueChange = viewModel::onCodigo,
                placeholder = { Text("____-____") },
                singleLine = true,
                textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 28.sp, letterSpacing = 2.sp),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { viewModel.entrar() }),
                modifier = Modifier.fillMaxWidth(),
            )
            BotonGrande(texto = "Entrar", onClick = viewModel::entrar)
        }
    }
}
