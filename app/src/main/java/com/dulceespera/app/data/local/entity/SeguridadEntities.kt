package com.dulceespera.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Cuenta de usuario. Solo se guarda el hash de la contraseña (nunca el texto plano)
 * y el estado de bloqueo por intentos fallidos.
 */
@Entity(tableName = "usuarios", indices = [Index(value = ["correo"], unique = true)])
data class UsuarioEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val correo: String,
    val nombres: String,
    val apellidos: String,
    val cargo: String,
    val establecimiento: String,
    val rol: String,
    val hashContrasena: String,
    val intentosFallidos: Int = 0,
    val bloqueadoHasta: Long = 0,
    val activo: Boolean = true,
    val creadoEn: Long
)

/**
 * Evento de auditoría. No contiene nombres, DNI, teléfonos, diagnósticos ni contraseñas:
 * solo el identificador interno del usuario, el tipo de evento y el resultado.
 */
@Entity(tableName = "auditoria", indices = [Index(value = ["fechaHora"])])
data class AuditoriaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fechaHora: Long,
    val usuarioId: Long?,
    val evento: String,
    val resultado: String,
    val detalle: String
)
