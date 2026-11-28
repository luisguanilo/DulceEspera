package com.dulceespera.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.dulceespera.app.data.local.entity.AuditoriaEntity
import com.dulceespera.app.data.local.entity.UsuarioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {
    /** ABORT: un correo duplicado lanza excepción en lugar de sobrescribir otra cuenta. */
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(usuario: UsuarioEntity): Long

    @Update
    suspend fun actualizar(usuario: UsuarioEntity)

    @Query("SELECT * FROM usuarios WHERE correo = :correo LIMIT 1")
    suspend fun porCorreo(correo: String): UsuarioEntity?

    @Query("SELECT * FROM usuarios WHERE id = :id LIMIT 1")
    suspend fun porId(id: Long): UsuarioEntity?

    @Query("SELECT COUNT(*) FROM usuarios")
    suspend fun contar(): Int

    @Query("UPDATE usuarios SET intentosFallidos = :intentos, bloqueadoHasta = :bloqueadoHasta WHERE id = :id")
    suspend fun actualizarBloqueo(id: Long, intentos: Int, bloqueadoHasta: Long)

    @Query("UPDATE usuarios SET hashContrasena = :hash WHERE id = :id")
    suspend fun actualizarHash(id: Long, hash: String)
}

@Dao
interface AuditoriaDao {
    @Insert
    suspend fun insertar(evento: AuditoriaEntity): Long

    @Query("SELECT * FROM auditoria ORDER BY fechaHora DESC, id DESC LIMIT :limite")
    fun ultimos(limite: Int): Flow<List<AuditoriaEntity>>
}
