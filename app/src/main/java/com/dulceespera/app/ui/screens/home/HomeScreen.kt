package com.dulceespera.app.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.dulceespera.app.ui.components.DulceEsperaCard
import com.dulceespera.app.ui.components.DividerSutil
import com.dulceespera.app.ui.navigation.Screen
import com.dulceespera.app.ui.theme.*
import com.dulceespera.app.viewmodel.GestanteViewModel

// ── Bottom Navigation Bar (compartida en todas las pantallas main) ──

data class NavItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector,
    val iconSelected: ImageVector = icon
)

val navItems = listOf(
    NavItem(Screen.Home,      "Inicio",    Icons.Filled.Home),
    NavItem(Screen.Gestantes, "Gestantes", Icons.Filled.People),
    NavItem(Screen.Alertas,   "Alertas",   Icons.Filled.Notifications),
    NavItem(Screen.Perfil,    "Mi Perfil", Icons.Filled.Person),
)

@Composable
fun DulceEsperaBottomBar(navController: NavController) {
    val backStack by navController.currentBackStackEntryAsState()
    val rutaActual = backStack?.destination?.route

    NavigationBar(
        containerColor = Blanco,
        tonalElevation = 4.dp
    ) {
        navItems.forEach { item ->
            val seleccionado = rutaActual == item.screen.route
            NavigationBarItem(
                selected = seleccionado,
                onClick  = {
                    if (!seleccionado) {
                        navController.navigate(item.screen.route) {
                            popUpTo(Screen.Home.route) { saveState = true }
                            launchSingleTop = true
                            restoreState    = true
                        }
                    }
                },
                icon  = {
                    Icon(item.icon, contentDescription = item.label,
                        modifier = Modifier.size(DulceEsperaSize.IconoNav))
                },
                label = { Text(item.label, style = MaterialTheme.typography.labelSmall) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor   = AzulMedio,
                    selectedTextColor   = AzulMedio,
                    unselectedIconColor = GrisNeutro,
                    unselectedTextColor = GrisNeutro,
                    indicatorColor      = AzulClaro
                )
            )
        }
    }
}

// ── HomeScreen ───────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: GestanteViewModel = hiltViewModel()
) {
    val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("DulceEspera",
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontWeight = FontWeight.Bold),
                            color = Blanco)
                        Text("Bienvenido, Dr/a.",
                            style = MaterialTheme.typography.labelSmall,
                            color = Blanco.copy(alpha = 0.8f))
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.Alertas.route) }) {
                        BadgedBox(badge = {
                            if (dashboardState.altoRiesgo > 0)
                                Badge { Text(dashboardState.altoRiesgo.toString()) }
                        }) {
                            Icon(Icons.Filled.Notifications, "Alertas", tint = Blanco)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AzulOscuro)
            )
        },
        bottomBar = { DulceEsperaBottomBar(navController) },
        containerColor = GrisClaro,
        floatingActionButton = {
            FloatingActionButton(
                onClick          = { navController.navigate(Screen.RegistrarGestante.route) },
                containerColor   = AzulMedio,
                contentColor     = Blanco
            ) {
                Icon(Icons.Filled.Add, "Registrar gestante",
                    modifier = Modifier.size(DulceEsperaSize.IconoDestacado))
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── Encabezado ─────────────────────────────────────────
            Text("Resumen del día",
                style = MaterialTheme.typography.displaySmall,
                color = AzulOscuro)

            // ── Tarjetas KPI ───────────────────────────────────────
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                KpiCard(
                    modifier = Modifier.weight(1f),
                    valor    = dashboardState.totalGestantes.toString(),
                    etiqueta = "Gestantes\nregistradas",
                    color    = AzulMedio,
                    icono    = Icons.Filled.People
                )
                KpiCard(
                    modifier = Modifier.weight(1f),
                    valor    = dashboardState.altoRiesgo.toString(),
                    etiqueta = "Alto\nriesgo",
                    color    = RojoRiesgo,
                    icono    = Icons.Filled.Warning
                )
                KpiCard(
                    modifier = Modifier.weight(1f),
                    valor    = dashboardState.controlVencido.toString(),
                    etiqueta = "Control\nvencido",
                    color    = NaranjaRiesgo,
                    icono    = Icons.Filled.Schedule
                )
            }

            // ── Acceso rápido ──────────────────────────────────────
            Text("Acceso rápido",
                style = MaterialTheme.typography.displaySmall,
                color = AzulOscuro)

            DulceEsperaCard {
                AccesoRapidoItem(
                    icono      = Icons.Filled.People,
                    titulo     = "Ver todas las gestantes",
                    subtitulo  = "${dashboardState.totalGestantes} registradas",
                    colorIcono = AzulMedio,
                    onClick    = { navController.navigate(Screen.Gestantes.route) }
                )
                DividerSutil()
                AccesoRapidoItem(
                    icono      = Icons.Filled.PersonAdd,
                    titulo     = "Registrar nueva gestante",
                    subtitulo  = "Agregar al padrón",
                    colorIcono = VerdeRiesgo,
                    onClick    = { navController.navigate(Screen.RegistrarGestante.route) }
                )
                DividerSutil()
                AccesoRapidoItem(
                    icono      = Icons.Filled.Notifications,
                    titulo     = "Panel de alertas",
                    subtitulo  = if (dashboardState.altoRiesgo > 0)
                                    "${dashboardState.altoRiesgo} gestantes requieren atención"
                                 else "Sin alertas pendientes",
                    colorIcono = if (dashboardState.altoRiesgo > 0) RojoRiesgo else VerdeRiesgo,
                    onClick    = { navController.navigate(Screen.Alertas.route) }
                )
            }

            // ── Semáforo leyenda ───────────────────────────────────
            Text("Referencia del semáforo clínico",
                style = MaterialTheme.typography.displaySmall,
                color = AzulOscuro)

            DulceEsperaCard {
                Text("Indicador de Riesgo (R)",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Medium),
                    color = AzulOscuro)
                Spacer(Modifier.height(8.dp))
                LeyendaItem(VerdeRiesgo,   "Bajo riesgo — gestante sin factores de riesgo identificados")
                LeyendaItem(NaranjaRiesgo, "Riesgo moderado — seguimiento especial requerido")
                LeyendaItem(RojoRiesgo,    "Alto riesgo — atención prioritaria e inmediata")
                Spacer(Modifier.height(12.dp))
                Text("Indicador de Cumplimiento (C)",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Medium),
                    color = AzulOscuro)
                Spacer(Modifier.height(8.dp))
                LeyendaItem(VerdeRiesgo,    "Al día — controles y suplementos al corriente")
                LeyendaItem(AmarilloRiesgo, "Pendiente — controles próximos sin registrar")
                LeyendaItem(RojoRiesgo,     "Vencido — procedimientos con fecha superada")
            }

            Spacer(Modifier.height(80.dp)) // espacio para FAB
        }
    }
}

