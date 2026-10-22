package com.psicoevalua.mpaz

import android.app.Application
import com.psicoevalua.mpaz.di.AppContainer

class MpazApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
