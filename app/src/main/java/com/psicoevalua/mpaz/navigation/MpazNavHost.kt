package com.psicoevalua.mpaz.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.psicoevalua.mpaz.di.AppContainer
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.PantallaBase

/**
 * NavHost con dos grafos: psicólogo y estudiante.
 *
 * TODO(compañero): reemplazar los marcadores temporales por las pantallas reales:
 *  - Bienvenida y VerificacionSesion (start destination final = VerificacionSesion)
 *  - Historial y Auditoria
 *  - grafo del estudiante (IngresoCodigo, Instrucciones, Pregunta/{n}, Finalizacion)
 */
@Composable
fun MpazNavHost(container: AppContainer) {
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = Rutas.BIENVENIDA) {
        // ── Grafo del psicólogo (pantallas 02 a 10) ──
        psicologoGraph(nav, container)

        // ── Marcadores temporales ──
        composable(Rutas.BIENVENIDA) {
            Column(
                Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Bienvenida (temporal)")
                BotonGrande("Soy psicólogo PIE", onClick = { nav.navigate(Rutas.LOGIN) })
            }
        }
        composable(Rutas.HISTORIAL) { Marcador("Historial (pantalla 11)") { nav.popBackStack() } }
        composable(Rutas.AUDITORIA) { Marcador("Auditoría (pantalla 12)") { nav.popBackStack() } }
    }
}

@Composable
private fun Marcador(titulo: String, onVolver: () -> Unit) {
    PantallaBase(titulo, onVolver = onVolver) { Text("Pendiente de implementar.") }
}
