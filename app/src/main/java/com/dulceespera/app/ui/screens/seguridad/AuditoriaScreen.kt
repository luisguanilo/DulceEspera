package com.dulceespera.app.ui.screens.seguridad

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.dulceespera.app.data.local.entity.AuditoriaEntity
import com.dulceespera.app.data.repository.EventoAuditoria
import com.dulceespera.app.ui.components.EstadoVacio
import com.dulceespera.app.ui.theme.*
import com.dulceespera.app.viewmodel.AuditoriaViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Bitácora de auditoría (ISO/IEC 27002:2022 – 8.15 y 5.28). Solo accesible para el rol
 * ADMINISTRADOR. Muestra eventos de seguridad sin datos personales de gestantes.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuditoriaScreen(navController: NavController, viewModel: AuditoriaViewModel = hiltViewModel()) {
    val eventos by viewModel.eventos.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bitácora de auditoría",
                    style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                    color = Blanco) },
                navigationIcon = {
                    IconButton({ navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, "Volver", tint = Blanco)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AzulOscuro)
            )
        },
        containerColor = GrisClaro
    ) { padding ->
        if (eventos.isEmpty()) {
            EstadoVacio(Icons.Filled.Security, "Sin eventos registrados",
                "Los inicios de sesión, bloqueos y accesos denegados aparecerán aquí.",
                Modifier.padding(padding))
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text("Últimos ${eventos.size} eventos · sin nombres, DNI ni datos clínicos",
                        style = MaterialTheme.typography.labelMedium, color = GrisNeutro)
                }
                items(eventos, key = { it.id }) { FilaEvento(it) }
            }
        }
    }
}

private val formatoFecha = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale("es", "PE"))

@Composable
private fun FilaEvento(evento: AuditoriaEntity) {
    val (color, fondo) = when (evento.resultado) {
        "EXITO" -> VerdeRiesgoTexto to VerdeFondo
        "DENEGADO" -> RojoRiesgoTexto to RojoFondo
        else -> NaranjaRiesgoTexto to NaranjaFondo
    }
    val descripcion = EventoAuditoria.entries.firstOrNull { it.name == evento.evento }?.descripcion
        ?: evento.evento
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = ShapeCard,
        colors = CardDefaults.cardColors(containerColor = Blanco),
        elevation = CardDefaults.cardElevation(DulceEsperaElevation.Card)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(color = fondo, shape = ShapePill) {
                Text(evento.resultado, color = color,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(descripcion, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = AzulOscuro)
                Text(
                    formatoFecha.format(Date(evento.fechaHora)) +
                        (evento.usuarioId?.let { " · usuario #$it" } ?: " · usuario no identificado"),
                    style = MaterialTheme.typography.labelSmall, color = GrisNeutro
                )
                if (evento.detalle.isNotBlank()) {
                    Text(evento.detalle, style = MaterialTheme.typography.labelSmall, color = GrisNeutro)
                }
            }
        }
    }
}
