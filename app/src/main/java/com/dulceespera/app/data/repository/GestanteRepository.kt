package com.dulceespera.app.data.repository

import com.dulceespera.app.data.local.dao.GestanteDao
import com.dulceespera.app.data.local.database.GestanteEntity
import com.dulceespera.app.domain.model.CumplimientoControl
import com.dulceespera.app.domain.model.Gestante
import com.dulceespera.app.domain.model.RiesgoClinico
import com.dulceespera.app.security.GestorSesion
import com.dulceespera.app.security.Permiso
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

sealed interface ResultadoRegistroGestante {
    data object Exito : ResultadoRegistroGestante
    data object Duplicado : ResultadoRegistroGestante
    data object SinPermiso : ResultadoRegistroGestante
}

@Singleton
class GestanteRepository @Inject constructor(
    private val dao: GestanteDao,
    private val auditoria: AuditoriaRepository,
    private val gestorSesion: GestorSesion
) {
    fun getAllGestantes(): Flow<List<Gestante>> =
        dao.getAllGestantes().map { list -> list.map { it.toDomain() } }

    fun getGestantesAltoRiesgo(): Flow<List<Gestante>> =
        dao.getGestantesAltoRiesgo().map { list -> list.map { it.toDomain() } }

    fun getTotalGestantes(): Flow<Int> = dao.getTotalGestantes()
    fun getTotalAltoRiesgo(): Flow<Int> = dao.getTotalAltoRiesgo()
    fun getTotalVencidos(): Flow<Int>  = dao.getTotalVencidos()

    suspend fun getGestanteByDni(dni: String): Gestante? =
        dao.getGestanteByDni(dni)?.toDomain()

    /**
     * Registra una gestante nueva sin sobrescribir fichas existentes
     * (ISO/IEC 27002:2022 – 5.33, 8.26) y deja constancia de la autoría.
     */
    suspend fun registrarGestante(gestante: Gestante): ResultadoRegistroGestante {
        val sesion = gestorSesion.sesionActiva()
        if (sesion == null || !gestorSesion.tienePermiso(Permiso.REGISTRAR_GESTANTE)) {
            auditoria.registrar(EventoAuditoria.ACCESO_DENEGADO, ResultadoAuditoria.DENEGADO,
                sesion?.usuarioId, "Registro de gestante sin permiso")
            return ResultadoRegistroGestante.SinPermiso
        }
        if (dao.getGestanteByDni(gestante.dni) != null) {
            auditoria.registrar(EventoAuditoria.GESTANTE_DUPLICADA_RECHAZADA, ResultadoAuditoria.FALLO,
                sesion.usuarioId, "Establecimiento: ${gestante.establecimiento}")
            return ResultadoRegistroGestante.Duplicado
        }
        return try {
            dao.insertGestante(
                gestante.toEntity().copy(registradoPor = sesion.usuarioId, fechaRegistro = System.currentTimeMillis())
            )
            auditoria.registrar(EventoAuditoria.GESTANTE_REGISTRADA, ResultadoAuditoria.EXITO,
                sesion.usuarioId, "Establecimiento: ${gestante.establecimiento}")
            ResultadoRegistroGestante.Exito
        } catch (e: Exception) {
            // La clave primaria (DNI) rechaza un duplicado creado en paralelo.
            if (dao.getGestanteByDni(gestante.dni) != null) ResultadoRegistroGestante.Duplicado else throw e
        }
    }

    // ── Mappers ─────────────────────────────────────────────────────
    private fun GestanteEntity.toDomain() = Gestante(
        dni                = dni,
        nombres            = nombres,
        apellidos          = apellidos,
        fechaNacimiento    = fechaNacimiento,
        telefono           = telefono,
        direccion          = direccion,
        fur                = fur,
        edadGestacional    = edadGestacional,
        fechaProbableParto = fechaProbableParto,
        riesgoClinico      = RiesgoClinico.valueOf(riesgoClinico),
        cumplimientoControl= CumplimientoControl.valueOf(cumplimientoControl),
        establecimiento    = establecimiento,
        numeroControles    = numeroControles,
        ultimoControl      = ultimoControl,
        proximoControl     = proximoControl,
        activa             = activa
    )

    private fun Gestante.toEntity() = GestanteEntity(
        dni                = dni,
        nombres            = nombres,
        apellidos          = apellidos,
        fechaNacimiento    = fechaNacimiento,
        telefono           = telefono,
        direccion          = direccion,
        fur                = fur,
        edadGestacional    = edadGestacional,
        fechaProbableParto = fechaProbableParto,
        riesgoClinico      = riesgoClinico.name,
        cumplimientoControl= cumplimientoControl.name,
        establecimiento    = establecimiento,
        numeroControles    = numeroControles,
        ultimoControl      = ultimoControl,
        proximoControl     = proximoControl,
        activa             = activa,
        pendienteSync      = true
    )
}
