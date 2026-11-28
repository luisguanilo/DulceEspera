package com.dulceespera.app.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/** PU-06 · Minimización de datos personales en la bitácora (8.11, 8.15). */
class SanitizadorTest {

    @Test fun `enmascara DNI telefonos y correos`() {
        val texto = "DNI 47832156, celular 987654321, correo ana.garcia@gmail.com"
        val limpio = Sanitizador.sinDatosPersonales(texto)
        assertFalse(limpio.contains("47832156"))
        assertFalse(limpio.contains("987654321"))
        assertFalse(limpio.contains("ana.garcia@gmail.com"))
        assertEquals("DNI [número], celular [número], correo [correo]", limpio)
    }

    @Test fun `conserva la informacion que no es personal`() {
        assertEquals("Intento 2 de 5", Sanitizador.sinDatosPersonales("Intento 2 de 5"))
        assertEquals("Establecimiento: P.S. Urpay", Sanitizador.sinDatosPersonales("Establecimiento: P.S. Urpay"))
    }

    @Test fun `oculta parcialmente el correo para mostrarlo en pantalla`() {
        assertEquals("ad***@dulceespera.com", Sanitizador.enmascararCorreo("admin@dulceespera.com"))
        assertEquals("[correo]", Sanitizador.enmascararCorreo("sin-arroba"))
    }
}
