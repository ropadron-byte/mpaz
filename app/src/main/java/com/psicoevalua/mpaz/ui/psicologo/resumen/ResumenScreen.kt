package com.psicoevalua.mpaz.ui.psicologo.resumen

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.psicoevalua.mpaz.ui.componentes.PantallaBase
import com.psicoevalua.mpaz.ui.componentes.Tarjeta

@Composable
fun ResumenScreen(vm: ResumenViewModel, onVolver: () -> Unit) {
    val lista by vm.resumen.collectAsState()
    val cargando by vm.cargando.collectAsState()
    val error by vm.error.collectAsState()

    PantallaBase("Resumen de resultados", subtitulo = "Aplicaciones finalizadas", onVolver = onVolver) {
        if (cargando) {
            CircularProgressIndicator()
            Text("Calculando resumen…")
        }
        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }
        if (!cargando && lista.isEmpty() && error == null) {
            Text(
                "Aún no hay aplicaciones finalizadas para resumir.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        lista.forEach { r ->
            Tarjeta {
                Text(r.nombre, style = MaterialTheme.typography.titleMedium)
                Text(
                    "Finalizadas: ${r.finalizadas} · Revisadas: ${r.revisadas}",
                    style = MaterialTheme.typography.bodyMedium
                )
                if (r.promedio != null && r.maximo != null) {
                    Text(
                        "Puntaje promedio: ${"%.1f".format(r.promedio)} de ${r.maximo}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        "Rango obtenido: ${r.minimoObtenido} a ${r.maximoObtenido}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    Text(
                        "Este instrumento no calcula puntaje.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}