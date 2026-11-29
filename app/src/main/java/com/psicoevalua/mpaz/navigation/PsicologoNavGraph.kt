package com.psicoevalua.mpaz.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.psicoevalua.mpaz.di.AppContainer
import com.psicoevalua.mpaz.ui.psicologo.auditoria.AuditoriaScreen
import com.psicoevalua.mpaz.ui.psicologo.auditoria.AuditoriaViewModel
import com.psicoevalua.mpaz.ui.psicologo.catalogo.CatalogoScreen
import com.psicoevalua.mpaz.ui.psicologo.catalogo.CatalogoViewModel
import com.psicoevalua.mpaz.ui.psicologo.codigo.CodigoScreen
import com.psicoevalua.mpaz.ui.psicologo.codigo.CodigoViewModel
import com.psicoevalua.mpaz.ui.psicologo.detalle.DetalleScreen
import com.psicoevalua.mpaz.ui.psicologo.detalle.DetalleViewModel
import com.psicoevalua.mpaz.ui.psicologo.formulario.FormularioInstrumentoScreen
import com.psicoevalua.mpaz.ui.psicologo.formulario.FormularioInstrumentoViewModel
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
import com.psicoevalua.mpaz.ui.psicologo.perfil.PerfilScreen
import com.psicoevalua.mpaz.ui.psicologo.perfil.PerfilViewModel
import com.psicoevalua.mpaz.ui.psicologo.resumen.ResumenScreen
import com.psicoevalua.mpaz.ui.psicologo.resumen.ResumenViewModel
import com.psicoevalua.mpaz.ui.psicologo.revision.RevisionScreen
import com.psicoevalua.mpaz.ui.psicologo.revision.RevisionViewModel

/**
 * Pantallas 02 a 12 del psicólogo. Se registra en MpazNavHost con:
 *     psicologoGraph(navController, container)
 * Las rutas de resultados (Revision, Observacion) solo existen aquí: el estudiante nunca llega a ellas.
 */
