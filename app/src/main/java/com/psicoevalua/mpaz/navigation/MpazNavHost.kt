package com.psicoevalua.mpaz.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.psicoevalua.mpaz.di.AppContainer
import com.psicoevalua.mpaz.ui.comun.BienvenidaScreen
import com.psicoevalua.mpaz.ui.comun.VerificacionSesionScreen
import com.psicoevalua.mpaz.ui.comun.VerificacionSesionViewModel
import com.psicoevalua.mpaz.ui.estudiante.finalizacion.FinalizacionScreen
import com.psicoevalua.mpaz.ui.estudiante.ingreso.IngresoScreen
import com.psicoevalua.mpaz.ui.estudiante.ingreso.IngresoViewModel
import com.psicoevalua.mpaz.ui.estudiante.instrucciones.InstruccionesScreen
import com.psicoevalua.mpaz.ui.estudiante.instrucciones.InstruccionesViewModel
import com.psicoevalua.mpaz.ui.estudiante.preguntas.PreguntasScreen
import com.psicoevalua.mpaz.ui.estudiante.preguntas.PreguntasViewModel
import com.psicoevalua.mpaz.ui.psicologo.auditoria.AuditoriaScreen
import com.psicoevalua.mpaz.ui.psicologo.auditoria.AuditoriaViewModel
import com.psicoevalua.mpaz.ui.psicologo.catalogo.CatalogoScreen
import com.psicoevalua.mpaz.ui.psicologo.catalogo.CatalogoViewModel
import com.psicoevalua.mpaz.ui.psicologo.codigo.CodigoScreen
import com.psicoevalua.mpaz.ui.psicologo.codigo.CodigoViewModel
import com.psicoevalua.mpaz.ui.psicologo.detalle.DetalleScreen
import com.psicoevalua.mpaz.ui.psicologo.detalle.DetalleViewModel
import com.psicoevalua.mpaz.ui.psicologo.historial.HistorialScreen
import com.psicoevalua.mpaz.ui.psicologo.historial.HistorialViewModel
import com.psicoevalua.mpaz.ui.psicologo.inicio.InicioScreen
import com.psicoevalua.mpaz.ui.psicologo.inicio.InicioViewModel
import com.psicoevalua.mpaz.ui.psicologo.login.LoginScreen
import com.psicoevalua.mpaz.ui.psicologo.login.LoginViewModel
import com.psicoevalua.mpaz.ui.psicologo.monitor.MonitorScreen
import com.psicoevalua.mpaz.ui.psicologo.monitor.MonitorViewModel
import com.psicoevalua.mpaz.ui.psicologo.nuevaaplicacion.NuevaAplicacionScreen
import com.psicoevalua.mpaz.ui.psicologo.nuevaaplicacion.NuevaAplicacionViewModel
import com.psicoevalua.mpaz.ui.psicologo.observacion.ObservacionScreen
import com.psicoevalua.mpaz.ui.psicologo.observacion.ObservacionViewModel
import com.psicoevalua.mpaz.ui.psicologo.revision.RevisionScreen
import com.psicoevalua.mpaz.ui.psicologo.revision.RevisionViewModel

/**
 * NavHost único con los dos flujos.
 *
 * Psicólogo: Verificación → (sin sesión) Bienvenida → Login → Inicio → Nueva aplicación → Código → Monitor → Revisión → Observación.
 * Estudiante: Bienvenida → Ingreso → Instrucciones → Preguntas → Finalización.
 *
 * Todas las rutas del psicólogo pasan por [rutaPsicologo]: si no hay usuario con sesión, vuelven a la verificación.
 * El estudiante nunca llega a ellas y además solo recibe el repositorio de estudiante.
 */
