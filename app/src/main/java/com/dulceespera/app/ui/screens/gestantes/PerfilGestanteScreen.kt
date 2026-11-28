package com.dulceespera.app.ui.screens.gestantes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.dulceespera.app.ui.components.*
import com.dulceespera.app.ui.theme.*
import com.dulceespera.app.viewmodel.GestanteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilGestanteScreen(
    navController: NavController,
    dni: String,
    viewModel: GestanteViewModel = hiltViewModel()
) {
    val gestante by viewModel.gestanteDetalle.collectAsStateWithLifecycle()

    LaunchedEffect(dni) {
        viewModel.cargarGestanteDetalle(dni)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        gestante?.nombreCompleto ?: "Perfil de gestante",
                        style   = MaterialTheme.typography.displaySmall.copy(
                            fontWeight = FontWeight.Bold),
                        color   = Blanco,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, "Volver", tint = Blanco)
                    }
                },
                actions = {
                    IconButton(onClick = { /* TODO: editar */ }) {
                        Icon(Icons.Filled.Edit, "Editar", tint = Blanco)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AzulOscuro)
            )
        },
        containerColor = GrisClaro
    ) { padding ->

        if (gestante == null) {
            Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) {
                CircularProgressIndicator(color = AzulMedio)
            }
            return@Scaffold
        }

        val g = gestante!!

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ── Card header con semáforo ───────────────────────────
            DulceEsperaCard {
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(56.dp),
                        shape    = androidx.compose.foundation.shape.CircleShape,
                        color    = colorDeRiesgo(g.riesgoClinico).copy(alpha = 0.15f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(g.iniciales,
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontWeight = FontWeight.Bold),
                                color = colorDeRiesgo(g.riesgoClinico))
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(g.nombreCompleto,
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontWeight = FontWeight.Bold),
                            color = AzulOscuro)
                        Text("DNI ${g.dni}",
                            style = MaterialTheme.typography.bodySmall,
                            color = GrisNeutro)
                    }
                    SemaforoDoble(riesgo = g.riesgoClinico, cumplimiento = g.cumplimientoControl)
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RiesgoClinicoBadge(g.riesgoClinico)
                }
            }

            // ── Datos obstétricos ─────────────────────────────────
            DulceEsperaCard {
                SeccionHeader("Datos obstétricos")
                Spacer(Modifier.height(12.dp))
                DatoClinico("Edad gestacional",    "${g.edadGestacional} semanas", Icons.Filled.Timeline)
                DividerSutil()
                DatoClinico("FUR",                 g.fur,                Icons.Filled.CalendarToday)
                DividerSutil()
                DatoClinico("Fecha probable parto",g.fechaProbableParto.ifBlank { "—" }, Icons.Filled.Event)
                DividerSutil()
                DatoClinico("Controles realizados","${g.numeroControles}", Icons.Filled.CheckCircle)
                DividerSutil()
                DatoClinico("Último control",      g.ultimoControl.ifBlank { "—" },   Icons.Filled.History)
                DividerSutil()
                DatoClinico("Próximo control",     g.proximoControl.ifBlank { "—" },  Icons.Filled.Schedule,
                    colorValor = if (g.cumplimientoControl.name == "VENCIDO") RojoRiesgo else AzulOscuro)
            }

            // ── Datos personales ──────────────────────────────────
            DulceEsperaCard {
                SeccionHeader("Datos personales")
                Spacer(Modifier.height(12.dp))
                DatoClinico("Teléfono",        g.telefono.ifBlank { "—" }, Icons.Filled.Phone)
                DividerSutil()
                DatoClinico("Dirección",       g.direccion.ifBlank { "—" }, Icons.Filled.Home)
                DividerSutil()
                DatoClinico("Establecimiento", g.establecimiento.ifBlank { "—" }, Icons.Filled.LocalHospital)
            }

            // ── Acciones rápidas ──────────────────────────────────
            DulceEsperaCard {
                SeccionHeader("Acciones")
                Spacer(Modifier.height(8.dp))
                BotonPrimario(
                    texto   = "Registrar control prenatal",
                    onClick = { /* TODO: navController.navigate(Screen.RegistrarControl.withDni(g.dni)) */ },
                    icono   = Icons.Filled.Add
                )
                Spacer(Modifier.height(8.dp))
                BotonSecundario(
                    texto   = "Ver historial de controles",
                    onClick = { /* TODO */ },
                    icono   = Icons.Filled.History
                )
            }
        }
    }
}

@Composable
private fun DatoClinico(
    etiqueta: String,
    valor: String,
    icono: ImageVector,
    colorValor: androidx.compose.ui.graphics.Color = AzulOscuro
) {
    Row(
        modifier              = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icono, null, tint = AzulMedio, modifier = Modifier.size(18.dp))
        Text(etiqueta,
            style    = MaterialTheme.typography.bodyMedium,
            color    = GrisNeutro,
            modifier = Modifier.weight(1f))
        Text(valor,
            style      = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color      = colorValor)
    }
}
