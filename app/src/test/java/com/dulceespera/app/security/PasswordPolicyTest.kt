package com.dulceespera.app.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/** PU-02 · Política de contraseñas (5.17). */
class PasswordPolicyTest {

    @Test fun `acepta una contrasena con letras y numeros de 8 o mas caracteres`() {
        assertNull(PasswordPolicy.validar("Control2026", "obstetra@dulceespera.com"))
    }

    @Test fun `rechaza contrasenas cortas`() {
        assertEquals("Mínimo 8 caracteres", PasswordPolicy.validar("abc123"))
    }

    @Test fun `rechaza contrasenas sin numeros o sin letras`() {
        assertNotNull(PasswordPolicy.validar("soloLetras"))
        assertNotNull(PasswordPolicy.validar("12345678"))
    }

    @Test fun `rechaza contrasenas que contienen el usuario del correo`() {
        assertNotNull(PasswordPolicy.validar("obstetra2026", "obstetra@dulceespera.com"))
    }

    @Test fun `rechaza las contrasenas de prueba anteriores`() {
        assertNotNull(PasswordPolicy.validar("admin123", "admin@dulceespera.com"))
        assertNotNull(PasswordPolicy.validar("obs2024"))
    }
}
