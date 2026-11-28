package com.dulceespera.app.ui.screens.gestantes

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.dulceespera.app.domain.model.*
import com.dulceespera.app.ui.components.*
import com.dulceespera.app.ui.theme.*
import com.dulceespera.app.viewmodel.GestanteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrarGestanteScreen(
    navController: NavController,
    viewModel: GestanteViewModel = hiltViewModel()
) {
    // ── Campos del formulario ──────────────────────────────────────
    var nombres          by remember { mutableStateOf("") }
    var apellidos        by remember { mutableStateOf("") }
    var dni              by remember { mutableStateOf("") }
    var telefono         by remember { mutableStateOf("") }
    var direccion        by remember { mutableStateOf("") }
    var fur              by remember { mutableStateOf("") }
    var edadGestacional  by remember { mutableStateOf("") }
    var fpp              by remember { mutableStateOf("") }
    var establecimiento  by remember { mutableStateOf("") }
    var riesgoSeleccionado by remember { mutableStateOf(RiesgoClinico.BAJO) }
    var riesgoExpanded   by remember { mutableStateOf(false) }

    // Secciones expandibles
    var seccionPersonalAbierta   by remember { mutableStateOf(true) }
    var seccionObstetricaAbierta by remember { mutableStateOf(true) }
    var seccionEstabAbierta      by remember { mutableStateOf(true) }

    // Errores
    var errNombres   by remember { mutableStateOf("") }
    var errApellidos by remember { mutableStateOf("") }
    var errDni       by remember { mutableStateOf("") }
    var errFur       by remember { mutableStateOf("") }
    var errEg        by remember { mutableStateOf("") }

    val registroState by viewModel.registroState.collectAsStateWithLifecycle()

    // Navegar atrás cuando se guarda OK
    LaunchedEffect(registroState.guardadoOk) {
        if (registroState.guardadoOk) {
            viewModel.resetRegistroState()
            navController.popBackStack()
        }
    }

    fun validar(): Boolean {
        errNombres   = if (nombres.isBlank())   "Los nombres son obligatorios" else ""
        errApellidos = if (apellidos.isBlank())  "Los apellidos son obligatorios" else ""
        errDni       = when {
            dni.isBlank()    -> "El DNI es obligatorio"
            dni.length != 8  -> "El DNI debe tener 8 dígitos"
            else             -> ""
        }
        errFur = if (fur.isBlank()) "La FUR es obligatoria" else ""
        errEg  = when {
            edadGestacional.isBlank()               -> "La EG es obligatoria"
            (edadGestacional.toIntOrNull() ?: -1) !in 1..42 -> "EG debe estar entre 1 y 42 semanas"
            else                                    -> ""
        }
        return listOf(errNombres, errApellidos, errDni, errFur, errEg).all { it.isEmpty() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Registrar gestante",
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontWeight = FontWeight.Bold),
                        color = Blanco)
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, "Volver", tint = Blanco)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AzulOscuro)
            )
        },
        containerColor = GrisClaro
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // ── SECCIÓN 1: Datos personales ─────────────────────────
            SeccionColapsable(
                titulo   = "1. Datos personales",
                icono    = Icons.Filled.Person,
                abierta  = seccionPersonalAbierta,
                onToggle = { seccionPersonalAbierta = !seccionPersonalAbierta }
            ) {
                CampoClinico(
                    valor         = apellidos,
                    etiqueta      = "Apellidos",
                    onValueChange = { apellidos = it; errApellidos = "" },
                    esObligatorio = true,
                    tieneError    = errApellidos.isNotEmpty(),
                    mensajeError  = errApellidos,
                    leadingIcon   = Icons.Filled.Person
                )
                Spacer(Modifier.height(8.dp))
                CampoClinico(
                    valor         = nombres,
                    etiqueta      = "Nombres",
                    onValueChange = { nombres = it; errNombres = "" },
                    esObligatorio = true,
                    tieneError    = errNombres.isNotEmpty(),
                    mensajeError  = errNombres,
                    leadingIcon   = Icons.Filled.Person
                )
                Spacer(Modifier.height(8.dp))
                CampoClinico(
                    valor         = dni,
                    etiqueta      = "DNI",
                    onValueChange = { if (it.length <= 8 && it.all(Char::isDigit)) { dni = it; errDni = "" } },
                    esObligatorio = true,
                    tieneError    = errDni.isNotEmpty(),
                    mensajeError  = errDni,
                    leadingIcon   = Icons.Filled.Badge,
                    placeholder   = "12345678"
                )
                Spacer(Modifier.height(8.dp))
                CampoClinico(
                    valor         = telefono,
                    etiqueta      = "Teléfono de contacto",
                    onValueChange = { if (it.length <= 9 && it.all(Char::isDigit)) telefono = it },
                    leadingIcon   = Icons.Filled.Phone,
                    placeholder   = "987654321"
                )
                Spacer(Modifier.height(8.dp))
                CampoClinico(
                    valor         = direccion,
                    etiqueta      = "Dirección",
                    onValueChange = { direccion = it },
                    leadingIcon   = Icons.Filled.Home
                )
            }

            // ── SECCIÓN 2: Datos obstétricos ────────────────────────
            SeccionColapsable(
                titulo   = "2. Datos obstétricos",
                icono    = Icons.Filled.Favorite,
                abierta  = seccionObstetricaAbierta,
                onToggle = { seccionObstetricaAbierta = !seccionObstetricaAbierta }
            ) {
                CampoClinico(
                    valor         = fur,
                    etiqueta      = "Fecha Última Regla (FUR)",
                    onValueChange = { fur = it; errFur = "" },
                    esObligatorio = true,
                    tieneError    = errFur.isNotEmpty(),
                    mensajeError  = errFur,
                    leadingIcon   = Icons.Filled.CalendarToday,
                    placeholder   = "DD/MM/AAAA"
                )
                Spacer(Modifier.height(8.dp))
                CampoClinico(
                    valor         = edadGestacional,
                    etiqueta      = "Edad gestacional (semanas)",
                    onValueChange = { if (it.length <= 2 && it.all(Char::isDigit)) { edadGestacional = it; errEg = "" } },
                    esObligatorio = true,
                    tieneError    = errEg.isNotEmpty(),
                    mensajeError  = errEg,
                    leadingIcon   = Icons.Filled.Timeline,
                    placeholder   = "Ej: 28"
                )
                Spacer(Modifier.height(8.dp))
                CampoClinico(
                    valor         = fpp,
                    etiqueta      = "Fecha Probable de Parto (FPP)",
                    onValueChange = { fpp = it },
                    leadingIcon   = Icons.Filled.Event,
                    placeholder   = "DD/MM/AAAA"
                )
                Spacer(Modifier.height(8.dp))

                // Riesgo clínico dropdown
                Text("Riesgo clínico inicial *",
                    style = MaterialTheme.typography.bodyMedium,
                    color = GrisNeutro)
                Spacer(Modifier.height(4.dp))
                ExposedDropdownMenuBox(
                    expanded         = riesgoExpanded,
                    onExpandedChange = { riesgoExpanded = it }
                ) {
                    OutlinedTextField(
                        value         = riesgoSeleccionado.label,
                        onValueChange = {},
                        modifier      = Modifier.fillMaxWidth().menuAnchor(),
                        readOnly      = true,
                        label         = { Text("Riesgo clínico") },
                        leadingIcon   = {
                            Box(
                                Modifier
                                    .size(16.dp)
                                    .then(Modifier.padding(2.dp))
                            ) {
                                Surface(
                                    modifier = Modifier.fillMaxSize(),
                                    shape    = androidx.compose.foundation.shape.CircleShape,
                                    color    = colorDeRiesgo(riesgoSeleccionado)
                                ) {}
                            }
                        },
                        trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(riesgoExpanded) },
                        shape         = ShapeInput,
                        colors        = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor   = AzulMedio,
                            unfocusedBorderColor = GrisNeutro.copy(alpha = 0.5f),
                            focusedLabelColor    = AzulMedio,
                            cursorColor          = AzulMedio
                        )
                    )
                    ExposedDropdownMenu(
                        expanded         = riesgoExpanded,
                        onDismissRequest = { riesgoExpanded = false }
                    ) {
                        RiesgoClinico.values().forEach { r ->
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            modifier = Modifier.size(10.dp),
                                            shape    = androidx.compose.foundation.shape.CircleShape,
                                            color    = colorDeRiesgo(r)
                                        ) {}
                                        Text(r.label)
                                    }
                                },
                                onClick = { riesgoSeleccionado = r; riesgoExpanded = false }
                            )
                        }
                    }
                }
            }

            // ── SECCIÓN 3: Establecimiento ─────────────────────────
            SeccionColapsable(
                titulo   = "3. Establecimiento de salud",
                icono    = Icons.Filled.LocalHospital,
                abierta  = seccionEstabAbierta,
                onToggle = { seccionEstabAbierta = !seccionEstabAbierta }
            ) {
                CampoClinico(
                    valor         = establecimiento,
                    etiqueta      = "Nombre del establecimiento",
                    onValueChange = { establecimiento = it },
                    leadingIcon   = Icons.Filled.MedicalServices,
                    placeholder   = "Ej: P.S. Urpay"
                )
            }

            // ── Error de guardado ──────────────────────────────────
            AnimatedVisibility(registroState.error != null) {
                Surface(color = RojoFondo, shape = ShapeCard) {
                    Row(
                        modifier = Modifier.padding(12.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Error, null,
                            tint = RojoRiesgo, modifier = Modifier.size(18.dp))
                        Text(registroState.error ?: "",
                            color = RojoRiesgoTexto,
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            // ── Botones ────────────────────────────────────────────
            Spacer(Modifier.height(8.dp))
            BotonPrimario(
                texto    = "Guardar gestante",
                onClick  = {
                    if (validar()) {
                        viewModel.guardarGestante(
                            Gestante(
                                dni              = dni,
                                nombres          = nombres,
                                apellidos        = apellidos,
                                telefono         = telefono,
                                direccion        = direccion,
                                fur              = fur,
                                edadGestacional  = edadGestacional.toIntOrNull() ?: 0,
                                fechaProbableParto = fpp,
                                riesgoClinico    = riesgoSeleccionado,
                                establecimiento  = establecimiento
                            )
                        )
                    }
                },
                cargando = registroState.guardando,
                icono    = Icons.Filled.Save
            )
            Spacer(Modifier.height(4.dp))
            BotonSecundario(
                texto   = "Cancelar",
                onClick = { navController.popBackStack() },
                icono   = Icons.Filled.Close
            )
            Spacer(Modifier.height(32.dp))
        }
    }
}

// ── Sección colapsable ───────────────────────────────────────────────

@Composable
private fun SeccionColapsable(
    titulo: String,
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    abierta: Boolean,
    onToggle: () -> Unit,
    contenido: @Composable ColumnScope.() -> Unit
) {
    DulceEsperaCard {
        Row(
            modifier              = Modifier.fillMaxWidth(),
            verticalAlignment     = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icono, null, tint = AzulMedio, modifier = Modifier.size(20.dp))
            Text(
                titulo,
                style    = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Medium),
                color    = AzulOscuro,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onToggle) {
                Icon(
                    if (abierta) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    if (abierta) "Colapsar" else "Expandir",
                    tint = GrisNeutro
                )
            }
        }
        AnimatedVisibility(
            visible = abierta,
            enter   = expandVertically() + fadeIn(),
            exit    = shrinkVertically() + fadeOut()
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                content  = contenido
            )
        }
    }
}
