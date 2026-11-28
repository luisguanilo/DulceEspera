package com.dulceespera.app.ui.screens.login

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.dulceespera.app.R
import com.dulceespera.app.ui.components.BotonPrimario
import com.dulceespera.app.ui.components.BotonSecundario
import com.dulceespera.app.ui.components.CampoClinico
import com.dulceespera.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecuperarContrasenaScreen(navController: NavController) {
    var correo       by remember { mutableStateOf("") }
    var errCorreo    by remember { mutableStateOf("") }
    var enviado      by remember { mutableStateOf(false) }
    var cargando     by remember { mutableStateOf(false) }

    fun enviar() {
        errCorreo = when {
            correo.isBlank()      -> "El correo es obligatorio"
            !correo.contains("@") -> "Ingresa un correo válido"
            else -> ""
        }
        if (errCorreo.isNotEmpty()) return
        cargando = true
        // Por seguridad, la respuesta es la misma exista o no la cuenta (evita enumerar
        // usuarios). Mientras no exista un backend con envío de correo, el restablecimiento
        // lo realiza el administrador, que verifica la identidad del solicitante.
        cargando = false
        enviado  = true
    }

    Box(modifier = Modifier.fillMaxSize()
        .background(Brush.verticalGradient(listOf(AzulOscuro, AzulMedio, AzulClaro)))) {
        Column(
            modifier = Modifier.fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(60.dp))
            Image(painterResource(R.drawable.logo_dulceespera), "Logo",
                modifier = Modifier.size(90.dp))
            Spacer(Modifier.height(8.dp))
            Text("Recuperar contraseña",
                style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Bold),
                color = Blanco, textAlign = TextAlign.Center)
            Spacer(Modifier.height(32.dp))

            Card(modifier = Modifier.fillMaxWidth(), shape = ShapeCard,
                colors = CardDefaults.cardColors(containerColor = Blanco),
                elevation = CardDefaults.cardElevation(8.dp)) {
                Column(modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)) {

                    if (!enviado) {
                        Text("Ingresa tu correo registrado. El restablecimiento lo realiza el administrador de tu establecimiento después de verificar tu identidad.",
                            style = MaterialTheme.typography.bodyMedium, color = GrisNeutro)

                        CampoClinico(correo, "Correo electrónico *",
                            { correo = it; errCorreo = "" },
                            tieneError = errCorreo.isNotEmpty(), mensajeError = errCorreo,
                            leadingIcon = Icons.Filled.Email)

                        BotonPrimario("Solicitar restablecimiento", { enviar() },
                            cargando = cargando, icono = Icons.Filled.Send)
                        BotonSecundario("Volver al inicio de sesión",
                            { navController.popBackStack() },
                            icono = Icons.Filled.ArrowBack)
                    } else {
                        // Mensaje de éxito
                        Surface(color = VerdeFondo, shape = ShapeCard,
                            modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.MarkEmailRead, null,
                                    tint = VerdeRiesgo, modifier = Modifier.size(48.dp))
                                Text("Solicitud registrada",
                                    style = MaterialTheme.typography.displaySmall.copy(
                                        fontWeight = FontWeight.Bold),
                                    color = VerdeRiesgoTexto, textAlign = TextAlign.Center)
                                Text("Si el correo corresponde a una cuenta, comunícate con el administrador de tu establecimiento para restablecer tu contraseña. Por seguridad, la aplicación no confirma si la cuenta existe.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = VerdeRiesgoTexto, textAlign = TextAlign.Center)
                            }
                        }
                        BotonPrimario("Volver al inicio de sesión",
                            { navController.popBackStack() },
                            icono = Icons.Filled.Login)
                    }
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

