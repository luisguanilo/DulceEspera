package com.dulceespera.app

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.dulceespera.app.security.GestorSesion
import com.dulceespera.app.ui.navigation.DulceEsperaNavGraph
import com.dulceespera.app.ui.theme.DulceEsperaTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var gestorSesion: GestorSesion

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Impide capturas de pantalla y la vista previa en "recientes" en la versión release
        // (ISO/IEC 27002:2022 – 7.7 y 8.12). En depuración se permite para documentar evidencias.
        if (BuildConfig.BLOQUEAR_CAPTURAS) {
            window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        }
        enableEdgeToEdge()
        setContent {
            DulceEsperaTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    DulceEsperaNavGraph(navController = navController)
                }
            }
        }
    }

    /** Cada toque o tecla renueva el temporizador de inactividad de la sesión. */
    override fun onUserInteraction() {
        super.onUserInteraction()
        gestorSesion.registrarActividad()
    }
}
