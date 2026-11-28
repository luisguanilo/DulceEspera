package com.dulceespera.app.data.repository

import com.dulceespera.app.data.local.dao.UsuarioDao
import com.dulceespera.app.data.local.entity.UsuarioEntity
import com.dulceespera.app.security.GestorSesion
import com.dulceespera.app.security.MotivoCierre
import com.dulceespera.app.security.PasswordHasher
import com.dulceespera.app.security.PasswordPolicy
import com.dulceespera.app.security.Permiso
import com.dulceespera.app.security.PoliticaBloqueo
import com.dulceespera.app.security.Rol
import com.dulceespera.app.security.Sesion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

sealed interface ResultadoLogin {
    data class Exito(val sesion: Sesion) : ResultadoLogin
    data object CredencialesInvalidas : ResultadoLogin
    data class Bloqueado(val minutos: Long) : ResultadoLogin
}

sealed interface ResultadoOperacion {
    data object Exito : ResultadoOperacion
    data class Error(val mensaje: String) : ResultadoOperacion
}

data class DatosNuevoUsuario(
    val correo: String,
    val nombres: String,
    val apellidos: String,
    val cargo: String,
    val establecimiento: String,
    val rol: Rol,
    val contrasena: String
)

/**
 * Autenticación y gestión de cuentas (ISO/IEC 27002:2022 – 5.15, 5.16, 5.17, 5.18 y 8.5).
 */
