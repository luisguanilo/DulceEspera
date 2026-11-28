package com.dulceespera.app.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** PU-03 · Bloqueo tras intentos fallidos (8.5). */
class PoliticaBloqueoTest {

    private val t0 = 1_000_000L

    @Test fun `cuatro fallos no bloquean la cuenta`() {
        var estado = PoliticaBloqueo.Estado()
        repeat(4) { estado = PoliticaBloqueo.registrarFallo(estado, t0) }
        assertEquals(4, estado.intentosFallidos)
        assertFalse(PoliticaBloqueo.estaBloqueado(estado, t0))
    }

    @Test fun `el quinto fallo bloquea durante cinco minutos`() {
        var estado = PoliticaBloqueo.Estado()
        repeat(5) { estado = PoliticaBloqueo.registrarFallo(estado, t0) }
        assertTrue(PoliticaBloqueo.estaBloqueado(estado, t0))
        assertTrue(PoliticaBloqueo.estaBloqueado(estado, t0 + PoliticaBloqueo.DURACION_BLOQUEO_MS - 1))
        assertEquals(5L, PoliticaBloqueo.minutosRestantes(estado, t0))
    }

    @Test fun `el bloqueo vence automaticamente`() {
        var estado = PoliticaBloqueo.Estado()
        repeat(5) { estado = PoliticaBloqueo.registrarFallo(estado, t0) }
        assertFalse(PoliticaBloqueo.estaBloqueado(estado, t0 + PoliticaBloqueo.DURACION_BLOQUEO_MS))
        assertEquals(0L, PoliticaBloqueo.minutosRestantes(estado, t0 + PoliticaBloqueo.DURACION_BLOQUEO_MS))
    }

    @Test fun `un acceso correcto reinicia el contador`() {
        val estado = PoliticaBloqueo.registrarExito()
        assertEquals(0, estado.intentosFallidos)
        assertEquals(0L, estado.bloqueadoHasta)
    }
}
