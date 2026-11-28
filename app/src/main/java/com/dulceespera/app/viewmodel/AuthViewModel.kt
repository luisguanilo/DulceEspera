package com.dulceespera.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dulceespera.app.data.repository.AuthRepository
import com.dulceespera.app.data.repository.DatosNuevoUsuario
import com.dulceespera.app.data.repository.ResultadoLogin
import com.dulceespera.app.data.repository.ResultadoOperacion
import com.dulceespera.app.security.EstadoSesion
import com.dulceespera.app.security.GestorSesion
import com.dulceespera.app.security.MotivoCierre
import com.dulceespera.app.security.Permiso
import com.dulceespera.app.security.Sesion
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val cargando: Boolean = false,
    val error: String? = null,
    val exito: Boolean = false
)

data class OperacionUiState(
    val cargando: Boolean = false,
    val error: String? = null,
    val exito: Boolean = false
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val gestorSesion: GestorSesion
) : ViewModel() {

    private val _login = MutableStateFlow(LoginUiState())
    val login: StateFlow<LoginUiState> = _login.asStateFlow()

    private val _operacion = MutableStateFlow(OperacionUiState())
    val operacion: StateFlow<OperacionUiState> = _operacion.asStateFlow()

    /** null mientras se consulta; false si aún no existe ninguna cuenta (configuración inicial). */
    private val _hayUsuarios = MutableStateFlow<Boolean?>(null)
    val hayUsuarios: StateFlow<Boolean?> = _hayUsuarios.asStateFlow()

    fun actualizarHayUsuarios() {
        viewModelScope.launch { _hayUsuarios.value = authRepository.existenUsuarios() }
    }

    fun iniciarSesion(correo: String, contrasena: String) {
        if (_login.value.cargando) return
        _login.value = LoginUiState(cargando = true)
        viewModelScope.launch {
            _login.value = when (val r = authRepository.login(correo, contrasena)) {
                is ResultadoLogin.Exito -> LoginUiState(exito = true)
                ResultadoLogin.CredencialesInvalidas ->
                    LoginUiState(error = "Correo o contraseña incorrectos. Verifica tus datos.")
                is ResultadoLogin.Bloqueado ->
                    LoginUiState(error = "Cuenta bloqueada temporalmente por intentos fallidos. " +
                        "Intenta nuevamente en ${r.minutos} min o comunícate con el administrador.")
            }
        }
    }

    fun limpiarLogin() { _login.value = LoginUiState() }

    fun registrarUsuario(datos: DatosNuevoUsuario, configuracionInicial: Boolean) =
        ejecutar { authRepository.registrarUsuario(datos, configuracionInicial) }

    fun cambiarContrasena(actual: String, nueva: String) =
        ejecutar { authRepository.cambiarContrasena(actual, nueva) }

    fun actualizarPerfil(nombres: String, apellidos: String, cargo: String, establecimiento: String) =
        ejecutar { authRepository.actualizarPerfil(nombres, apellidos, cargo, establecimiento) }

    fun limpiarOperacion() { _operacion.value = OperacionUiState() }

    private fun ejecutar(accion: suspend () -> ResultadoOperacion) {
        if (_operacion.value.cargando) return
        _operacion.value = OperacionUiState(cargando = true)
        viewModelScope.launch {
            val resultado = runCatching { accion() }
                .getOrElse { ResultadoOperacion.Error("No se pudo completar la operación") }
            _operacion.update {
                when (resultado) {
                    ResultadoOperacion.Exito -> OperacionUiState(exito = true)
                    is ResultadoOperacion.Error -> OperacionUiState(error = resultado.mensaje)
                }
            }
        }
    }

    // ── Sesión ───────────────────────────────────────────────────────
    fun sesion(): Sesion? = gestorSesion.sesionActiva()
    fun estadoSesion(): EstadoSesion = gestorSesion.estado()
    fun tienePermiso(permiso: Permiso): Boolean = gestorSesion.tienePermiso(permiso)
    fun consumirMotivoCierre(): MotivoCierre? = gestorSesion.consumirMotivoCierre()

    fun cerrarSesion(motivo: MotivoCierre = MotivoCierre.MANUAL, despues: () -> Unit = {}) {
        viewModelScope.launch {
            authRepository.cerrarSesion(motivo)
            despues()
        }
    }

    fun registrarAccesoDenegado(recurso: String) {
        viewModelScope.launch { authRepository.registrarAccesoDenegado(recurso) }
    }
}
