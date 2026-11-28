package com.dulceespera.app.data.repository

import com.dulceespera.app.data.local.dao.AuditoriaDao
import com.dulceespera.app.data.local.entity.AuditoriaEntity
import com.dulceespera.app.security.Sanitizador
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/** Eventos de seguridad que se registran (ISO/IEC 27002:2022 – 8.15 y 5.28). */
enum class EventoAuditoria(val descripcion: String) {
    LOGIN_EXITOSO("Inicio de sesión"),
    LOGIN_FALLIDO("Inicio de sesión fallido"),
    LOGIN_RECHAZADO_BLOQUEO("Intento sobre cuenta bloqueada"),
    CUENTA_BLOQUEADA("Cuenta bloqueada por intentos fallidos"),
    LOGOUT("Cierre de sesión"),
    SESION_EXPIRADA("Cierre por inactividad"),
    ACCESO_DENEGADO("Acceso denegado por rol"),
    USUARIO_CREADO("Cuenta de usuario creada"),
    CONTRASENA_CAMBIADA("Contraseña cambiada"),
    CONTRASENA_CAMBIO_FALLIDO("Cambio de contraseña rechazado"),
    PERFIL_ACTUALIZADO("Perfil actualizado"),
    GESTANTE_REGISTRADA("Gestante registrada"),
    GESTANTE_DUPLICADA_RECHAZADA("Registro rechazado: DNI duplicado")
}

enum class ResultadoAuditoria { EXITO, FALLO, DENEGADO }

@Singleton
class AuditoriaRepository @Inject constructor(
    private val dao: AuditoriaDao
) {
    /** El detalle se sanea siempre: la bitácora no guarda DNI, teléfonos ni correos. */
    suspend fun registrar(
        evento: EventoAuditoria,
        resultado: ResultadoAuditoria,
        usuarioId: Long? = null,
        detalle: String = ""
    ) {
        runCatching {
            dao.insertar(
                AuditoriaEntity(
                    fechaHora = System.currentTimeMillis(),
                    usuarioId = usuarioId,
                    evento = evento.name,
                    resultado = resultado.name,
                    detalle = Sanitizador.sinDatosPersonales(detalle).take(200)
                )
            )
        }
    }

    fun ultimos(limite: Int = 200): Flow<List<AuditoriaEntity>> = dao.ultimos(limite)
}