@Composable
fun MpazNavHost(
    container: AppContainer,
    navController: NavHostController = rememberNavController(),
) {
    val repoPsicologo = container.repoPsicologo
    val repoEstudiante = container.repoEstudiante

    NavHost(navController = navController, startDestination = Rutas.Verificacion) {

        // ------------------------------------------------------------ comunes
        composable(Rutas.Verificacion) {
            val vm: VerificacionSesionViewModel = viewModel(factory = VerificacionSesionViewModel.factory(container))
            VerificacionSesionScreen(
                viewModel = vm,
                onInicio = { navController.irLimpiando(Rutas.Inicio) },
                onBienvenida = { navController.irLimpiando(Rutas.Bienvenida) },
            )
        }

        composable(Rutas.Bienvenida) {
            BienvenidaScreen(
                onPsicologo = { navController.navigate(Rutas.Login) },
                onEstudiante = { navController.navigate(Rutas.IngresoCodigo) },
            )
        }

        // --------------------------------------------------------- psicólogo
        composable(Rutas.Login) {
            val vm: LoginViewModel = viewModel(factory = LoginViewModel.factory(container))
            LoginScreen(
                viewModel = vm,
                onLoginOk = { navController.irLimpiando(Rutas.Inicio) },
                onBack = { navController.popBackStack() },
            )
        }

        rutaPsicologo(Rutas.Inicio, navController, container) {
            val vm: InicioViewModel = viewModel(factory = InicioViewModel.factory(container))
            InicioScreen(
                viewModel = vm,
                onNuevaAplicacion = { navController.navigate(Rutas.nuevaAplicacion()) },
                onMonitor = { navController.navigate(Rutas.Monitor) },
                onCatalogo = { navController.navigate(Rutas.Catalogo) },
                onHistorial = { navController.navigate(Rutas.Historial) },
            )
        }

        rutaPsicologo(Rutas.Catalogo, navController, container) {
            val vm: CatalogoViewModel = viewModel(factory = CatalogoViewModel.factory(repoPsicologo))
            CatalogoScreen(
                viewModel = vm,
                onDetalle = { navController.navigate(Rutas.detalle(it)) },
                onBack = { navController.popBackStack() },
            )
        }

        rutaPsicologo(Rutas.Detalle, navController, container, argumentoId()) { entry ->
            val id = entry.argumentoId()
            val vm: DetalleViewModel = viewModel(
                factory = DetalleViewModel.factory(repoPsicologo, container.nombreUsuarioActual, id),
            )
            DetalleScreen(
                viewModel = vm,
                onAplicar = { navController.navigate(Rutas.nuevaAplicacion(it)) },
                onBack = { navController.popBackStack() },
            )
        }

        rutaPsicologo(
            Rutas.NuevaAplicacion,
            navController,
            container,
            listOf(
                navArgument(Rutas.ARG_INSTRUMENTO) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
            ),
        ) { entry ->
            val instrumentoInicial = entry.arguments?.getString(Rutas.ARG_INSTRUMENTO)
            val vm: NuevaAplicacionViewModel = viewModel(
                factory = NuevaAplicacionViewModel.factory(repoPsicologo, container.nombreUsuarioActual, instrumentoInicial),
            )
            NuevaAplicacionScreen(
                viewModel = vm,
                onCreada = { navController.navigate(Rutas.codigo(it)) },
                onBack = { navController.popBackStack() },
            )
        }

        rutaPsicologo(Rutas.Codigo, navController, container, argumentoId()) { entry ->
            val vm: CodigoViewModel = viewModel(factory = CodigoViewModel.factory(repoPsicologo, entry.argumentoId()))
            CodigoScreen(
                viewModel = vm,
                onMonitor = { navController.navigate(Rutas.Monitor) },
                onBack = { navController.popBackStack() },
            )
        }

        rutaPsicologo(Rutas.Monitor, navController, container) {
            val vm: MonitorViewModel = viewModel(factory = MonitorViewModel.factory(repoPsicologo))
            MonitorScreen(
                viewModel = vm,
                onRevision = { navController.navigate(Rutas.revision(it)) },
                onCodigo = { navController.navigate(Rutas.codigo(it)) },
                onBack = { navController.popBackStack() },
            )
        }

        rutaPsicologo(Rutas.Revision, navController, container, argumentoId()) { entry ->
            val vm: RevisionViewModel = viewModel(
                factory = RevisionViewModel.factory(repoPsicologo, container.nombreUsuarioActual, entry.argumentoId()),
            )
            RevisionScreen(
                viewModel = vm,
                onObservacion = { navController.navigate(Rutas.observacion(it)) },
                onBack = { navController.popBackStack() },
            )
        }

        rutaPsicologo(Rutas.Observacion, navController, container, argumentoId()) { entry ->
            val vm: ObservacionViewModel = viewModel(
                factory = ObservacionViewModel.factory(repoPsicologo, container.nombreUsuarioActual, entry.argumentoId()),
            )
            ObservacionScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() },
            )
        }

        rutaPsicologo(Rutas.Historial, navController, container) {
            val vm: HistorialViewModel = viewModel(factory = HistorialViewModel.factory(repoPsicologo))
            HistorialScreen(
                viewModel = vm,
                onAuditoria = { navController.navigate(Rutas.Auditoria) },
                onBack = { navController.popBackStack() },
            )
        }

        rutaPsicologo(Rutas.Auditoria, navController, container) {
            val vm: AuditoriaViewModel = viewModel(factory = AuditoriaViewModel.factory(repoPsicologo))
            AuditoriaScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() },
            )
        }

        // --------------------------------------------------------- estudiante
        composable(Rutas.IngresoCodigo) {
            val vm: IngresoViewModel = viewModel(factory = IngresoViewModel.factory(repoEstudiante))
            IngresoScreen(
                viewModel = vm,
                onEntrar = { navController.navigate(Rutas.instrucciones(it)) },
                onBack = { navController.popBackStack() },
            )
        }

        composable(Rutas.Instrucciones, arguments = argumentoId()) { entry ->
            val vm: InstruccionesViewModel = viewModel(
                factory = InstruccionesViewModel.factory(repoEstudiante, entry.argumentoId()),
            )
            InstruccionesScreen(
                viewModel = vm,
                // Se quitan las instrucciones de la pila: el código ya se consumió al comenzar.
                onComenzar = { id ->
                    navController.navigate(Rutas.preguntas(id)) {
                        popUpTo(Rutas.IngresoCodigo)
                    }
                },
                onVolver = { navController.popBackStack(Rutas.IngresoCodigo, inclusive = false) },
            )
        }

        composable(Rutas.Preguntas, arguments = argumentoId()) { entry ->
            val vm: PreguntasViewModel = viewModel(
                factory = PreguntasViewModel.factory(repoEstudiante, entry.argumentoId()),
            )
            PreguntasScreen(
                viewModel = vm,
                onFinalizada = {
                    navController.navigate(Rutas.Finalizacion) {
                        popUpTo(Rutas.Bienvenida)
                    }
                },
                onVolver = { navController.popBackStack(Rutas.IngresoCodigo, inclusive = false) },
            )
        }

        composable(Rutas.Finalizacion) {
            FinalizacionScreen(onSalir = { navController.irLimpiando(Rutas.Bienvenida) })
        }
    }
}

/** Navega a [ruta] vaciando toda la pila (el botón «atrás» sale de la app). */
private fun NavController.irLimpiando(ruta: String) {
    navigate(ruta) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}

private fun argumentoId(): List<NamedNavArgument> =
    listOf(navArgument(Rutas.ARG_ID) { type = NavType.StringType })

private fun NavBackStackEntry.argumentoId(): String = arguments?.getString(Rutas.ARG_ID).orEmpty()

/**
 * Ruta protegida del psicólogo: si no hay usuario con sesión (nunca inició sesión, cerró sesión,
 * o la app se reinició y la pantalla se restauró sola) se vuelve a la verificación de sesión.
 */
private fun NavGraphBuilder.rutaPsicologo(
    ruta: String,
    navController: NavController,
    container: AppContainer,
    arguments: List<NamedNavArgument> = emptyList(),
    contenido: @Composable (NavBackStackEntry) -> Unit,
) {
    composable(ruta, arguments = arguments) { entry ->
        val usuario by container.usuarioActual.collectAsState()
        if (usuario == null) {
            LaunchedEffect(Unit) { navController.irLimpiando(Rutas.Verificacion) }
        } else {
            contenido(entry)
        }
    }
}
