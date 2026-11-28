package com.dulceespera.app.security

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** PU-01 · Almacenamiento de contraseñas con hash y sal (8.5, 8.24). */
class PasswordHasherTest {

    @Test fun `el hash no contiene la contrasena en texto plano`() {
        val hash = PasswordHasher.hash("Segura2026")
        assertFalse(hash.contains("Segura2026"))
        assertTrue(hash.startsWith("pbkdf2_sha256\$120000\$"))
    }

    @Test fun `la contrasena correcta se verifica`() {
        val hash = PasswordHasher.hash("Segura2026")
        assertTrue(PasswordHasher.verificar("Segura2026", hash))
    }

    @Test fun `una contrasena incorrecta se rechaza`() {
        val hash = PasswordHasher.hash("Segura2026")
        assertFalse(PasswordHasher.verificar("segura2026", hash))
        assertFalse(PasswordHasher.verificar("", hash))
    }

    @Test fun `la misma contrasena produce hashes distintos por la sal aleatoria`() {
        assertNotEquals(PasswordHasher.hash("Segura2026"), PasswordHasher.hash("Segura2026"))
    }

    @Test fun `un valor almacenado malformado nunca autentica`() {
        assertFalse(PasswordHasher.verificar("Segura2026", "Segura2026"))
        assertFalse(PasswordHasher.verificar("Segura2026", "pbkdf2_sha256\$x\$abc\$def"))
        assertFalse(PasswordHasher.verificar("Segura2026", "md5\$1\$AAAA\$BBBB"))
    }
}
