package com.dulceespera.app.security

/** Roles del sistema (ISO/IEC 27002:2022 – 5.15 y 5.18). */
enum class Rol(val etiqueta: String) {
    ADMINISTRADOR("Administrador"),
    REGISTRADOR("Personal asistencial");

    companion object {
        fun desde(valor: String): Rol = entries.firstOrNull { it.name == valor } ?: REGISTRADOR
    }
}

/** Acciones protegidas de la aplicación. */
enum class Permiso {
    VER_GESTANTES,
    REGISTRAR_GESTANTE,
    GESTIONAR_USUARIOS,
    VER_AUDITORIA
}

/**
 * Matriz de autorización por rol, con mínimo privilegio (ISO/IEC 27002:2022 – 5.15, 8.2 y 8.3).
 * El personal asistencial solo consulta y registra gestantes; la gestión de
 * cuentas y la bitácora de auditoría quedan reservadas al administrador.
 */
object ControlAcceso {

    private val matriz: Map<Rol, Set<Permiso>> = mapOf(
        Rol.ADMINISTRADOR to Permiso.entries.toSet(),
        Rol.REGISTRADOR to setOf(Permiso.VER_GESTANTES, Permiso.REGISTRAR_GESTANTE)
    )

    fun permite(rol: Rol, permiso: Permiso): Boolean = matriz[rol]?.contains(permiso) == true

    fun permisosDe(rol: Rol): Set<Permiso> = matriz[rol].orEmpty()
}
