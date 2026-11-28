package com.dulceespera.app.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** PU-05 · Sesión con cierre por inactividad (8.5, 7.7). */
class GestorSesionTest {

    private var ahora = 0L
    private val gestor = GestorSesion(inactividadMaximaMs = 120_000L, reloj = { ahora })

    private fun iniciar(rol: Rol = Rol.REGISTRADOR) =
        gestor.iniciar(7, "obstetra@dulceespera.com", "Obstetra", "Demo", "Obstetra", "P.S. Urpay", rol)

    @Test fun `sin inicio de sesion no hay sesion activa`() {
        assertEquals(EstadoSesion.SinSesion, gestor.estado())
        assertFalse(gestor.tienePermiso(Permiso.VER_GESTANTES))
    }

    @Test fun `la sesion expira tras el tiempo de inactividad`() {
        iniciar()
        ahora = 120_000L
        assertTrue(gestor.estado() is EstadoSesion.Activa)
        ahora = 120_001L
        assertTrue(gestor.estado() is EstadoSesion.Expirada)
        assertNull(gestor.sesionActiva())
        assertFalse(gestor.tienePermiso(Permiso.VER_GESTANTES))
    }

    @Test fun `la actividad del usuario renueva la sesion`() {
        iniciar()
        ahora = 100_000L
        gestor.registrarActividad()
        ahora = 200_000L
        assertTrue(gestor.estado() is EstadoSesion.Activa)
    }

    @Test fun `una sesion expirada no se reactiva con actividad`() {
        iniciar()
        ahora = 500_000L
        gestor.registrarActividad()
        assertTrue(gestor.estado() is EstadoSesion.Expirada)
    }

    @Test fun `cerrar la sesion elimina los permisos y guarda el motivo`() {
        iniciar(Rol.ADMINISTRADOR)
        assertTrue(gestor.tienePermiso(Permiso.VER_AUDITORIA))
        gestor.cerrar(MotivoCierre.INACTIVIDAD)
        assertEquals(EstadoSesion.SinSesion, gestor.estado())
        assertEquals(MotivoCierre.INACTIVIDAD, gestor.consumirMotivoCierre())
        assertNull(gestor.consumirMotivoCierre())
    }
}
