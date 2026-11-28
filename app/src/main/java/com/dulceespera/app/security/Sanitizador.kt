package com.dulceespera.app.security

/**
 * Minimización de datos en registros técnicos (ISO/IEC 27002:2022 – 8.11, 8.15 y 5.34).
 * Antes de guardar un detalle en la bitácora se enmascaran DNI, teléfonos y correos,
 * para que la auditoría no se convierta en una segunda copia de datos personales.
 */
object Sanitizador {

    private val correo = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")
    private val numeroLargo = Regex("\\b\\d{7,}\\b")

    fun sinDatosPersonales(texto: String): String =
        texto.replace(correo, "[correo]").replace(numeroLargo, "[número]")

    /** Correo parcialmente oculto para mostrar en pantalla: "ad***@dulceespera.com". */
    fun enmascararCorreo(valor: String): String {
        val usuario = valor.substringBefore('@', missingDelimiterValue = "")
        val dominio = valor.substringAfter('@', missingDelimiterValue = "")
        if (usuario.isEmpty() || dominio.isEmpty()) return "[correo]"
        return usuario.take(2) + "***@" + dominio
    }
}
