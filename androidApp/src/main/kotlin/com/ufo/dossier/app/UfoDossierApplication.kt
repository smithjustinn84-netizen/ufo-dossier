package com.ufo.dossier.app

import android.app.Application
import com.ufo.dossier.core.logging.TerminalLogger
import com.ufo.dossier.di.initKoin
import org.koin.android.ext.koin.androidContext

class UfoDossierApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@UfoDossierApplication)
        }
        TerminalLogger.i("UfoDossierApplication initialized with Koin DI")
    }
}
