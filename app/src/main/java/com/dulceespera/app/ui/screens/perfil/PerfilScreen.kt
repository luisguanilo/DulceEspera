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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.dulceespera.app.BuildConfig
import com.dulceespera.app.security.Permiso
import com.dulceespera.app.viewmodel.AuthViewModel
import com.dulceespera.app.ui.components.DividerSutil
import com.dulceespera.app.ui.components.DulceEsperaCard
import com.dulceespera.app.ui.navigation.Screen
import com.dulceespera.app.ui.screens.home.DulceEsperaBottomBar
import com.dulceespera.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(navController: NavController, viewModel: AuthViewModel = hiltViewModel()) {
    val sesion          = viewModel.sesion()
    val nombres         = sesion?.nombres.orEmpty()
    val apellidos       = sesion?.apellidos.orEmpty()
    val cargo           = sesion?.cargo.orEmpty()
    val establecimiento = sesion?.establecimiento.orEmpty()
    val correo          = sesion?.correo.orEmpty()
    val rol             = sesion?.rol?.etiqueta.orEmpty()
    val esAdmin         = viewModel.tienePermiso(Permiso.GESTIONAR_USUARIOS)
    val iniciales = "${nombres.firstOrNull() ?: ""}${apellidos.firstOrNull() ?: ""}".uppercase()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi Perfil",
                    style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                    color = Blanco) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AzulOscuro)
            )
        },
        bottomBar = { DulceEsperaBottomBar(navController) },
        containerColor = GrisClaro
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)
            .verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {

            // Avatar y datos
            DulceEsperaCard {
                Row(modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Surface(modifier = Modifier.size(64.dp), shape = CircleShape,
                        color = AzulClaro) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(iniciales, style = MaterialTheme.typography.displayMedium.copy(
                                fontWeight = FontWeight.Bold), color = AzulOscuro)
                        }
                    }
                    Column {
                        Text("$nombres $apellidos",
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontWeight = FontWeight.Bold), color = AzulOscuro)
                        Text(cargo, style = MaterialTheme.typography.bodyMedium, color = GrisNeutro)
                        Text(establecimiento, style = MaterialTheme.typography.bodySmall, color = GrisNeutro)
                        Text(correo, style = MaterialTheme.typography.labelSmall,
                            color = GrisNeutro.copy(alpha = 0.7f))
                        Text("Rol: $rol", style = MaterialTheme.typography.labelSmall,
                            color = AzulMedio)
                    }
                }
            }

            // Configuración — FUNCIONAL
            DulceEsperaCard {
                Text("Configuración", style = MaterialTheme.typography.displaySmall, color = AzulOscuro)
                Spacer(Modifier.height(8.dp))
                OpcionPerfil(Icons.Filled.Person, "Editar datos personales") {
                    navController.navigate(Screen.EditarPerfil.route)
                }
                DividerSutil()
                OpcionPerfil(Icons.Filled.Lock, "Cambiar contraseña") {
                    navController.navigate(Screen.CambiarContrasena.route)
                }
                DividerSutil()
                OpcionPerfil(Icons.Filled.Notifications, "Configurar notificaciones") { }
                DividerSutil()
                OpcionPerfil(Icons.Filled.Sync, "Sincronizar datos") { }
            }

            // Administración y seguridad: visible solo para ADMINISTRADOR. En la compilación de
            // depuración se muestra a todos los roles para probar el control de acceso (PS-02):
            // un REGISTRADOR que entra obtiene "Acceso denegado" y el intento queda auditado.
            if (esAdmin || BuildConfig.DEBUG) {
                DulceEsperaCard {
                    Text("Administración y seguridad", style = MaterialTheme.typography.displaySmall,
                        color = AzulOscuro)
                    Spacer(Modifier.height(8.dp))
                    OpcionPerfil(Icons.Filled.PersonAdd, "Crear cuenta de usuario") {
                        navController.navigate(Screen.RegistroUsuario.route)
                    }
                    DividerSutil()
                    OpcionPerfil(Icons.Filled.Security, "Bitácora de auditoría") {
                        navController.navigate(Screen.Auditoria.route)
                    }
                }
            }

            // Acerca de
            DulceEsperaCard {
                Text("Acerca de", style = MaterialTheme.typography.displaySmall, color = AzulOscuro)
                Spacer(Modifier.height(8.dp))
                OpcionPerfil(Icons.Filled.Info, "Versión ${BuildConfig.VERSION_NAME}",
                    mostrarChevron = false) { }
                DividerSutil()
                OpcionPerfil(Icons.Filled.Help, "Ayuda y soporte") { }
            }

            // Cerrar sesión
            DulceEsperaCard {
                TextButton(onClick = {
                    // Cierra la sesión real (y la registra en auditoría) antes de volver al login
                    viewModel.cerrarSesion {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.Logout, null, tint = RojoRiesgo)
                    Spacer(Modifier.width(8.dp))
                    Text("Cerrar sesión", color = RojoRiesgo,
                        style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun OpcionPerfil(
    icono: ImageVector, titulo: String,
    mostrarChevron: Boolean = true,
    onClick: () -> Unit
) {
    TextButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(icono, null, tint = AzulMedio, modifier = Modifier.size(22.dp))
            Text(titulo, style = MaterialTheme.typography.bodyLarge, color = AzulOscuro,
                modifier = Modifier.weight(1f))
            if (mostrarChevron)
                Icon(Icons.Filled.ChevronRight, null, tint = GrisNeutro,
                    modifier = Modifier.size(18.dp))
        }
    }
}