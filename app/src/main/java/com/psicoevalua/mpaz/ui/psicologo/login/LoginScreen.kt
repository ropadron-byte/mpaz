package com.psicoevalua.mpaz.ui.psicologo.login

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.PantallaBase
import com.psicoevalua.mpaz.ui.componentes.coloresCampo
import com.psicoevalua.mpaz.ui.componentes.formaCampo

@Composable
fun LoginScreen(vm: LoginViewModel, onVolver: () -> Unit, onExito: () -> Unit) {
    val s by vm.estado.collectAsState()

    PantallaBase("Acceso profesional", onVolver = onVolver) {
        OutlinedTextField(
            value = s.usuario, onValueChange = vm::onUsuario,
            label = { Text("Usuario") }, singleLine = true, enabled = !s.bloqueado,
            shape = formaCampo(), colors = coloresCampo(),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = s.clave, onValueChange = vm::onClave,
            label = { Text("Contraseña") }, singleLine = true, enabled = !s.bloqueado,
            shape = formaCampo(), colors = coloresCampo(),
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().clickable { vm.onMantener(!s.mantener) }
        ) {
            Checkbox(checked = s.mantener, onCheckedChange = vm::onMantener)
            Text("Mantener sesión iniciada", style = MaterialTheme.typography.bodyLarge)
        }
        s.error?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error) }
        if (s.bloqueado) {
            Text(
                "Demasiados intentos fallidos. Intenta de nuevo en ${s.segundosBloqueo} s.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }
        BotonGrande(
            texto = if (s.cargando) "Ingresando…" else "Ingresar",
            onClick = { vm.ingresar(onExito) },
            enabled = !s.cargando && !s.bloqueado
        )
        Text("Tras 3 intentos fallidos, el acceso se bloquea temporalmente.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Cuenta de prueba: psic.demo / demo1234", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
