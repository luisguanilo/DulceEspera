package com.dulceespera.app.ui.screens.perfil


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.dulceespera.app.security.PasswordPolicy
import com.dulceespera.app.viewmodel.AuthViewModel
import com.dulceespera.app.ui.components.BotonPrimario
import com.dulceespera.app.ui.components.BotonSecundario
import com.dulceespera.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CambiarContrasenaScreen(navController: NavController, viewModel: AuthViewModel = hiltViewModel()) {
    val operacion by viewModel.operacion.collectAsStateWithLifecycle()
    DisposableEffect(Unit) { onDispose { viewModel.limpiarOperacion() } }
    var actual        by remember { mutableStateOf("") }
    var nueva         by remember { mutableStateOf("") }
    var confirmar     by remember { mutableStateOf("") }
    var verActual     by remember { mutableStateOf(false) }
    var verNueva      by remember { mutableStateOf(false) }
    var verConfirmar  by remember { mutableStateOf(false) }

    var errActual     by remember { mutableStateOf("") }
    var errNueva      by remember { mutableStateOf("") }
    var errConfirmar  by remember { mutableStateOf("") }
    val exitoso       = operacion.exito
    val correoActual  = viewModel.sesion()?.correo.orEmpty()

    fun cambiar() {
        errActual    = ""
        errNueva     = ""
        errConfirmar = ""

        errActual = if (actual.isBlank()) "Ingresa tu contraseña actual" else ""
        errNueva = when {
            nueva.isBlank()  -> "Ingresa la nueva contraseña"
            nueva == actual  -> "La nueva contraseña debe ser diferente a la actual"
            else -> PasswordPolicy.validar(nueva, correoActual) ?: ""
        }
        errConfirmar = when {
            confirmar.isBlank()     -> "Confirma la nueva contraseña"
            confirmar != nueva      -> "Las contraseñas no coinciden"
            else -> ""
        }
        if (listOf(errActual, errNueva, errConfirmar).all { it.isEmpty() }) {
            // La verificación de la contraseña actual y el nuevo hash se hacen en AuthRepository.
            viewModel.cambiarContrasena(actual, nueva)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cambiar contraseña",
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

            if (exitoso) {
                Card(modifier = Modifier.fillMaxWidth(), shape = ShapeCard,
                    colors = CardDefaults.cardColors(containerColor = Blanco),
                    elevation = CardDefaults.cardElevation(DulceEsperaElevation.Card)) {
                    Column(modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Filled.LockReset, null,
                            tint = VerdeRiesgo, modifier = Modifier.size(56.dp))
                        Text("¡Contraseña actualizada!",
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontWeight = FontWeight.Bold), color = VerdeRiesgoTexto)
                        Text("Tu contraseña fue cambiada exitosamente.",
                            style = MaterialTheme.typography.bodyMedium, color = GrisNeutro)
                        BotonPrimario("Volver al perfil",
                            { navController.popBackStack() }, icono = Icons.Filled.ArrowBack)
                    }
                }
            } else {
                Card(modifier = Modifier.fillMaxWidth(), shape = ShapeCard,
                    colors = CardDefaults.cardColors(containerColor = Blanco),
                    elevation = CardDefaults.cardElevation(DulceEsperaElevation.Card)) {
                    Column(modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Cambiar contraseña",
                            style = MaterialTheme.typography.displaySmall, color = AzulOscuro)

                        listOf(
                            Triple(actual, "Contraseña actual *", errActual) to
                                    Triple({ v: String -> actual = v; errActual = "" }, verActual, { verActual = !verActual }),
                            Triple(nueva, "Nueva contraseña *", errNueva) to
                                    Triple({ v: String -> nueva = v; errNueva = "" }, verNueva, { verNueva = !verNueva }),
                            Triple(confirmar, "Confirmar nueva contraseña *", errConfirmar) to
                                    Triple({ v: String -> confirmar = v; errConfirmar = "" }, verConfirmar, { verConfirmar = !verConfirmar })
                        ).forEach { (campo, acciones) ->
                            val (valor, etiqueta, error) = campo
                            val (onChange, verPass, toggleVer) = acciones
                            OutlinedTextField(
                                value = valor, onValueChange = onChange,
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text(etiqueta) },
                                leadingIcon = { Icon(Icons.Filled.Lock, null, tint = GrisNeutro) },
                                trailingIcon = {
                                    IconButton(toggleVer) {
                                        Icon(if (verPass) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                            null, tint = GrisNeutro)
                                    }
                                },
                                visualTransformation = if (verPass) VisualTransformation.None
                                else PasswordVisualTransformation(),
                                isError = error.isNotEmpty(),
                                supportingText = if (error.isNotEmpty()) ({
                                    Text(error, color = RojoRiesgo,
                                        style = MaterialTheme.typography.labelSmall)
                                }) else null,
                                shape = ShapeInput, singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AzulMedio, focusedLabelColor = AzulMedio,
                                    unfocusedBorderColor = GrisNeutro.copy(alpha = 0.5f),
                                    errorBorderColor = RojoRiesgo, cursorColor = AzulMedio)
                            )
                        }
                    }
                }
                operacion.error?.let { mensaje ->
                    Surface(color = RojoFondo, shape = ShapeCard, modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Error, null, tint = RojoRiesgo, modifier = Modifier.size(18.dp))
                            Text(mensaje, color = RojoRiesgoTexto, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                Text("Mínimo ${PasswordPolicy.LONGITUD_MINIMA} caracteres, con letras y números.",
                    style = MaterialTheme.typography.labelSmall, color = GrisNeutro)
                BotonPrimario("Cambiar contraseña", { cambiar() }, cargando = operacion.cargando,
                    icono = Icons.Filled.LockReset)
                BotonSecundario("Cancelar", { navController.popBackStack() }, icono = Icons.Filled.Close)
            }
        }
    }
}