// ── Componentes internos ──────────────────────────────────────────────

@Composable
private fun KpiCard(
    valor: String,
    etiqueta: String,
    color: Color,
    icono: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier  = modifier,
        shape     = ShapeCard,
        colors    = CardDefaults.cardColors(containerColor = Blanco),
        elevation = CardDefaults.cardElevation(defaultElevation = DulceEsperaElevation.Card)
    ) {
        Column(
            modifier            = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier            = Modifier
                    .size(36.dp)
                    .background(color.copy(alpha = 0.12f), ShapeCard),
                contentAlignment    = Alignment.Center
            ) {
                Icon(icono, null, tint = color, modifier = Modifier.size(20.dp))
            }
            Text(valor,
                style      = MaterialTheme.typography.displayMedium.copy(
                    fontWeight = FontWeight.Bold, fontSize = 22.sp),
                color      = color)
            Text(etiqueta,
                style      = MaterialTheme.typography.labelSmall,
                color      = GrisNeutro,
                textAlign  = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}

@Composable
private fun AccesoRapidoItem(
    icono: ImageVector,
    titulo: String,
    subtitulo: String,
    colorIcono: Color,
    onClick: () -> Unit
) {
    TextButton(
        onClick  = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape    = ShapeCard
    ) {
        Row(
            modifier            = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            verticalAlignment   = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier         = Modifier
                    .size(40.dp)
                    .background(colorIcono.copy(alpha = 0.1f), ShapePill),
                contentAlignment = Alignment.Center
            ) {
                Icon(icono, null, tint = colorIcono, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(titulo, style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Medium), color = AzulOscuro)
                Text(subtitulo, style = MaterialTheme.typography.bodySmall, color = GrisNeutro)
            }
            Icon(Icons.Filled.ChevronRight, null, tint = GrisNeutro,
                modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun LeyendaItem(color: Color, texto: String) {
    Row(
        modifier            = Modifier.padding(vertical = 3.dp),
        verticalAlignment   = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(color, androidx.compose.foundation.shape.CircleShape)
        )
        Text(texto, style = MaterialTheme.typography.bodySmall, color = GrisNeutro)
    }
}