@Singleton
class AuthRepository @Inject constructor(
    private val usuarioDao: UsuarioDao,
    private val auditoria: AuditoriaRepository,
    private val gestorSesion: GestorSesion
) {
    // Hash de referencia para igualar el tiempo de respuesta cuando el correo no existe.
    private val hashSenuelo: String by lazy { PasswordHasher.hash("senuelo-no-valido-0") }

    suspend fun existenUsuarios(): Boolean = usuarioDao.contar() > 0

    suspend fun login(correo: String, contrasena: String): ResultadoLogin = withContext(Dispatchers.Default) {
        val ahora = System.currentTimeMillis()
        val usuario = usuarioDao.porCorreo(normalizar(correo))

        if (usuario == null || !usuario.activo) {
            PasswordHasher.verificar(contrasena, hashSenuelo)
            auditoria.registrar(EventoAuditoria.LOGIN_FALLIDO, ResultadoAuditoria.FALLO,
                detalle = "Cuenta inexistente o inactiva")
            return@withContext ResultadoLogin.CredencialesInvalidas
        }

        val estado = PoliticaBloqueo.Estado(usuario.intentosFallidos, usuario.bloqueadoHasta)
        if (PoliticaBloqueo.estaBloqueado(estado, ahora)) {
            auditoria.registrar(EventoAuditoria.LOGIN_RECHAZADO_BLOQUEO, ResultadoAuditoria.DENEGADO, usuario.id)
            return@withContext ResultadoLogin.Bloqueado(PoliticaBloqueo.minutosRestantes(estado, ahora))
        }

        if (!PasswordHasher.verificar(contrasena, usuario.hashContrasena)) {
            val nuevo = PoliticaBloqueo.registrarFallo(estado, ahora)
            usuarioDao.actualizarBloqueo(usuario.id, nuevo.intentosFallidos, nuevo.bloqueadoHasta)
            return@withContext if (PoliticaBloqueo.estaBloqueado(nuevo, ahora)) {
                auditoria.registrar(EventoAuditoria.CUENTA_BLOQUEADA, ResultadoAuditoria.DENEGADO, usuario.id,
                    "Bloqueo de ${PoliticaBloqueo.DURACION_BLOQUEO_MS / 60_000} min tras ${PoliticaBloqueo.MAX_INTENTOS} intentos")
                ResultadoLogin.Bloqueado(PoliticaBloqueo.minutosRestantes(nuevo, ahora))
            } else {
                auditoria.registrar(EventoAuditoria.LOGIN_FALLIDO, ResultadoAuditoria.FALLO, usuario.id,
                    "Intento ${nuevo.intentosFallidos} de ${PoliticaBloqueo.MAX_INTENTOS}")
                ResultadoLogin.CredencialesInvalidas
            }
        }

        usuarioDao.actualizarBloqueo(usuario.id, 0, 0L)
        val sesion = gestorSesion.iniciar(
            usuarioId = usuario.id, correo = usuario.correo, nombres = usuario.nombres,
            apellidos = usuario.apellidos, cargo = usuario.cargo,
            establecimiento = usuario.establecimiento, rol = Rol.desde(usuario.rol)
        )
        auditoria.registrar(EventoAuditoria.LOGIN_EXITOSO, ResultadoAuditoria.EXITO, usuario.id,
            "Rol ${sesion.rol.name}")
        ResultadoLogin.Exito(sesion)
    }

    /**
     * Crea una cuenta. Solo un administrador con sesión activa puede hacerlo, salvo la
     * configuración inicial (cuando aún no existe ninguna cuenta), que crea el primer administrador.
     */
    suspend fun registrarUsuario(datos: DatosNuevoUsuario, configuracionInicial: Boolean): ResultadoOperacion =
        withContext(Dispatchers.Default) {
            val actor = gestorSesion.sesionActiva()
            val autorizado = if (configuracionInicial) {
                !existenUsuarios() && datos.rol == Rol.ADMINISTRADOR
            } else {
                gestorSesion.tienePermiso(Permiso.GESTIONAR_USUARIOS)
            }
            if (!autorizado) {
                auditoria.registrar(EventoAuditoria.ACCESO_DENEGADO, ResultadoAuditoria.DENEGADO, actor?.usuarioId,
                    "Creación de cuenta no autorizada")
                return@withContext ResultadoOperacion.Error("No tienes permiso para crear cuentas")
            }
            val correo = normalizar(datos.correo)
            PasswordPolicy.validar(datos.contrasena, correo)?.let { return@withContext ResultadoOperacion.Error(it) }
            if (usuarioDao.porCorreo(correo) != null) {
                return@withContext ResultadoOperacion.Error("Ya existe una cuenta con ese correo")
            }
            val id = try {
                usuarioDao.insertar(
                    UsuarioEntity(
                        correo = correo, nombres = datos.nombres.trim(), apellidos = datos.apellidos.trim(),
                        cargo = datos.cargo.trim(), establecimiento = datos.establecimiento.trim(),
                        rol = datos.rol.name, hashContrasena = PasswordHasher.hash(datos.contrasena),
                        creadoEn = System.currentTimeMillis()
                    )
                )
            } catch (e: Exception) {
                // El índice único sobre `correo` rechaza duplicados creados en paralelo.
                if (usuarioDao.porCorreo(correo) != null) {
                    return@withContext ResultadoOperacion.Error("Ya existe una cuenta con ese correo")
                }
                throw e
            }
            auditoria.registrar(EventoAuditoria.USUARIO_CREADO, ResultadoAuditoria.EXITO, actor?.usuarioId,
                "Cuenta #$id con rol ${datos.rol.name}" + if (configuracionInicial) " (configuración inicial)" else "")
            ResultadoOperacion.Exito
        }

    suspend fun cambiarContrasena(actual: String, nueva: String): ResultadoOperacion = withContext(Dispatchers.Default) {
        val sesion = gestorSesion.sesionActiva()
            ?: return@withContext ResultadoOperacion.Error("Tu sesión expiró. Inicia sesión nuevamente")
        val usuario = usuarioDao.porId(sesion.usuarioId)
            ?: return@withContext ResultadoOperacion.Error("Cuenta no encontrada")
        if (!PasswordHasher.verificar(actual, usuario.hashContrasena)) {
            auditoria.registrar(EventoAuditoria.CONTRASENA_CAMBIO_FALLIDO, ResultadoAuditoria.FALLO, usuario.id,
                "Contraseña actual incorrecta")
            return@withContext ResultadoOperacion.Error("La contraseña actual es incorrecta")
        }
        PasswordPolicy.validar(nueva, usuario.correo)?.let { return@withContext ResultadoOperacion.Error(it) }
        if (PasswordHasher.verificar(nueva, usuario.hashContrasena)) {
            return@withContext ResultadoOperacion.Error("La nueva contraseña debe ser diferente a la actual")
        }
        usuarioDao.actualizarHash(usuario.id, PasswordHasher.hash(nueva))
        auditoria.registrar(EventoAuditoria.CONTRASENA_CAMBIADA, ResultadoAuditoria.EXITO, usuario.id)
        ResultadoOperacion.Exito
    }

    suspend fun actualizarPerfil(nombres: String, apellidos: String, cargo: String, establecimiento: String): ResultadoOperacion {
        val sesion = gestorSesion.sesionActiva()
            ?: return ResultadoOperacion.Error("Tu sesión expiró. Inicia sesión nuevamente")
        val usuario = usuarioDao.porId(sesion.usuarioId) ?: return ResultadoOperacion.Error("Cuenta no encontrada")
        usuarioDao.actualizar(
            usuario.copy(nombres = nombres.trim(), apellidos = apellidos.trim(),
                cargo = cargo.trim(), establecimiento = establecimiento.trim())
        )
        gestorSesion.actualizarDatos(nombres.trim(), apellidos.trim(), cargo.trim(), establecimiento.trim())
        auditoria.registrar(EventoAuditoria.PERFIL_ACTUALIZADO, ResultadoAuditoria.EXITO, usuario.id)
        return ResultadoOperacion.Exito
    }

    suspend fun cerrarSesion(motivo: MotivoCierre) {
        val anterior = gestorSesion.cerrar(motivo) ?: return
        val evento = if (motivo == MotivoCierre.INACTIVIDAD) EventoAuditoria.SESION_EXPIRADA else EventoAuditoria.LOGOUT
        auditoria.registrar(evento, ResultadoAuditoria.EXITO, anterior.usuarioId)
    }

    suspend fun registrarAccesoDenegado(recurso: String) {
        auditoria.registrar(EventoAuditoria.ACCESO_DENEGADO, ResultadoAuditoria.DENEGADO,
            gestorSesion.sesionActiva()?.usuarioId, "Recurso: $recurso")
    }

    private fun normalizar(correo: String) = correo.trim().lowercase()
}
