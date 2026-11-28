package com.dulceespera.app.ui.screens.gestantes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.dulceespera.app.domain.model.Gestante
import com.dulceespera.app.domain.model.RiesgoClinico
import com.dulceespera.app.ui.components.*
import com.dulceespera.app.ui.navigation.Screen
import com.dulceespera.app.ui.screens.home.DulceEsperaBottomBar
import com.dulceespera.app.ui.theme.*
import com.dulceespera.app.viewmodel.GestanteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestantesScreen(
    navController: NavController,
    viewModel: GestanteViewModel = hiltViewModel()
) {
    val state         by viewModel.gestantesState.collectAsStateWithLifecycle()
    val filtradas      = state.gestantesFiltradas   // ← precalculadas en el ViewModel
    var mostrarFiltro by remember { mutableStateOf(false) }
    val focusManager  = LocalFocusManager.current

    Scaffold(
        topBar = {
            TopAppBar(
                title  = {
                    Text("Gestantes", style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.Bold), color = Blanco)
                },
                actions = {
                    IconButton(onClick = { mostrarFiltro = !mostrarFiltro }) {
                        Icon(
                            if (state.filtroRiesgo != null) Icons.Filled.FilterAlt
                            else Icons.Filled.FilterList,
                            "Filtrar",
                            tint = if (state.filtroRiesgo != null) AmarilloRiesgo else Blanco
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AzulOscuro)
            )
        },
        bottomBar = { DulceEsperaBottomBar(navController) },
        containerColor = GrisClaro,
        floatingActionButton = {
            FloatingActionButton(
                onClick        = { navController.navigate(Screen.RegistrarGestante.route) },
                containerColor = AzulMedio,
                contentColor   = Blanco
            ) {
                Icon(Icons.Filled.Add, "Nueva gestante",
                    modifier = Modifier.size(DulceEsperaSize.IconoDestacado))
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // ── Barra de búsqueda ──────────────────────────────────
            OutlinedTextField(
                value         = state.busqueda,
                onValueChange = { viewModel.setBusqueda(it) },
                modifier      = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder   = { Text("Buscar por nombre o DNI…", color = GrisNeutro) },
                leadingIcon   = { Icon(Icons.Filled.Search, null, tint = GrisNeutro) },
                trailingIcon  = if (state.busqueda.isNotEmpty()) ({
                    IconButton(onClick = { viewModel.setBusqueda("") }) {
                        Icon(Icons.Filled.Clear, "Limpiar", tint = GrisNeutro)
                    }
                }) else null,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = { focusManager.clearFocus() }
                ),
                shape         = ShapePill,
                colors        = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor      = AzulMedio,
                    unfocusedBorderColor    = GrisNeutro.copy(alpha = 0.4f),
                    focusedContainerColor   = Blanco,
                    unfocusedContainerColor = Blanco,
                    cursorColor             = AzulMedio
                ),
                singleLine = true
            )

            // ── Chips de filtro ────────────────────────────────────
            if (mostrarFiltro) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = state.filtroRiesgo == null,
                        onClick  = { viewModel.setFiltroRiesgo(null) },
                        label    = { Text("Todas") }
                    )
                    RiesgoClinico.values().forEach { r ->
                        FilterChip(
                            selected = state.filtroRiesgo == r,
                            onClick  = {
                                viewModel.setFiltroRiesgo(if (state.filtroRiesgo == r) null else r)
                            },
                            leadingIcon = {
                                Box(
                                    Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .then(
                                            Modifier.padding(0.dp)
                                        )
                                )
                            },
                            label = { Text(r.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = fondoDeRiesgo(r),
                                selectedLabelColor     = textoDeRiesgo(r)
                            )
                        )
                    }
                }
            }

            // ── Contador ───────────────────────────────────────────
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    "${filtradas.size} gestante${if (filtradas.size != 1) "s" else ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = GrisNeutro
                )
                if (state.filtroRiesgo != null) {
                    Text("· filtro activo", style = MaterialTheme.typography.bodySmall,
                        color = NaranjaRiesgo)
                }
            }

            // ── Lista ──────────────────────────────────────────────
            when {
                state.cargando -> {
                    Box(Modifier.fillMaxSize(), Alignment.Center) {
                        CircularProgressIndicator(color = AzulMedio)
                    }
                }
                filtradas.isEmpty() -> {
                    EstadoVacio(
                        icono       = Icons.Filled.PersonSearch,
                        titulo      = if (state.busqueda.isNotEmpty() || state.filtroRiesgo != null)
                            "Sin resultados" else "Sin gestantes",
                        descripcion = if (state.busqueda.isNotEmpty() || state.filtroRiesgo != null)
                            "Intenta con otros criterios de búsqueda"
                        else "Registra la primera gestante usando el botón +",
                        modifier    = Modifier.weight(1f)
                    )
                }
                else -> {
                    LazyColumn(
                        modifier            = Modifier.fillMaxSize(),
                        contentPadding      = PaddingValues(
                            start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filtradas, key = { it.dni }) { gestante ->
                            GestanteCard(
                                gestante = gestante,
                                onClick  = {
                                    navController.navigate(
                                        Screen.PerfilGestante.withDni(gestante.dni)
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

// ── Card de gestante ─────────────────────────────────────────────────

@Composable
fun GestanteCard(gestante: Gestante, onClick: () -> Unit) {
    DulceEsperaCard(onClick = onClick) {
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment     = Alignment.CenterVertically
        ) {
            // Avatar con iniciales
            Box(
                modifier         = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .then(
                        Modifier.padding(0.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape    = CircleShape,
                    color    = colorDeRiesgo(gestante.riesgoClinico).copy(alpha = 0.15f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            gestante.iniciales,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold),
                            color = colorDeRiesgo(gestante.riesgoClinico)
                        )
                    }
                }
            }

            // Datos principales
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    gestante.nombreCompleto,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = AzulOscuro,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                Text(
                    "DNI ${gestante.dni}  ·  ${gestante.edadGestacional} sem",
                    style = MaterialTheme.typography.bodySmall,
                    color = GrisNeutro
                )
                if (gestante.establecimiento.isNotEmpty()) {
                    Text(
                        gestante.establecimiento,
                        style = MaterialTheme.typography.labelSmall,
                        color = GrisNeutro.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
            }

            // Semáforo doble
            SemaforoDoble(
                riesgo      = gestante.riesgoClinico,
                cumplimiento = gestante.cumplimientoControl
            )
        }

        // Fila de detalle (próximo control)
        if (gestante.proximoControl.isNotEmpty()) {
            DividerSutil()
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment  = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Filled.CalendarMonth, null,
                        tint = GrisNeutro, modifier = Modifier.size(14.dp))
                    Text("Próx. control: ${gestante.proximoControl}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (gestante.cumplimientoControl.name == "VENCIDO")
                            RojoRiesgo else GrisNeutro)
                }
                Icon(Icons.Filled.ChevronRight, null,
                    tint = GrisNeutro, modifier = Modifier.size(16.dp))
            }
        }
    }
}