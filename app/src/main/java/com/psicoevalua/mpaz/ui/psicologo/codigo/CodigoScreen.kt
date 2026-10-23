package com.psicoevalua.mpaz.ui.psicologo.codigo

import android.content.ClipData
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.psicoevalua.mpaz.core.formatoHora
import com.psicoevalua.mpaz.domain.model.EstadoAplicacion
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.ChipEstado
import com.psicoevalua.mpaz.ui.componentes.PantallaBase
import com.psicoevalua.mpaz.ui.componentes.VarianteBoton
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun CodigoScreen(vm: CodigoViewModel, onVolver: () -> Unit, onMonitor: () -> Unit) {
    val v by vm.vista.collectAsState()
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
        val vista = v
        if (vista == null) {
            Text("Cargando…")
            return@PantallaBase
        }
        val app = vista.aplicacion
        val vencido = app.estado == EstadoAplicacion.PENDIENTE && ahora > app.venceEn

        Text(
            "${vista.instrumento.nombre} · ${vista.estudiante.id}",
            style = MaterialTheme.typography.titleMedium
        )
        Surface(
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
            color = Color.Transparent,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                app.codigo,
                modifier = Modifier.padding(20.dp),
                textAlign = TextAlign.Center,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                letterSpacing = 3.sp
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Estado:")
            ChipEstado(app.estado)
        }
        Text(
            if (vencido) "El código venció a las ${app.venceEn.formatoHora()}."
            else "Vence a las ${app.venceEn.formatoHora()} (30 min) · un solo uso.",
            color = if (vencido) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
        )

        if (vencido) {
            BotonGrande("Generar nuevo código", onClick = { vm.renovar() })
        } else {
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
