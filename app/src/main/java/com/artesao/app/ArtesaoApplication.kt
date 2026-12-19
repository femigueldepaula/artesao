package com.artesao.app

import android.app.Application
import com.artesao.app.di.AppContainer
import com.artesao.app.di.DefaultAppContainer

class ArtesaoApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
        container.backupManager.iniciarMonitoramentoAutomatico()
    }
}
