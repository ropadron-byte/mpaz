package com.psicoevalua.mpaz.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.psicoevalua.mpaz.di.AppContainer
import com.psicoevalua.mpaz.ui.estudiante.finalizacion.FinalizacionScreen
import com.psicoevalua.mpaz.ui.estudiante.finalizacion.FinalizacionViewModel
import com.psicoevalua.mpaz.ui.estudiante.ingreso.IngresoScreen
import com.psicoevalua.mpaz.ui.estudiante.ingreso.IngresoViewModel
import com.psicoevalua.mpaz.ui.estudiante.instrucciones.InstruccionesScreen
import com.psicoevalua.mpaz.ui.estudiante.instrucciones.InstruccionesViewModel
import com.psicoevalua.mpaz.ui.estudiante.preguntas.PreguntasScreen
import com.psicoevalua.mpaz.ui.estudiante.preguntas.PreguntasViewModel

/**
 * Pantallas 13 a 17 del estudiante. Usa SOLO RepositorioEstudiante (sin acceso a respuestas, puntajes
 * ni observaciones) y no registra ninguna ruta de resultados: el estudiante nunca llega a ellas.
 * Sin sesión guardada: el acceso es temporal y termina al finalizar.
 */
fun NavGraphBuilder.estudianteGraph(nav: NavHostController, container: AppContainer) {
    val repo = container.repositorioEstudiante
    val idEntero = listOf(navArgument("id") { type = NavType.IntType })

    // 13/14 · Ingreso con código
    composable(Rutas.INGRESO_CODIGO) {
        val vm = crearVm { IngresoViewModel(repo, container.codigoGenerator) }
        IngresoScreen(
            vm,
            onVolver = { nav.popBackStack() },
            onValido = { id -> nav.navigate(Rutas.instrucciones(id)) }
        )
    }

    // 15 · Instrucciones
    composable(Rutas.INSTRUCCIONES, arguments = idEntero) { entry ->
        val id = entry.arguments?.getInt("id") ?: -1
        val vm = crearVm { InstruccionesViewModel(repo, id) }
        InstruccionesScreen(
            vm,
            onVolver = { nav.popBackStack() },
            // Quita Instrucciones de la pila: no se puede volver a «Comenzar» una aplicación ya iniciada
            onComenzar = { nav.navigate(Rutas.pregunta(id)) { popUpTo(Rutas.INSTRUCCIONES) { inclusive = true } } }
        )
    }

    // 16 · Preguntas (una sola ruta; la pregunta actual vive en el ViewModel)
    composable(Rutas.PREGUNTA, arguments = idEntero) { entry ->
        val id = entry.arguments?.getInt("id") ?: -1
        val vm = crearVm { PreguntasViewModel(repo, id) }
        PreguntasScreen(
            vm,
            onFinalizada = { nav.irLimpiando(Rutas.FINALIZACION) },
            onSalir = { nav.irLimpiando(Rutas.BIENVENIDA) }
        )
    }

    // 17 · Finalización (sin resultados)
    composable(Rutas.FINALIZACION) {
        val vm = crearVm { FinalizacionViewModel() }
        FinalizacionScreen(vm, onSalir = { nav.irLimpiando(Rutas.BIENVENIDA) })
    }
}
