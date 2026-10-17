package com.psicoevalua.mpaz.ui.psicologo.login

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.psicoevalua.mpaz.data.memory.DatosSemilla
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.Pantalla

/** Pantalla 02 · Login (RF-01): usuario, contraseña, «Mantener sesión iniciada» e «Ingresar». */
@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onLoginOk: () -> Unit,
    onBack: () -> Unit,
) {
    val ui by viewModel.ui.collectAsState()

    LaunchedEffect(ui.exito) {
        if (ui.exito) onLoginOk()
    }

    val bloqueado = ui.segundosBloqueo > 0

    Pantalla(titulo = "Acceso profesional", subtitulo = "Psicólogo PIE", onBack = onBack) {
        OutlinedTextField(
            value = ui.usuario,
            onValueChange = viewModel::onUsuario,
            label = { Text("Usuario") },
            singleLine = true,
            enabled = !ui.cargando && !bloqueado,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = ui.contrasena,
            onValueChange = viewModel::onContrasena,
            label = { Text("Contraseña") },
            singleLine = true,
            enabled = !ui.cargando && !bloqueado,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { viewModel.ingresar() }),
            modifier = Modifier.fillMaxWidth(),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = ui.mantenerSesion,
                    role = Role.Checkbox,
                    onValueChange = viewModel::onMantenerSesion,
                )
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(checked = ui.mantenerSesion, onCheckedChange = null)
            Spacer(Modifier.width(12.dp))
            Text("Mantener sesión iniciada", style = MaterialTheme.typography.bodyLarge)
        }

        if (bloqueado) {
            Text(
                text = "Demasiados intentos fallidos. Intenta de nuevo en ${ui.segundosBloqueo} s.",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyLarge,
            )
        } else if (ui.error != null) {
            Text(
                text = ui.error.orEmpty(),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyLarge,
            )
        }

        BotonGrande(
            texto = if (ui.cargando) "Ingresando…" else "Ingresar",
            onClick = viewModel::ingresar,
            enabled = !ui.cargando && !bloqueado,
        )
        Text(
            text = "Tras 3 intentos fallidos, bloqueo temporal.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Column(Modifier.padding(12.dp)) {
                Text("Cuenta de demostración (ficticia)", style = MaterialTheme.typography.titleMedium)
                Text("Usuario: ${DatosSemilla.DEMO_USUARIO}", style = MaterialTheme.typography.bodyMedium)
                Text("Contraseña: ${DatosSemilla.DEMO_CONTRASENA}", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
