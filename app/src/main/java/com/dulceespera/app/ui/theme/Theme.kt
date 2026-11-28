package com.dulceespera.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary             = AzulMedio,
    onPrimary           = Blanco,
    primaryContainer    = AzulClaro,
    onPrimaryContainer  = AzulOscuro,
    secondary           = AzulOscuro,
    onSecondary         = Blanco,
    secondaryContainer  = AzulClaro,
    onSecondaryContainer= AzulOscuro,
    tertiary            = NaranjaRiesgo,
    onTertiary          = Blanco,
    tertiaryContainer   = NaranjaFondo,
    onTertiaryContainer = NaranjaRiesgoTexto,
    error               = RojoRiesgo,
    onError             = Blanco,
    errorContainer      = RojoFondo,
    onErrorContainer    = RojoRiesgoTexto,
    background          = GrisClaro,
    onBackground        = Color(0xFF1C1B1F),
    surface             = Blanco,
    onSurface           = Color(0xFF1C1B1F),
    surfaceVariant      = AzulClaro,
    onSurfaceVariant    = GrisNeutro,
    outline             = GrisNeutro,
    outlineVariant      = Color(0xFFCACACA),
    inverseSurface      = AzulOscuro,
    inverseOnSurface    = Blanco,
    inversePrimary      = AzulClaro,
)

private val DarkColorScheme = darkColorScheme(
    primary             = AzulMedioDark,
    onPrimary           = Color(0xFF003060),
    primaryContainer    = AzulOscuro,
    onPrimaryContainer  = AzulClaro,
    background          = FondoDark,
    onBackground        = Color(0xFFE3E2E6),
    surface             = SuperficieDark,
    onSurface           = Color(0xFFE3E2E6),
    surfaceVariant      = Color(0xFF1C2A3A),
    onSurfaceVariant    = GrisNeutroDark,
    outline             = GrisNeutroDark,
)

@Composable
fun DulceEsperaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = if (darkTheme) FondoDark.toArgb() else AzulOscuro.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography  = DulceEsperaTypography,
        shapes      = DulceEsperaShapes,
        content     = content
    )
}
