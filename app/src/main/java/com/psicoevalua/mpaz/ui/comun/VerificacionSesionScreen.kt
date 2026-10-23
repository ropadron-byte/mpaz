package com.psicoevalua.mpaz.ui.comun

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.psicoevalua.mpaz.ui.componentes.PantallaBase

/** Pantalla 01b · Verificación de sesión (RF-20): pantalla de arranque. */
@Composable
fun VerificacionSesionScreen(vm: VerificacionSesionViewModel, onDestino: (DestinoInicial) -> Unit) {
    val destino by vm.destino.collectAsState()

    LaunchedEffect(destino) { destino?.let(onDestino) }

    PantallaBase("MPAZ PsicoEvalúa", scroll = false) {
        Column(
            Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator()
            Text("Verificando sesión…", style = MaterialTheme.typography.titleMedium)
        }
    }
}
