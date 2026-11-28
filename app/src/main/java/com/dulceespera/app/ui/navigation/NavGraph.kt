package com.dulceespera.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.*
import androidx.navigation.compose.*
import com.dulceespera.app.security.EstadoSesion
import com.dulceespera.app.security.MotivoCierre
import com.dulceespera.app.security.Permiso
import com.dulceespera.app.ui.screens.alertas.AlertasScreen
import com.dulceespera.app.ui.screens.gestantes.GestantesScreen
import com.dulceespera.app.ui.screens.gestantes.PerfilGestanteScreen
import com.dulceespera.app.ui.screens.gestantes.RegistrarGestanteScreen
import com.dulceespera.app.ui.screens.home.HomeScreen
import com.dulceespera.app.ui.screens.login.LoginScreen
import com.dulceespera.app.ui.screens.login.RegistroUsuarioScreen
import com.dulceespera.app.ui.screens.login.RecuperarContrasenaScreen
import com.dulceespera.app.ui.screens.perfil.PerfilScreen
import com.dulceespera.app.ui.screens.perfil.EditarPerfilScreen
import com.dulceespera.app.ui.screens.perfil.CambiarContrasenaScreen
import com.dulceespera.app.ui.screens.seguridad.AccesoDenegadoScreen
import com.dulceespera.app.ui.screens.seguridad.AuditoriaScreen
import com.dulceespera.app.viewmodel.AuthViewModel
import kotlinx.coroutines.delay

sealed class Screen(val route: String) {
    object Login                : Screen("login")
    object ConfiguracionInicial : Screen("configuracion-inicial")
    object RegistroUsuario      : Screen("usuarios/nuevo")
    object RecuperarContrasena  : Screen("recuperar")
    object Home                 : Screen("home")
    object Gestantes            : Screen("gestantes")
    object Alertas              : Screen("alertas")
    object Perfil               : Screen("perfil")
    object EditarPerfil         : Screen("perfil/editar")
    object CambiarContrasena    : Screen("perfil/contrasena")
    object Auditoria            : Screen("seguridad/auditoria")
    object RegistrarGestante    : Screen("gestantes/nueva")
    object PerfilGestante       : Screen("gestante/{dni}") {
        fun withDni(dni: String) = "gestante/$dni"
    }
}

/** Rutas accesibles sin sesión. */
private val rutasPublicas = setOf(
    Screen.Login.route, Screen.ConfiguracionInicial.route, Screen.RecuperarContrasena.route
)

@Composable
fun DulceEsperaNavGraph(navController: NavHostController) {
    val auth: AuthViewModel = hiltViewModel()

    // Supervisión de inactividad (ISO/IEC 27002:2022 – 8.5): cada 15 s se comprueba la sesión.
    LaunchedEffect(Unit) {
        while (true) {
            delay(15_000)
            val ruta = navController.currentDestination?.route
            if (ruta != null && ruta !in rutasPublicas && auth.estadoSesion() is EstadoSesion.Expirada) {
                auth.cerrarSesion(MotivoCierre.INACTIVIDAD) { navController.irAlLogin() }
            }
        }
    }

    NavHost(navController = navController, startDestination = Screen.Login.route) {
        // ── Rutas públicas ───────────────────────────────────────────
        composable(Screen.Login.route) {
            LoginScreen(navController = navController)
        }
        composable(Screen.ConfiguracionInicial.route) {
            RegistroUsuarioScreen(navController = navController, configuracionInicial = true)
        }
        composable(Screen.RecuperarContrasena.route) {
            RecuperarContrasenaScreen(navController = navController)
        }

        // ── Rutas protegidas por sesión ──────────────────────────────
        composable(Screen.Home.route) {
            Protegida(auth, navController, "Inicio", Permiso.VER_GESTANTES) { HomeScreen(navController = navController) }
        }
        composable(Screen.Gestantes.route) {
            Protegida(auth, navController, "Gestantes", Permiso.VER_GESTANTES) { GestantesScreen(navController = navController) }
        }
        composable(Screen.RegistrarGestante.route) {
            Protegida(auth, navController, "Registrar gestante", Permiso.REGISTRAR_GESTANTE) {
                RegistrarGestanteScreen(navController = navController)
            }
        }
        composable(Screen.Alertas.route) {
            Protegida(auth, navController, "Alertas", Permiso.VER_GESTANTES) { AlertasScreen(navController = navController) }
        }
        composable(Screen.Perfil.route) {
            Protegida(auth, navController, "Perfil") { PerfilScreen(navController = navController) }
        }
        composable(Screen.EditarPerfil.route) {
            Protegida(auth, navController, "Editar perfil") { EditarPerfilScreen(navController = navController) }
        }
        composable(Screen.CambiarContrasena.route) {
            Protegida(auth, navController, "Cambiar contraseña") { CambiarContrasenaScreen(navController = navController) }
        }
        composable(
            route     = Screen.PerfilGestante.route,
            arguments = listOf(navArgument("dni") { type = NavType.StringType })
        ) { back ->
            Protegida(auth, navController, "Ficha de gestante", Permiso.VER_GESTANTES) {
                PerfilGestanteScreen(
                    navController = navController,
                    dni           = back.arguments?.getString("dni") ?: ""
                )
            }
        }

        // ── Rutas exclusivas del administrador ───────────────────────
        composable(Screen.RegistroUsuario.route) {
            Protegida(auth, navController, "Crear cuenta de usuario", Permiso.GESTIONAR_USUARIOS) {
                RegistroUsuarioScreen(navController = navController, configuracionInicial = false)
            }
        }
        composable(Screen.Auditoria.route) {
            Protegida(auth, navController, "Bitácora de auditoría", Permiso.VER_AUDITORIA) {
                AuditoriaScreen(navController = navController)
            }
        }
    }
}

private fun NavController.irAlLogin() {
    navigate(Screen.Login.route) { popUpTo(0) { inclusive = true } }
}

/**
 * Control de acceso por ruta (ISO/IEC 27002:2022 – 5.15 y 8.3): sin sesión válida se
 * vuelve al login; con sesión pero sin permiso se muestra "Acceso denegado" y se audita.
 */
@Composable
private fun Protegida(
    auth: AuthViewModel,
    navController: NavController,
    recurso: String,
    permiso: Permiso? = null,
    contenido: @Composable () -> Unit
) {
    when (auth.estadoSesion()) {
        is EstadoSesion.Activa -> {
            if (permiso == null || auth.tienePermiso(permiso)) {
                contenido()
            } else {
                LaunchedEffect(recurso) { auth.registrarAccesoDenegado(recurso) }
                AccesoDenegadoScreen(onVolver = { navController.popBackStack() })
            }
        }
        is EstadoSesion.Expirada -> LaunchedEffect(Unit) {
            auth.cerrarSesion(MotivoCierre.INACTIVIDAD) { navController.irAlLogin() }
        }
        EstadoSesion.SinSesion -> LaunchedEffect(Unit) { navController.irAlLogin() }
    }
}
