package com.dulceespera.app.ui.screens.perfil

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.dulceespera.app.viewmodel.AuthViewModel
import com.dulceespera.app.ui.components.BotonPrimario
import com.dulceespera.app.ui.components.BotonSecundario
import com.dulceespera.app.ui.components.CampoClinico
import com.dulceespera.app.ui.theme.*

// Estado global del perfil (Sprint 1 — en Sprint 2 viene de Supabase)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditarPerfilScreen(navController: NavController, viewModel: AuthViewModel = hiltViewModel()) {
    val sesion = remember { viewModel.sesion() }
    val operacion by viewModel.operacion.collectAsStateWithLifecycle()
    DisposableEffect(Unit) { onDispose { viewModel.limpiarOperacion() } }
    var nombres         by remember { mutableStateOf(sesion?.nombres.orEmpty()) }
    var apellidos       by remember { mutableStateOf(sesion?.apellidos.orEmpty()) }
    var cargo           by remember { mutableStateOf(sesion?.cargo.orEmpty()) }
    var establecimiento by remember { mutableStateOf(sesion?.establecimiento.orEmpty()) }

    var errNombres   by remember { mutableStateOf("") }
    var errApellidos by remember { mutableStateOf("") }
    val guardado     = operacion.exito

    fun guardar() {
        errNombres   = if (nombres.isBlank())   "Los nombres son obligatorios" else ""
        errApellidos = if (apellidos.isBlank())  "Los apellidos son obligatorios" else ""
        if (errNombres.isNotEmpty() || errApellidos.isNotEmpty()) return
        // Se guarda en la cuenta del usuario (base cifrada) y se registra en auditoría
        viewModel.actualizarPerfil(nombres, apellidos, cargo, establecimiento)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editar perfil",
                    style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                    color = Blanco) },
                navigationIcon = {
                    IconButton({ navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, "Volver", tint = Blanco)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AzulOscuro)
            )
        }, containerColor = GrisClaro
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)
            .verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {

            // Avatar
            Card(modifier = Modifier.fillMaxWidth(), shape = ShapeCard,
                colors = CardDefaults.cardColors(containerColor = Blanco),
                elevation = CardDefaults.cardElevation(DulceEsperaElevation.Card)) {
                Column(modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(modifier = Modifier.size(72.dp), shape = CircleShape,
                        color = AzulClaro) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                "${nombres.firstOrNull() ?: ""}${apellidos.firstOrNull() ?: ""}".uppercase(),
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontWeight = FontWeight.Bold), color = AzulOscuro)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(sesion?.correo.orEmpty(),
                        style = MaterialTheme.typography.bodySmall, color = GrisNeutro)
                }
            }

            // Formulario
            Card(modifier = Modifier.fillMaxWidth(), shape = ShapeCard,
                colors = CardDefaults.cardColors(containerColor = Blanco),
                elevation = CardDefaults.cardElevation(DulceEsperaElevation.Card)) {
                Column(modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Datos personales",
                        style = MaterialTheme.typography.displaySmall, color = AzulOscuro)

                    CampoClinico(apellidos, "Apellidos *", { apellidos = it; errApellidos = "" },
                        esObligatorio = true, tieneError = errApellidos.isNotEmpty(),
                        mensajeError = errApellidos, leadingIcon = Icons.Filled.Person)
                    CampoClinico(nombres, "Nombres *", { nombres = it; errNombres = "" },
                        esObligatorio = true, tieneError = errNombres.isNotEmpty(),
                        mensajeError = errNombres, leadingIcon = Icons.Filled.Person)
                    CampoClinico(cargo, "Cargo / Especialidad", { cargo = it },
                        leadingIcon = Icons.Filled.Work, placeholder = "Ej: Obstetra")
                    CampoClinico(establecimiento, "Establecimiento de salud",
                        { establecimiento = it }, leadingIcon = Icons.Filled.LocalHospital,
                        placeholder = "Ej: P.S. Urpay")
                }
            }

            if (guardado) {
                Surface(color = VerdeFondo, shape = ShapeCard,
                    modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.CheckCircle, null,
                            tint = VerdeRiesgo, modifier = Modifier.size(20.dp))
                        Text("Perfil actualizado correctamente",
                            color = VerdeRiesgoTexto,
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            BotonPrimario("Guardar cambios", { guardar() }, icono = Icons.Filled.Save)
            BotonSecundario("Cancelar", { navController.popBackStack() },
                icono = Icons.Filled.Close)
        }
    }
}

