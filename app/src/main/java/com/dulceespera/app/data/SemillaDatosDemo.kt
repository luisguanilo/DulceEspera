package com.dulceespera.app.data

import com.dulceespera.app.data.local.dao.GestanteDao
import com.dulceespera.app.data.local.dao.UsuarioDao
import com.dulceespera.app.data.local.database.GestanteEntity
import com.dulceespera.app.data.local.entity.UsuarioEntity
import com.dulceespera.app.security.PasswordHasher
import com.dulceespera.app.security.Rol
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Datos SINTÉTICOS para demostración y pruebas (ISO/IEC 27002:2022 – 8.11 y 8.33).
 * Solo se cargan en la compilación de depuración (BuildConfig.CARGAR_DATOS_DEMO);
 * la versión release no incluye cuentas ni gestantes precargadas.
 * Los DNI, nombres y teléfonos son ficticios y no corresponden a personas reales.
 */
@Singleton
class SemillaDatosDemo @Inject constructor(
    private val usuarioDao: UsuarioDao,
    private val gestanteDao: GestanteDao
) {
    suspend fun cargar() {
        if (usuarioDao.contar() == 0) {
            val ahora = System.currentTimeMillis()
            usuarioDao.insertar(
                UsuarioEntity(
                    correo = CORREO_ADMIN, nombres = "Administrador", apellidos = "DulceEspera",
                    cargo = "Responsable TI", establecimiento = "RIS Pataz",
                    rol = Rol.ADMINISTRADOR.name, hashContrasena = PasswordHasher.hash(CLAVE_ADMIN),
                    creadoEn = ahora
                )
            )
            usuarioDao.insertar(
                UsuarioEntity(
                    correo = CORREO_OBSTETRA, nombres = "Obstetra", apellidos = "Demostración",
                    cargo = "Obstetra", establecimiento = "P.S. Urpay",
                    rol = Rol.REGISTRADOR.name, hashContrasena = PasswordHasher.hash(CLAVE_OBSTETRA),
                    creadoEn = ahora
                )
            )
        }
        if (gestanteDao.getTotalGestantes().first() > 0) return
        gestantesSinteticas.forEach { gestanteDao.insertarSiNoExiste(it) }
    }

    companion object {
        const val CORREO_ADMIN = "admin@dulceespera.com"
        const val CLAVE_ADMIN = "Segura2026"
        const val CORREO_OBSTETRA = "obstetra@dulceespera.com"
        const val CLAVE_OBSTETRA = "Control2026"

        private val gestantesSinteticas = listOf(
            GestanteEntity(
                dni = "47832156", nombres = "Ana María", apellidos = "García López",
                fur = "12/10/2025", edadGestacional = 28, fechaProbableParto = "19/07/2026",
                riesgoClinico = "ALTO", cumplimientoControl = "VENCIDO", establecimiento = "P.S. Urpay",
                numeroControles = 3, ultimoControl = "15/05/2026", proximoControl = "02/06/2026",
                telefono = "987654321"
            ),
            GestanteEntity(
                dni = "87654321", nombres = "Rosa", apellidos = "Quispe Mamani",
                fur = "20/01/2026", edadGestacional = 22, fechaProbableParto = "27/10/2026",
                riesgoClinico = "MODERADO", cumplimientoControl = "PENDIENTE", establecimiento = "P.S. Taurija",
                numeroControles = 2, ultimoControl = "20/05/2026", proximoControl = "20/06/2026",
                telefono = "976543210"
            ),
            GestanteEntity(
                dni = "11223344", nombres = "Carmen Luisa", apellidos = "Torres Vega",
                fur = "15/11/2025", edadGestacional = 34, fechaProbableParto = "22/08/2026",
                riesgoClinico = "BAJO", cumplimientoControl = "AL_DIA", establecimiento = "Hospital Tayabamba",
                numeroControles = 7, ultimoControl = "25/05/2026", proximoControl = "25/06/2026",
                telefono = "965432109"
            ),
            GestanteEntity(
                dni = "55667788", nombres = "Lucía", apellidos = "Mendoza Cruz",
                fur = "05/03/2026", edadGestacional = 16, fechaProbableParto = "10/12/2026",
                riesgoClinico = "BAJO", cumplimientoControl = "AL_DIA", establecimiento = "P.S. Huaylillas",
                numeroControles = 1, ultimoControl = "10/05/2026", proximoControl = "10/07/2026",
                telefono = "954321098"
            ),
            GestanteEntity(
                dni = "99001122", nombres = "María Elena", apellidos = "Ramos Flores",
                fur = "01/10/2025", edadGestacional = 39, fechaProbableParto = "08/07/2026",
                riesgoClinico = "ALTO", cumplimientoControl = "AL_DIA", establecimiento = "Hospital Pataz",
                numeroControles = 9, ultimoControl = "28/05/2026", proximoControl = "05/07/2026",
                telefono = "943210987"
            ),
            GestanteEntity(
                dni = "33445566", nombres = "Sandra", apellidos = "Llanos Pérez",
                fur = "14/12/2025", edadGestacional = 25, fechaProbableParto = "21/09/2026",
                riesgoClinico = "MODERADO", cumplimientoControl = "PENDIENTE", establecimiento = "P.S. Buldibuyo",
                numeroControles = 4, ultimoControl = "18/05/2026", proximoControl = "18/06/2026",
                telefono = "932109876"
            )
        )
    }
}
