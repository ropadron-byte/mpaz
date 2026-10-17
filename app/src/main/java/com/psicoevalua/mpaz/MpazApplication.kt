package com.psicoevalua.mpaz

import android.app.Application
import com.psicoevalua.mpaz.di.AppContainer

/** Application: crea una única instancia de [AppContainer]. Registrada en AndroidManifest. */
class MpazApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
