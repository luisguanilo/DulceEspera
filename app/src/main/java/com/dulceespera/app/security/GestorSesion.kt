package com.dulceespera.app.security

/** Datos mínimos de la sesión activa. No contiene la contraseña ni su hash. */
data class Sesion(
    val usuarioId: Long,
    val correo: String,
    val nombres: String,
    val apellidos: String,
    val cargo: String,
    val establecimiento: String,
    val rol: Rol,
    val inicio: Long,
    val ultimaActividad: Long
) {
    val nombreCompleto: String get() = "$nombres $apellidos".trim()
}

sealed interface EstadoSesion {
    data object SinSesion : EstadoSesion
    data class Expirada(val sesion: Sesion) : EstadoSesion
    data class Activa(val sesion: Sesion) : EstadoSesion
}

enum class MotivoCierre { MANUAL, INACTIVIDAD }

/**
 * Gestión de la sesión en memoria con cierre por inactividad
 * (ISO/IEC 27002:2022 – 8.5 y 7.7). La sesión no se persiste en disco:
 * al cerrar la aplicación el usuario debe autenticarse de nuevo.
 */
class GestorSesion(
    val inactividadMaximaMs: Long,
    private val reloj: () -> Long = { System.currentTimeMillis() }
) {
    @Volatile private var sesion: Sesion? = null

    /** Motivo del último cierre, para informar al usuario en la pantalla de inicio de sesión. */
    @Volatile var motivoUltimoCierre: MotivoCierre? = null
        private set

    fun iniciar(
        usuarioId: Long, correo: String, nombres: String, apellidos: String,
        cargo: String, establecimiento: String, rol: Rol
    ): Sesion {
        val ahora = reloj()
        val nueva = Sesion(usuarioId, correo, nombres, apellidos, cargo, establecimiento, rol, ahora, ahora)
        sesion = nueva
        motivoUltimoCierre = null
        return nueva
    }

    fun estado(): EstadoSesion {
        val actual = sesion ?: return EstadoSesion.SinSesion
        return if (reloj() - actual.ultimaActividad > inactividadMaximaMs) {
            EstadoSesion.Expirada(actual)
        } else {
            EstadoSesion.Activa(actual)
        }
    }

    fun sesionActiva(): Sesion? = (estado() as? EstadoSesion.Activa)?.sesion

    /** Renueva el temporizador de inactividad; una sesión ya expirada no se reactiva. */
    fun registrarActividad() {
        val actual = sesionActiva() ?: return
        sesion = actual.copy(ultimaActividad = reloj())
    }

    fun tienePermiso(permiso: Permiso): Boolean =
        sesionActiva()?.let { ControlAcceso.permite(it.rol, permiso) } == true

    fun actualizarDatos(nombres: String, apellidos: String, cargo: String, establecimiento: String) {
        val actual = sesion ?: return
        sesion = actual.copy(nombres = nombres, apellidos = apellidos, cargo = cargo, establecimiento = establecimiento)
    }

    /** Cierra la sesión y devuelve la que estaba abierta (para registrarla en auditoría). */
    fun cerrar(motivo: MotivoCierre): Sesion? {
        val anterior = sesion
        sesion = null
        if (anterior != null) motivoUltimoCierre = motivo
        return anterior
    }

    fun consumirMotivoCierre(): MotivoCierre? = motivoUltimoCierre.also { motivoUltimoCierre = null }
}