fun NavGraphBuilder.psicologoGraph(nav: NavHostController, container: AppContainer) {
    val repo = container.repositorioPsicologo
    val idEntero = { nombre: String -> listOf(navArgument(nombre) { type = NavType.IntType }) }

    // 02 · Login (único sin protección: aquí se inicia la sesión)
    composable(Rutas.LOGIN) {
        val vm = crearVm {
            LoginViewModel(
                container.usuarioDao, container.passwordHasher, container.sessionManager,
                repo, container::asegurarSemilla
            )
        }
        LoginScreen(vm, onVolver = { nav.popBackStack() }, onExito = { nav.irLimpiando(Rutas.INICIO) })
    }

    // 03 · Inicio
    composable(Rutas.INICIO) {
        Protegida(container, nav) {
            val vm = crearVm { InicioViewModel(repo, container.sessionManager) }
            InicioScreen(
                vm,
                onNueva = { nav.navigate(Rutas.nuevaAplicacion()) },
                onCatalogo = { nav.navigate(Rutas.CATALOGO) },
                onMonitor = { nav.navigate(Rutas.MONITOR) },
                onHistorial = { nav.navigate(Rutas.HISTORIAL) },
                onResumen = { nav.navigate(Rutas.RESUMEN) },
                onPerfil = { nav.navigate(Rutas.PERFIL_PSICOLOGO) },
                onAuditoria = { nav.navigate(Rutas.AUDITORIA) },
                onSesionCerrada = { nav.irLimpiando(Rutas.BIENVENIDA) }
            )
        }
    }

    // 04 · Catálogo
    composable(Rutas.CATALOGO) {
        Protegida(container, nav) {
            val vm = crearVm { CatalogoViewModel(repo) }
            CatalogoScreen(
                vm,
                onVolver = { nav.popBackStack() },
                onDetalle = { nav.navigate(Rutas.detalle(it)) },
                onNuevo = { nav.navigate(Rutas.formularioInstrumento()) }
            )
        }
    }

    // 05 · Detalle de instrumento
    composable(Rutas.DETALLE, arguments = idEntero("id")) { entry ->
        val id = entry.arguments?.getInt("id") ?: -1
        Protegida(container, nav) {
            val vm = crearVm { DetalleViewModel(repo, id) }
            DetalleScreen(
                vm,
                onVolver = { nav.popBackStack() },
                onAplicar = { nav.navigate(Rutas.nuevaAplicacion(it)) },
                onEditar = { nav.navigate(Rutas.formularioInstrumento(it)) }
            )
        }
    }

        // Formulario de instrumento (crear o editar)
        composable(
            Rutas.FORMULARIO_INSTRUMENTO,
            arguments = listOf(navArgument("instrumentoId") { type = NavType.IntType; defaultValue = -1 })
        ) { entry ->
            val id = entry.arguments?.getInt("instrumentoId")?.takeIf { it >= 0 }
            Protegida(container, nav) {
                val vm = crearVm { FormularioInstrumentoViewModel(repo, id) }
                FormularioInstrumentoScreen(
                    vm,
                    onVolver = { nav.popBackStack() },
                    onGuardado = { nav.popBackStack() }
                )
            }
        }

    // 06 · Nueva aplicación (instrumentoId opcional)
    composable(
        Rutas.NUEVA_APLICACION,
        arguments = listOf(navArgument("instrumentoId") { type = NavType.IntType; defaultValue = -1 })
    ) { entry ->
        val inicial = entry.arguments?.getInt("instrumentoId")?.takeIf { it >= 0 }
        Protegida(container, nav) {
            val vm = crearVm { NuevaAplicacionViewModel(repo, inicial) }
            NuevaAplicacionScreen(
                vm,
                onVolver = { nav.popBackStack() },
                onCreada = { id ->
                    nav.navigate(Rutas.codigo(id)) { popUpTo(Rutas.NUEVA_APLICACION) { inclusive = true } }
                }
            )
        }
    }

    // 07 · Código temporal
    composable(Rutas.CODIGO, arguments = idEntero("id")) { entry ->
        val id = entry.arguments?.getInt("id") ?: -1
        Protegida(container, nav) {
            val vm = crearVm { CodigoViewModel(repo, id) }
            CodigoScreen(
                vm,
                onVolver = { nav.popBackStack() },
                onMonitor = { nav.navigate(Rutas.MONITOR) { popUpTo(Rutas.INICIO) } }
            )
        }
    }

    // 08 · Monitor de aplicaciones
    composable(Rutas.MONITOR) {
        Protegida(container, nav) {
            val vm = crearVm { MonitorViewModel(repo) }
            MonitorScreen(
                vm,
                onVolver = { nav.popBackStack() },
                onVerCodigo = { nav.navigate(Rutas.codigo(it)) },
                onRevisar = { nav.navigate(Rutas.revision(it)) }
            )
        }
    }

    // 09 · Respuestas y puntaje
    composable(Rutas.REVISION, arguments = idEntero("id")) { entry ->
        val id = entry.arguments?.getInt("id") ?: -1
        Protegida(container, nav) {
            val vm = crearVm { RevisionViewModel(repo, id) }
            RevisionScreen(vm, onVolver = { nav.popBackStack() }, onObservacion = { nav.navigate(Rutas.observacion(id)) })
        }
    }

    // 10 · Observación
    composable(Rutas.OBSERVACION, arguments = idEntero("id")) { entry ->
        val id = entry.arguments?.getInt("id") ?: -1
        Protegida(container, nav) {
            val vm = crearVm { ObservacionViewModel(repo, id) }
            ObservacionScreen(vm, onVolver = { nav.popBackStack() }, onGuardada = { nav.popBackStack() })
        }
    }

    // 11 · Historial
    composable(Rutas.HISTORIAL) {
        Protegida(container, nav) {
            val vm = crearVm { HistorialViewModel(repo) }
            HistorialScreen(vm, onVolver = { nav.popBackStack() }, onRevisar = { nav.navigate(Rutas.revision(it)) })
        }
    }

    // Resumen de resultados
    composable(Rutas.RESUMEN) {
        Protegida(container, nav) {
            val vm = crearVm { ResumenViewModel(repo) }
            ResumenScreen(vm, onVolver = { nav.popBackStack() })
        }
    }

    // Perfil del psicólogo
    composable(Rutas.PERFIL_PSICOLOGO) {
        Protegida(container, nav) {
            val vm = crearVm { PerfilViewModel(repo, container.sessionManager) }
            PerfilScreen(
                vm,
                onVolver = { nav.popBackStack() },
                onSesionCerrada = { nav.irLimpiando(Rutas.BIENVENIDA) }
            )
        }
    }

    // 12 · Registro de auditoría
    composable(Rutas.AUDITORIA) {
        Protegida(container, nav) {
            val vm = crearVm { AuditoriaViewModel(repo) }
            AuditoriaScreen(vm, onVolver = { nav.popBackStack() })
        }
    }
}

/** Protección por rol: sin psicólogo con sesión abierta, vuelve al login. */
@Composable
internal fun Protegida(container: AppContainer, nav: NavHostController, contenido: @Composable () -> Unit) {
    val hayPsicologo = remember { container.repositorioPsicologo.usuarioActivo.value != null }
    if (hayPsicologo) {
        contenido()
    } else {
        LaunchedEffect(Unit) { nav.irLimpiando(Rutas.LOGIN) }
    }
}

@Composable
internal inline fun <reified VM : ViewModel> crearVm(crossinline fabrica: () -> VM): VM =
    viewModel<VM>(factory = viewModelFactory { initializer { fabrica() } })

/** Navega a [ruta] borrando toda la pila anterior. */
fun NavHostController.irLimpiando(ruta: String) {
    navigate(ruta) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}
