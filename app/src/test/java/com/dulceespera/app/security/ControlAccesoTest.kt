package com.dulceespera.app.security

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** PU-04 · Matriz de autorización por rol (5.15, 8.2, 8.3). */
class ControlAccesoTest {

    @Test fun `el administrador tiene todos los permisos`() {
        Permiso.entries.forEach { assertTrue(ControlAcceso.permite(Rol.ADMINISTRADOR, it)) }
    }

    @Test fun `el personal asistencial consulta y registra gestantes`() {
        assertTrue(ControlAcceso.permite(Rol.REGISTRADOR, Permiso.VER_GESTANTES))
        assertTrue(ControlAcceso.permite(Rol.REGISTRADOR, Permiso.REGISTRAR_GESTANTE))
    }

    @Test fun `el personal asistencial no gestiona cuentas ni ve la auditoria`() {
        assertFalse(ControlAcceso.permite(Rol.REGISTRADOR, Permiso.GESTIONAR_USUARIOS))
        assertFalse(ControlAcceso.permite(Rol.REGISTRADOR, Permiso.VER_AUDITORIA))
    }

    @Test fun `un rol desconocido se trata como el de menor privilegio`() {
        assertTrue(Rol.desde("SUPERUSUARIO") == Rol.REGISTRADOR)
    }
}
