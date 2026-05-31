package com.esteban.controldegastos

import android.app.Application
import com.esteban.controldegastos.sync.SyncWorker

class ControlDeGastosApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Programa la sincronización periódica al iniciar la app
        SyncWorker.programar(this)
    }
}
