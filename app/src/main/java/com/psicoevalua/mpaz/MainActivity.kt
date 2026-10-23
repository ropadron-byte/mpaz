package com.psicoevalua.mpaz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.psicoevalua.mpaz.navigation.MpazNavHost
import com.psicoevalua.mpaz.ui.theme.MpazTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as MpazApplication).container
        setContent {
            MpazTheme {
                MpazNavHost(container)
            }
        }
    }
}
