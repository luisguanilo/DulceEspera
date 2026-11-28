package com.dulceespera.app.data.local.database

import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.dulceespera.app.data.local.dao.AuditoriaDao
import com.dulceespera.app.data.local.dao.GestanteDao
import com.dulceespera.app.data.local.dao.UsuarioDao
import com.dulceespera.app.data.local.entity.AuditoriaEntity
import com.dulceespera.app.data.local.entity.UsuarioEntity
import com.dulceespera.app.security.GestorClaveBaseDatos
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory

@Entity(tableName = "gestantes")
data class GestanteEntity(
    @PrimaryKey val dni: String,
    val nombres: String,
    val apellidos: String,
    val fechaNacimiento: String = "",
    val telefono: String = "",
    val direccion: String = "",
    val fur: String,
    val edadGestacional: Int,
    val fechaProbableParto: String = "",
    val riesgoClinico: String = "BAJO",
    val cumplimientoControl: String = "AL_DIA",
    val establecimiento: String = "",
    val numeroControles: Int = 0,
    val ultimoControl: String = "",
    val proximoControl: String = "",
    val activa: Boolean = true,
    val pendienteSync: Boolean = false,
    /** Autoría del registro (id interno del usuario) y fecha, para trazabilidad. */
    val registradoPor: Long? = null,
    val fechaRegistro: Long? = null
)

@Database(
    entities = [GestanteEntity::class, UsuarioEntity::class, AuditoriaEntity::class],
    version = 2,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun gestanteDao(): GestanteDao
    abstract fun usuarioDao(): UsuarioDao
    abstract fun auditoriaDao(): AuditoriaDao

    companion object {
        const val DATABASE_NAME = "dulceespera_db"

        /**
         * Migración explícita v1 → v2 (ISO/IEC 27002:2022 – 8.32 y 8.13).
         * Sustituye a fallbackToDestructiveMigration(), que borraba todos los
         * registros de gestantes cada vez que cambiaba el esquema.
         */
        val MIGRACION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `gestantes` ADD COLUMN `registradoPor` INTEGER")
                db.execSQL("ALTER TABLE `gestantes` ADD COLUMN `fechaRegistro` INTEGER")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `usuarios` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`correo` TEXT NOT NULL, `nombres` TEXT NOT NULL, `apellidos` TEXT NOT NULL, " +
                        "`cargo` TEXT NOT NULL, `establecimiento` TEXT NOT NULL, `rol` TEXT NOT NULL, " +
                        "`hashContrasena` TEXT NOT NULL, `intentosFallidos` INTEGER NOT NULL, " +
                        "`bloqueadoHasta` INTEGER NOT NULL, `activo` INTEGER NOT NULL, `creadoEn` INTEGER NOT NULL)"
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_usuarios_correo` ON `usuarios` (`correo`)")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `auditoria` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `fechaHora` INTEGER NOT NULL, " +
                        "`usuarioId` INTEGER, `evento` TEXT NOT NULL, `resultado` TEXT NOT NULL, " +
                        "`detalle` TEXT NOT NULL)"
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_auditoria_fechaHora` ON `auditoria` (`fechaHora`)")
            }
        }

        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: construir(context.applicationContext).also { INSTANCE = it }
            }

        /**
         * Base de datos cifrada en reposo con SQLCipher (AES-256) – ISO/IEC 27002:2022 8.24.
         */
        private fun construir(context: Context): AppDatabase {
            System.loadLibrary("sqlcipher")
            val gestorClave = GestorClaveBaseDatos(context)
            val archivo = context.getDatabasePath(DATABASE_NAME)

            // Una base creada por la versión 0.1.0 no estaba cifrada y solo contenía datos
            // sintéticos de demostración: se elimina para crearla de nuevo, ya cifrada.
            if (archivo.exists() && !gestorClave.existeFrase()) {
                context.deleteDatabase(DATABASE_NAME)
            }

            val frase = try {
                gestorClave.obtenerFrase()
            } catch (e: Exception) {
                // La clave del Keystore no está disponible (p. ej., datos restaurados en otro
                // equipo): la base ya no puede descifrarse, así que se crea una nueva.
                gestorClave.eliminarFrase()
                context.deleteDatabase(DATABASE_NAME)
                gestorClave.obtenerFrase()
            }

            return Room.databaseBuilder(context, AppDatabase::class.java, DATABASE_NAME)
                .openHelperFactory(SupportOpenHelperFactory(frase))
                .addMigrations(MIGRACION_1_2)
                .build()
        }
    }
}
