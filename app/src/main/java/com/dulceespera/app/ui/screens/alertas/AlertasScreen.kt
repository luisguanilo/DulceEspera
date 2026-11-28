package com.dulceespera.app.ui.screens.alertas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.dulceespera.app.domain.model.Alerta
import com.dulceespera.app.domain.model.TipoAlerta
import com.dulceespera.app.ui.components.DulceEsperaCard
import com.dulceespera.app.ui.components.DividerSutil
import com.dulceespera.app.ui.components.EstadoVacio
import com.dulceespera.app.ui.screens.home.DulceEsperaBottomBar
import com.dulceespera.app.ui.theme.*

// Datos de ejemplo para Sprint 1
private val alertasEjemplo = listOf(
    Alerta("1", "12345678", "García López, Ana", TipoAlerta.ALTO_RIESGO,
        "Gestante con preeclampsia confirmada. Requiere seguimiento inmediato.",
        "10/06/2026", urgente = true),
    Alerta("2", "87654321", "Quispe Mamani, Rosa", TipoAlerta.CONTROL_VENCIDO,
        "Control prenatal vencido hace 3 semanas. Último control: 20/05/2026.",
        "08/06/2026"),
    Alerta("3", "11223344", "Torres Vega, Carmen", TipoAlerta.LABORATORIO_PENDIENTE,
        "Examen de hemoglobina pendiente del segundo trimestre.",
        "07/06/2026"),
    Alerta("4", "55667788", "Mendoza Cruz, Lucia", TipoAlerta.SUPLEMENTO_PENDIENTE,
        "Suplemento de ácido fólico y hierro no registrado este mes.",
        "06/06/2026"),
    Alerta("5", "99001122", "Ramos Flores, Maria", TipoAlerta.PARTO_PROXIMO,
        "Fecha probable de parto en 10 días. Preparar referencias necesarias.",
        "05/06/2026", urgente = true),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertasScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Alertas", style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.Bold), color = Blanco)
                },
                actions = {
                    BadgedBox(badge = {
                        Badge { Text(alertasEjemplo.count { !it.leida }.toString()) }
                    }) {
                        Icon(Icons.Filled.Notifications, null, tint = Blanco)
                    }
                    Spacer(Modifier.width(12.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AzulOscuro)
            )
        },
        bottomBar = { DulceEsperaBottomBar(navController) },
        containerColor = GrisClaro
    ) { padding ->
        if (alertasEjemplo.isEmpty()) {
            EstadoVacio(
                icono       = Icons.Filled.NotificationsNone,
                titulo      = "Sin alertas",
                descripcion = "Todas las gestantes están al día",
                modifier    = Modifier.fillMaxSize().padding(padding)
            )
        } else {
            LazyColumn(
                modifier       = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text("${alertasEjemplo.count { !it.leida }} alertas sin atender",
                        style = MaterialTheme.typography.bodySmall, color = GrisNeutro)
                    Spacer(Modifier.height(4.dp))
                }
                items(alertasEjemplo.sortedByDescending { it.urgente }, key = { it.id }) { alerta ->
                    AlertaCard(alerta)
                }
            }
        }
    }
}

@Composable
private fun AlertaCard(alerta: Alerta) {
    val colorTipo = when (alerta.tipo) {
        TipoAlerta.ALTO_RIESGO,
        TipoAlerta.CONTROL_VENCIDO -> RojoRiesgo
        TipoAlerta.PARTO_PROXIMO   -> NaranjaRiesgo
        else                       -> AmarilloRiesgo
    }
    val fondoTipo = when (alerta.tipo) {
        TipoAlerta.ALTO_RIESGO,
        TipoAlerta.CONTROL_VENCIDO -> RojoFondo
        TipoAlerta.PARTO_PROXIMO   -> NaranjaFondo
        else                       -> AmarilloFondo
    }

    DulceEsperaCard {
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment     = Alignment.Top
        ) {
            Surface(color = fondoTipo, shape = ShapeCard) {
                Icon(
                    when (alerta.tipo) {
                        TipoAlerta.ALTO_RIESGO        -> Icons.Filled.Warning
                        TipoAlerta.CONTROL_VENCIDO    -> Icons.Filled.Schedule
                        TipoAlerta.LABORATORIO_PENDIENTE -> Icons.Filled.Science
                        TipoAlerta.SUPLEMENTO_PENDIENTE  -> Icons.Filled.Medication
                        TipoAlerta.PARTO_PROXIMO      -> Icons.Filled.ChildCare
                    },
                    contentDescription = alerta.tipo.label,
                    tint     = colorTipo,
                    modifier = Modifier.padding(10.dp).size(DulceEsperaSize.IconoAlerta)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(alerta.tipo.label,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                        color = colorTipo)
                    if (alerta.urgente) {
                        Surface(color = RojoFondo, shape = ShapePill) {
                            Text("URGENTE",
                                style    = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color    = RojoRiesgoTexto,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                }
                Text(alerta.gestanteNombre,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = AzulOscuro)
                Spacer(Modifier.height(4.dp))
                Text(alerta.descripcion,
                    style = MaterialTheme.typography.bodySmall,
                    color = GrisNeutro)
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Filled.AccessTime, null,
                        tint = GrisNeutro, modifier = Modifier.size(12.dp))
                    Text(alerta.fechaCreacion,
                        style = MaterialTheme.typography.labelSmall, color = GrisNeutro)
                }
            }
        }
    }
}
