package com.psicoevalua.mpaz.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.psicoevalua.mpaz.di.AppContainer
import com.psicoevalua.mpaz.ui.comun.BienvenidaScreen
import com.psicoevalua.mpaz.ui.comun.DestinoInicial
import com.psicoevalua.mpaz.ui.comun.VerificacionSesionScreen
import com.psicoevalua.mpaz.ui.comun.VerificacionSesionViewModel

/**
 * NavHost con los grafos común, psicólogo y estudiante.
 * Arranca en VerificacionSesion: con sesión válida va a Inicio; si no, a Bienvenida.
 */
@Composable
fun MpazNavHost(container: AppContainer) {
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = Rutas.VERIFICACION_SESION) {
        // 01b · Verificación de sesión (RF-20)
        composable(Rutas.VERIFICACION_SESION) {
            val vm = crearVm {
                VerificacionSesionViewModel(container.sessionManager, container.usuarioDao, container.repositorioPsicologo)
            }
            VerificacionSesionScreen(vm, onDestino = { destino ->
                nav.irLimpiando(if (destino == DestinoInicial.INICIO) Rutas.INICIO else Rutas.BIENVENIDA)
            })
        }

        // 01 · Bienvenida
        composable(Rutas.BIENVENIDA) {
            BienvenidaScreen(
                onPsicologo = { nav.navigate(Rutas.LOGIN) },
                onEstudiante = { nav.navigate(Rutas.INGRESO_CODIGO) }
            )
        }

        // Pantallas 02 a 12 del psicólogo
        psicologoGraph(nav, container)

        // Pantallas 13 a 17 del estudiante
        estudianteGraph(nav, container)
    }
}
