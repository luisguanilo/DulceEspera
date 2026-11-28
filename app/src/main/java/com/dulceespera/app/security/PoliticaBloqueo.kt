package com.dulceespera.app.security

/**
 * Bloqueo temporal de cuentas tras intentos fallidos (ISO/IEC 27002:2022 – 8.5).
 * Tras [MAX_INTENTOS] fallos consecutivos la cuenta queda bloqueada [DURACION_BLOQUEO_MS].
 */
object PoliticaBloqueo {

    const val MAX_INTENTOS = 5
    const val DURACION_BLOQUEO_MS: Long = 5 * 60 * 1000L

    data class Estado(val intentosFallidos: Int = 0, val bloqueadoHasta: Long = 0L)

    fun estaBloqueado(estado: Estado, ahora: Long): Boolean = estado.bloqueadoHasta > ahora

    fun registrarFallo(estado: Estado, ahora: Long): Estado {
        val intentos = estado.intentosFallidos + 1
        return if (intentos >= MAX_INTENTOS) {
            Estado(intentosFallidos = 0, bloqueadoHasta = ahora + DURACION_BLOQUEO_MS)
        } else {
            Estado(intentosFallidos = intentos, bloqueadoHasta = 0L)
        }
    }

    fun registrarExito(): Estado = Estado()

    /** Minutos que faltan para el desbloqueo, redondeados hacia arriba (mínimo 1). */
    fun minutosRestantes(estado: Estado, ahora: Long): Long {
        val restante = estado.bloqueadoHasta - ahora
        if (restante <= 0) return 0
        return maxOf(1L, (restante + 59_999L) / 60_000L)
    }
}
