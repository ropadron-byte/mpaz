package com.psicoevalua.mpaz.ui.psicologo.codigo

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.psicoevalua.mpaz.domain.model.EstadoAplicacion
import com.psicoevalua.mpaz.ui.componentes.BotonGrande
import com.psicoevalua.mpaz.ui.componentes.ChipEstado
import com.psicoevalua.mpaz.ui.componentes.FilaDato
import com.psicoevalua.mpaz.ui.componentes.Pantalla

/** Pantalla 07 · Código de acceso: código temporal, vigencia, «Copiar código» e «Ir al monitor». */
@Composable
fun CodigoScreen(
    viewModel: CodigoViewModel,
    onMonitor: () -> Unit,
    onBack: () -> Unit,
) {
    val ui by viewModel.ui.collectAsState()
    val app = ui.aplicacion
    val context = LocalContext.current
    var copiado by remember { mutableStateOf(false) }

    if (app == null) {
        Pantalla(titulo = "Código de acceso", onBack = onBack) {
            Text("No se encontró la aplicación.", style = MaterialTheme.typography.bodyLarge)
            BotonGrande(texto = "Ir al monitor", onClick = onMonitor)
        }
        return
    }

    val vigencia = when {
        app.usado -> "Ya fue usado"
        ui.segundosRestantes <= 0 -> "Venció"
        else -> "Vence en ${textoRestante(ui.segundosRestantes)}"
    }

    Pantalla(titulo = "Código de acceso", subtitulo = ui.instrumento, onBack = onBack) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = app.codigo,
                    style = MaterialTheme.typography.displaySmall,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    textAlign = TextAlign.Center,
                )
            }
        }

        Text(
            text = "$vigencia · un solo uso",
            style = MaterialTheme.typography.bodyLarge,
        )
        ChipEstado(app.estado)

        FilaDato("Estudiante", ui.estudiante)
        FilaDato("Instrumento", ui.instrumento)
        if (app.estado == EstadoAplicacion.PENDIENTE) {
            Text(
                text = "Entrega este código al estudiante. Solo funciona mientras la app siga abierta.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        BotonGrande(
            texto = if (copiado) "Copiado ✔" else "Copiar código",
            onClick = {
                val portapapeles = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                portapapeles.setPrimaryClip(ClipData.newPlainText("Código de acceso", app.codigo))
                copiado = true
            },
            secundario = true,
        )
        BotonGrande(texto = "Ir al monitor", onClick = onMonitor)
    }
}

private fun textoRestante(segundos: Long): String =
    if (segundos >= 60) "${(segundos + 59) / 60} min" else "$segundos s"
