package com.psicoevalua.mpaz.ui.psicologo.codigo

import android.content.ClipData
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.psicoevalua.mpaz.core.formatoHora
import com.psicoevalua.mpaz.domain.model.EstadoAplicacion
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.ChipEstado
import com.psicoevalua.mpaz.ui.componentes.PantallaBase
import com.psicoevalua.mpaz.ui.componentes.VarianteBoton
import com.psicoevalua.mpaz.ui.theme.Spacing
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun CodigoScreen(vm: CodigoViewModel, onVolver: () -> Unit, onMonitor: () -> Unit) {
    val s by vm.estado.collectAsState()
    val contexto = LocalContext.current
    val portapapeles = LocalClipboard.current
    val scope = rememberCoroutineScope()

    // Para detectar cuándo vence el código mientras la pantalla está abierta
    var ahora by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(5_000)
            ahora = System.currentTimeMillis()
        }
    }

    PantallaBase("Código de acceso", onVolver = onVolver) {
        val vista = s.vista
        if (vista == null) {
            Text("Cargando…")
            return@PantallaBase
        }
        val app = vista.aplicacion
        val sinCodigo = app.codigo.isBlank()
        val vencido = !sinCodigo && ahora > app.venceEn
        val puedeGenerar = app.estado == EstadoAplicacion.PENDIENTE && (sinCodigo || vencido)

        Text(
            "${vista.instrumento.nombre} · ${vista.estudiante.id}",
            style = MaterialTheme.typography.titleMedium
        )

        if (!sinCodigo) {
            // El código es lo más importante de la pantalla: grande, en el color de marca y con aire entre letras.
            Surface(
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    app.codigo,
                    modifier = Modifier.padding(vertical = Spacing.lg, horizontal = Spacing.md),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.displayMedium.copy(letterSpacing = 4.sp),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Estado:", style = MaterialTheme.typography.bodyLarge)
            ChipEstado(app.estado)
        }

        when {
            sinCodigo ->
                Text(
                    "Por seguridad, el código no se puede volver a mostrar. Genera uno nuevo para el estudiante.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            vencido ->
                Text(
                    "El código venció a las ${app.venceEn.formatoHora()}.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error
                )
            else ->
                Text(
                    "Vence a las ${app.venceEn.formatoHora()} (30 min) · un solo uso.",
                    style = MaterialTheme.typography.bodyLarge
                )
        }

        s.error?.let {
            Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
        }

        if (puedeGenerar) {
            BotonGrande(
                texto = if (s.generando) "Generando…" else "Generar nuevo código",
                onClick = { vm.renovar() },
                enabled = !s.generando
            )
        } else if (!sinCodigo && !vencido) {
            BotonGrande("Copiar código", onClick = {
                scope.launch {
                    portapapeles.setClipEntry(ClipEntry(ClipData.newPlainText("codigo", app.codigo)))
                }
                Toast.makeText(contexto, "Código copiado", Toast.LENGTH_SHORT).show()
            })
        }

        BotonGrande("Ir al monitor", onMonitor, variante = VarianteBoton.SECUNDARIO)
    }
}
