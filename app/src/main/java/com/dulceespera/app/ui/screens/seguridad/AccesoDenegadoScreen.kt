package com.dulceespera.app.ui.screens.seguridad

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Block
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dulceespera.app.ui.components.BotonPrimario
import com.dulceespera.app.ui.theme.*

/** Pantalla mostrada cuando el rol del usuario no autoriza el recurso solicitado. */
@Composable
fun AccesoDenegadoScreen(onVolver: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Filled.Block, null, tint = RojoRiesgo, modifier = Modifier.size(64.dp))
        Spacer(Modifier.height(16.dp))
        Text("Acceso denegado",
            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
            color = RojoRiesgoTexto)
        Spacer(Modifier.height(8.dp))
        Text("Tu rol no tiene permiso para esta función. El intento quedó registrado en la bitácora de auditoría.",
            style = MaterialTheme.typography.bodyMedium, color = GrisNeutro, textAlign = TextAlign.Center)
        Spacer(Modifier.height(24.dp))
        BotonPrimario("Volver", onVolver, icono = Icons.Filled.ArrowBack)
    }
}
