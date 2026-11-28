package com.dulceespera.app.data.local.dao

import androidx.room.*
import com.dulceespera.app.data.local.database.GestanteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GestanteDao {
    @Query("SELECT * FROM gestantes WHERE activa = 1 ORDER BY apellidos ASC")
    fun getAllGestantes(): Flow<List<GestanteEntity>>

    @Query("SELECT * FROM gestantes WHERE riesgoClinico = 'ALTO' AND activa = 1")
    fun getGestantesAltoRiesgo(): Flow<List<GestanteEntity>>

    @Query("SELECT * FROM gestantes WHERE dni = :dni LIMIT 1")
    suspend fun getGestanteByDni(dni: String): GestanteEntity?

    /**
     * ABORT (antes REPLACE): registrar un DNI existente ya no sobrescribe en silencio
     * la ficha de otra gestante (ISO/IEC 27002:2022 – 5.33 y 8.26).
     */
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertGestante(gestante: GestanteEntity)

    /** Solo para la carga de datos sintéticos de demostración. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarSiNoExiste(gestante: GestanteEntity)

    @Update
    suspend fun updateGestante(gestante: GestanteEntity)

    @Query("UPDATE gestantes SET activa = 0 WHERE dni = :dni")
    suspend fun desactivarGestante(dni: String)

    @Query("SELECT COUNT(*) FROM gestantes WHERE activa = 1")
    fun getTotalGestantes(): Flow<Int>

    @Query("SELECT COUNT(*) FROM gestantes WHERE riesgoClinico = 'ALTO' AND activa = 1")
    fun getTotalAltoRiesgo(): Flow<Int>

    @Query("SELECT COUNT(*) FROM gestantes WHERE cumplimientoControl = 'VENCIDO' AND activa = 1")
    fun getTotalVencidos(): Flow<Int>
}
