package com.psicoevalua.mpaz.ui.comun

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Pantalla 01b · Verificación de sesión: «Verificando sesión…» y redirige según el resultado. */
@Composable
fun VerificacionSesionScreen(
    viewModel: VerificacionSesionViewModel,
    onInicio: () -> Unit,
    onBienvenida: () -> Unit,
) {
    val destino by viewModel.destino.collectAsState()

    LaunchedEffect(destino) {
        when (destino) {
            DestinoInicial.Inicio -> onInicio()
            DestinoInicial.Bienvenida -> onBienvenida()
            DestinoInicial.Cargando -> Unit
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("MPAZ PsicoEvalúa", style = MaterialTheme.typography.headlineMedium)
        CircularProgressIndicator()
        Text("Verificando sesión…", style = MaterialTheme.typography.bodyLarge)
    }
}
