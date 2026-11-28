package com.dulceespera.app.ui.screens.login


import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.dulceespera.app.BuildConfig
import com.dulceespera.app.R
import com.dulceespera.app.data.SemillaDatosDemo
import com.dulceespera.app.security.MotivoCierre
import com.dulceespera.app.viewmodel.AuthViewModel
import com.dulceespera.app.ui.components.BotonPrimario
import com.dulceespera.app.ui.navigation.Screen
import com.dulceespera.app.ui.theme.*

// ─────────────────────────────────────────────
//  Autenticación contra cuentas guardadas en la base cifrada,
//  con contraseñas en hash y bloqueo por intentos fallidos.
// ─────────────────────────────────────────────

@Composable
fun LoginScreen(navController: NavController, viewModel: AuthViewModel = hiltViewModel()) {
    val estado      by viewModel.login.collectAsStateWithLifecycle()
    val hayUsuarios by viewModel.hayUsuarios.collectAsStateWithLifecycle()
    val avisoCierre  = remember { viewModel.consumirMotivoCierre() }
    var correo          by remember { mutableStateOf("") }
    var contrasena      by remember { mutableStateOf("") }
    var verContrasena   by remember { mutableStateOf(false) }
    var errorCorreo     by remember { mutableStateOf("") }
    var errorContrasena by remember { mutableStateOf("") }
    val errorGeneral    = estado.error ?: ""
    val cargando        = estado.cargando
    val focusManager    = LocalFocusManager.current

    fun validarFormato(): Boolean {
        errorCorreo     = ""
        errorContrasena = ""
        viewModel.limpiarLogin()
        var ok = true
        if (correo.isBlank()) {
            errorCorreo = "El correo es obligatorio"; ok = false
        } else if (!correo.contains("@") || !correo.contains(".")) {
            errorCorreo = "Ingresa un correo válido"; ok = false
        }
        if (contrasena.isBlank()) {
            errorContrasena = "La contraseña es obligatoria"; ok = false
        }
        return ok
    }

    fun iniciarSesion() {
        if (!validarFormato()) return
        focusManager.clearFocus()
        viewModel.iniciarSesion(correo, contrasena)
    }

    LaunchedEffect(Unit) { viewModel.actualizarHayUsuarios() }

    LaunchedEffect(estado.exito) {
        if (estado.exito) {
            viewModel.limpiarLogin()
            navController.navigate(Screen.Home.route) {
                popUpTo(Screen.Login.route) { inclusive = true }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(colors = listOf(AzulOscuro, AzulMedio, AzulClaro))
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(56.dp))

            // ── Logo DulceEspera ───────────────────────────────────
            Image(
                painter            = painterResource(id = R.drawable.logo_dulceespera),
                contentDescription = "Logo DulceEspera",
                modifier           = Modifier.size(150.dp)
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text      = "Monitoreo prenatal inteligente",
                style     = MaterialTheme.typography.bodyMedium,
                color     = Blanco.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(36.dp))

            // ── Card de login ──────────────────────────────────────
            Card(
                modifier  = Modifier.fillMaxWidth(),
                shape     = ShapeCard,
                colors    = CardDefaults.cardColors(containerColor = Blanco),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier            = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text  = "Iniciar sesión",
                        style = MaterialTheme.typography.displayMedium,
                        color = AzulOscuro
                    )

                    // Correo
                    OutlinedTextField(
                        value         = correo,
                        onValueChange = { correo = it; errorCorreo = ""; viewModel.limpiarLogin() },
                        modifier      = Modifier.fillMaxWidth(),
                        label         = { Text("Correo electrónico *") },
                        leadingIcon   = {
                            Icon(Icons.Filled.Email, null,
                                tint = if (errorCorreo.isNotEmpty()) RojoRiesgo else GrisNeutro)
                        },
                        isError        = errorCorreo.isNotEmpty(),
                        supportingText = if (errorCorreo.isNotEmpty()) ({
                            Text(errorCorreo, color = RojoRiesgo,
                                style = MaterialTheme.typography.labelSmall)
                        }) else null,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction    = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                        ),
                        shape  = ShapeInput,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor   = AzulMedio,
                            unfocusedBorderColor = GrisNeutro.copy(alpha = 0.5f),
                            errorBorderColor     = RojoRiesgo,
                            focusedLabelColor    = AzulMedio,
                            unfocusedLabelColor  = GrisNeutro,
                            cursorColor          = AzulMedio
                        ),
                        singleLine = true
                    )

                    // Contraseña
                    OutlinedTextField(
                        value         = contrasena,
                        onValueChange = { contrasena = it; errorContrasena = ""; viewModel.limpiarLogin() },
                        modifier      = Modifier.fillMaxWidth(),
                        label         = { Text("Contraseña *") },
                        leadingIcon   = {
                            Icon(Icons.Filled.Lock, null,
                                tint = if (errorContrasena.isNotEmpty()) RojoRiesgo else GrisNeutro)
                        },
                        trailingIcon = {
                            IconButton(onClick = { verContrasena = !verContrasena }) {
                                Icon(
                                    if (verContrasena) Icons.Filled.VisibilityOff
                                    else Icons.Filled.Visibility,
                                    contentDescription = if (verContrasena) "Ocultar" else "Mostrar",
                                    tint = GrisNeutro
                                )
                            }
                        },
                        visualTransformation = if (verContrasena) VisualTransformation.None
                        else PasswordVisualTransformation(),
                        isError        = errorContrasena.isNotEmpty(),
                        supportingText = if (errorContrasena.isNotEmpty()) ({
                            Text(errorContrasena, color = RojoRiesgo,
                                style = MaterialTheme.typography.labelSmall)
                        }) else null,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction    = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { iniciarSesion() }),
                        shape  = ShapeInput,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor   = AzulMedio,
                            unfocusedBorderColor = GrisNeutro.copy(alpha = 0.5f),
                            errorBorderColor     = RojoRiesgo,
                            focusedLabelColor    = AzulMedio,
                            unfocusedLabelColor  = GrisNeutro,
                            cursorColor          = AzulMedio
                        ),
                        singleLine = true
                    )

                    // Aviso de cierre por inactividad
                    if (avisoCierre == MotivoCierre.INACTIVIDAD) {
                        Surface(color = AmarilloFondo, shape = ShapeCard, modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier              = Modifier.padding(12.dp),
                                verticalAlignment     = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.Timer, null,
                                    tint = AmarilloRiesgoTexto, modifier = Modifier.size(18.dp))
                                Text("Tu sesión se cerró por inactividad. Vuelve a iniciar sesión.",
                                    color = AmarilloRiesgoTexto, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    // Error general
                    AnimatedVisibility(visible = errorGeneral.isNotEmpty()) {
                        Surface(
                            color    = RojoFondo,
                            shape    = ShapeCard,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier              = Modifier.padding(12.dp),
                                verticalAlignment     = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.Error, null,
                                    tint = RojoRiesgo, modifier = Modifier.size(18.dp))
                                Text(errorGeneral, color = RojoRiesgoTexto,
                                    style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    // Botón ingresar
                    BotonPrimario(
                        texto    = "Ingresar",
                        onClick  = { iniciarSesion() },
                        cargando = cargando
                    )

                    // Olvidé contraseña
                    TextButton(
                        onClick  = { navController.navigate(Screen.RecuperarContrasena.route) },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Icon(Icons.Filled.LockReset, null,
                            tint = AzulMedio, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("¿Olvidaste tu contraseña?", color = AzulMedio,
                            style = MaterialTheme.typography.bodyMedium)
                    }

                    HorizontalDivider(color = GrisNeutro.copy(alpha = 0.2f))

                    // Cuentas: las crea el administrador. Solo si aún no existe ninguna
                    // cuenta se ofrece configurar el administrador inicial.
                    if (hayUsuarios == false) {
                        TextButton(
                            onClick  = { navController.navigate(Screen.ConfiguracionInicial.route) },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Icon(Icons.Filled.AdminPanelSettings, null,
                                tint = AzulMedio, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Configurar cuenta de administrador", color = AzulMedio,
                                style = MaterialTheme.typography.bodyMedium)
                        }
                    } else {
                        Text(
                            text      = "¿No tienes cuenta? Solicítala al administrador de tu establecimiento.",
                            style     = MaterialTheme.typography.bodySmall,
                            color     = GrisNeutro,
                            textAlign = TextAlign.Center,
                            modifier  = Modifier.fillMaxWidth()
                        )
                    }

                    // Credenciales de prueba: solo en la compilación de depuración
                    if (BuildConfig.CARGAR_DATOS_DEMO) {
                        Surface(
                            color    = AzulClaro,
                            shape    = ShapeCard,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Cuentas de demostración (solo versión de depuración):",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold),
                                    color = AzulOscuro)
                                Spacer(Modifier.height(4.dp))
                                Text("Administrador: ${SemillaDatosDemo.CORREO_ADMIN} / ${SemillaDatosDemo.CLAVE_ADMIN}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AzulOscuro)
                                Text("Personal asistencial: ${SemillaDatosDemo.CORREO_OBSTETRA} / ${SemillaDatosDemo.CLAVE_OBSTETRA}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AzulOscuro)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Text(
                text      = "Solo para profesionales de salud autorizados",
                style     = MaterialTheme.typography.labelSmall,
                color     = Blanco.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}
