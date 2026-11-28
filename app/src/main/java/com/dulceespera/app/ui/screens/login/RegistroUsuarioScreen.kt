package com.dulceespera.app.ui.screens.login


import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.dulceespera.app.R
import com.dulceespera.app.data.repository.DatosNuevoUsuario
import com.dulceespera.app.security.PasswordPolicy
import com.dulceespera.app.security.Rol
import com.dulceespera.app.viewmodel.AuthViewModel
import com.dulceespera.app.ui.components.BotonPrimario
import com.dulceespera.app.ui.components.BotonSecundario
import com.dulceespera.app.ui.components.CampoClinico
import com.dulceespera.app.ui.navigation.Screen
import com.dulceespera.app.ui.theme.*

// ─────────────────────────────────────────────
//  Alta de cuentas (ISO/IEC 27002:2022 – 5.16 y 5.18)
//  · Modo administrador: solo un ADMINISTRADOR con sesión activa crea cuentas.
//  · Configuración inicial: crea el primer administrador cuando no existe ninguna cuenta.
//  Las contraseñas se validan con la política y se guardan solo como hash.
// ─────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroUsuarioScreen(
    navController: NavController,
    configuracionInicial: Boolean = false,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val operacion by viewModel.operacion.collectAsStateWithLifecycle()
    var rol           by remember { mutableStateOf(if (configuracionInicial) Rol.ADMINISTRADOR else Rol.REGISTRADOR) }
    var nombres       by remember { mutableStateOf("") }
    var apellidos     by remember { mutableStateOf("") }
    var correo        by remember { mutableStateOf("") }
    var cargo         by remember { mutableStateOf("") }
    var establecimiento by remember { mutableStateOf("") }
    var contrasena    by remember { mutableStateOf("") }
    var confirmar     by remember { mutableStateOf("") }
    var verPass       by remember { mutableStateOf(false) }
    var verConfirmar  by remember { mutableStateOf(false) }

    var errNombres    by remember { mutableStateOf("") }
    var errApellidos  by remember { mutableStateOf("") }
    var errCorreo     by remember { mutableStateOf("") }
    var errContrasena by remember { mutableStateOf("") }
    var errConfirmar  by remember { mutableStateOf("") }
    val mensajeExito  = if (operacion.exito) {
        if (configuracionInicial) "¡Cuenta de administrador creada! Ya puedes iniciar sesión."
        else "¡Cuenta creada! Entrega la contraseña al usuario por un canal seguro."
    } else ""
    val cargando      = operacion.cargando

    DisposableEffect(Unit) { onDispose { viewModel.limpiarOperacion() } }

    fun validar(): Boolean {
        errNombres    = if (nombres.isBlank())   "Los nombres son obligatorios" else ""
        errApellidos  = if (apellidos.isBlank())  "Los apellidos son obligatorios" else ""
        errCorreo     = when {
            correo.isBlank()                        -> "El correo es obligatorio"
            !correo.contains("@")                   -> "Ingresa un correo válido"
            else -> ""
        }
        errContrasena = PasswordPolicy.validar(contrasena, correo) ?: ""
        errConfirmar  = when {
            confirmar.isBlank()        -> "Confirma la contraseña"
            confirmar != contrasena    -> "Las contraseñas no coinciden"
            else -> ""
        }
        return listOf(errNombres, errApellidos, errCorreo, errContrasena, errConfirmar)
            .all { it.isEmpty() }
    }

    fun registrar() {
        if (!validar()) return
        viewModel.registrarUsuario(
            DatosNuevoUsuario(
                correo = correo, nombres = nombres, apellidos = apellidos, cargo = cargo,
                establecimiento = establecimiento, rol = rol, contrasena = contrasena
            ),
            configuracionInicial
        )
    }

    Box(
        modifier = Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(AzulOscuro, AzulMedio, AzulClaro)))
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(40.dp))
            Image(painterResource(R.drawable.logo_dulceespera), "Logo",
                modifier = Modifier.size(90.dp))
            Spacer(Modifier.height(8.dp))
            Text(if (configuracionInicial) "Configuración inicial" else "Crear cuenta",
                style = MaterialTheme.typography.displayLarge.copy(
                fontWeight = FontWeight.Bold), color = Blanco)
            Text(if (configuracionInicial) "Cuenta del primer administrador del sistema"
                 else "Registro de profesional de salud (solo administrador)",
                style = MaterialTheme.typography.bodyMedium,
                color = Blanco.copy(alpha = 0.8f), textAlign = TextAlign.Center)
            Spacer(Modifier.height(24.dp))

            Card(modifier = Modifier.fillMaxWidth(), shape = ShapeCard,
                colors = CardDefaults.cardColors(containerColor = Blanco),
                elevation = CardDefaults.cardElevation(8.dp)) {
                Column(modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {

                    // Éxito
                    AnimatedVisibility(mensajeExito.isNotEmpty()) {
                        Surface(color = VerdeFondo, shape = ShapeCard,
                            modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Filled.CheckCircle, null,
                                        tint = VerdeRiesgo, modifier = Modifier.size(20.dp))
                                    Text(mensajeExito, color = VerdeRiesgoTexto,
                                        style = MaterialTheme.typography.bodySmall)
                                }
                                Spacer(Modifier.height(8.dp))
                                if (configuracionInicial) {
                                    BotonPrimario("Ir al inicio de sesión", {
                                        navController.navigate(Screen.Login.route) {
                                            popUpTo(Screen.Login.route) { inclusive = true }
                                        }
                                    })
                                } else {
                                    BotonPrimario("Volver", { navController.popBackStack() },
                                        icono = Icons.Filled.ArrowBack)
                                }
                            }
                        }
                    }

                    if (mensajeExito.isEmpty()) {
                        CampoClinico(apellidos, "Apellidos *", { apellidos = it; errApellidos = "" },
                            tieneError = errApellidos.isNotEmpty(), mensajeError = errApellidos,
                            leadingIcon = Icons.Filled.Person)
                        CampoClinico(nombres, "Nombres *", { nombres = it; errNombres = "" },
                            tieneError = errNombres.isNotEmpty(), mensajeError = errNombres,
                            leadingIcon = Icons.Filled.Person)
                        CampoClinico(correo, "Correo electrónico *",
                            { correo = it; errCorreo = "" },
                            tieneError = errCorreo.isNotEmpty(), mensajeError = errCorreo,
                            leadingIcon = Icons.Filled.Email)
                        CampoClinico(cargo, "Cargo / Especialidad",
                            { cargo = it }, leadingIcon = Icons.Filled.Work,
                            placeholder = "Ej: Obstetra, Médico")
                        CampoClinico(establecimiento, "Establecimiento de salud",
                            { establecimiento = it }, leadingIcon = Icons.Filled.LocalHospital,
                            placeholder = "Ej: P.S. Urpay")

                        // Rol (mínimo privilegio: por defecto, personal asistencial)
                        Text("Rol de la cuenta *", style = MaterialTheme.typography.labelLarge,
                            color = AzulOscuro)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Rol.entries.forEach { opcion ->
                                FilterChip(
                                    selected = rol == opcion,
                                    onClick  = { if (!configuracionInicial) rol = opcion },
                                    enabled  = !configuracionInicial || opcion == Rol.ADMINISTRADOR,
                                    label    = { Text(opcion.etiqueta) }
                                )
                            }
                        }

                        // Error de la operación (p. ej., correo ya registrado o sin permiso)
                        operacion.error?.let { mensaje ->
                            Surface(color = RojoFondo, shape = ShapeCard, modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Filled.Error, null, tint = RojoRiesgo,
                                        modifier = Modifier.size(18.dp))
                                    Text(mensaje, color = RojoRiesgoTexto,
                                        style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }

                        // Contraseña
                        Text("Mínimo ${PasswordPolicy.LONGITUD_MINIMA} caracteres, con letras y números.",
                            style = MaterialTheme.typography.labelSmall, color = GrisNeutro)
                        OutlinedTextField(
                            value = contrasena, onValueChange = { contrasena = it; errContrasena = "" },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Contraseña *") },
                            leadingIcon = { Icon(Icons.Filled.Lock, null, tint = GrisNeutro) },
                            trailingIcon = {
                                IconButton({ verPass = !verPass }) {
                                    Icon(if (verPass) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        null, tint = GrisNeutro)
                                }
                            },
                            visualTransformation = if (verPass) VisualTransformation.None else PasswordVisualTransformation(),
                            isError = errContrasena.isNotEmpty(),
                            supportingText = if (errContrasena.isNotEmpty()) ({
                                Text(errContrasena, color = RojoRiesgo,
                                    style = MaterialTheme.typography.labelSmall)
                            }) else null,
                            shape = ShapeInput, singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AzulMedio, focusedLabelColor = AzulMedio,
                                unfocusedBorderColor = GrisNeutro.copy(alpha = 0.5f),
                                errorBorderColor = RojoRiesgo, cursorColor = AzulMedio)
                        )

                        // Confirmar
                        OutlinedTextField(
                            value = confirmar, onValueChange = { confirmar = it; errConfirmar = "" },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Confirmar contraseña *") },
                            leadingIcon = { Icon(Icons.Filled.Lock, null, tint = GrisNeutro) },
                            trailingIcon = {
                                IconButton({ verConfirmar = !verConfirmar }) {
                                    Icon(if (verConfirmar) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        null, tint = GrisNeutro)
                                }
                            },
                            visualTransformation = if (verConfirmar) VisualTransformation.None else PasswordVisualTransformation(),
                            isError = errConfirmar.isNotEmpty(),
                            supportingText = if (errConfirmar.isNotEmpty()) ({
                                Text(errConfirmar, color = RojoRiesgo,
                                    style = MaterialTheme.typography.labelSmall)
                            }) else null,
                            shape = ShapeInput, singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AzulMedio, focusedLabelColor = AzulMedio,
                                unfocusedBorderColor = GrisNeutro.copy(alpha = 0.5f),
                                errorBorderColor = RojoRiesgo, cursorColor = AzulMedio)
                        )

                        BotonPrimario("Crear cuenta", { registrar() },
                            cargando = cargando, icono = Icons.Filled.PersonAdd)
                        BotonSecundario("Cancelar", {
                            navController.popBackStack()
                        }, icono = Icons.Filled.ArrowBack)
                    }
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}
