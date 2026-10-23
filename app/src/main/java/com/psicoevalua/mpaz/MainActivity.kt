package com.psicoevalua.mpaz

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.psicoevalua.mpaz.navigation.MpazNavHost
import com.psicoevalua.mpaz.ui.theme.MpazTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // La barra superior es oscura en modo claro (Tinta) y en modo oscuro (superficie oscura),
        // así que los íconos de la barra de estado van siempre en blanco para que se lean.
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        val container = (application as MpazApplication).container
        setContent {
            MpazTheme {
                MpazNavHost(container)
            }
        }
    }
}
