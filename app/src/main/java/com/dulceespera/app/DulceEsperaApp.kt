package com.dulceespera.app

import android.app.Application
import com.dulceespera.app.data.SemillaDatosDemo
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class DulceEsperaApp : Application() {

    @Inject lateinit var semillaDatosDemo: SemillaDatosDemo

    private val alcance = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        // Solo la compilación de depuración carga cuentas y gestantes sintéticas.
        if (BuildConfig.CARGAR_DATOS_DEMO) {
            alcance.launch { runCatching { semillaDatosDemo.cargar() } }
        }
    }
}
