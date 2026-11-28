package com.dulceespera.app.security

/** Política mínima de contraseñas (ISO/IEC 27002:2022 – 5.17). */
object PasswordPolicy {

    const val LONGITUD_MINIMA = 8

    /** Devuelve el motivo de rechazo, o null si la contraseña cumple la política. */
    fun validar(contrasena: String, correo: String = ""): String? {
        val usuario = correo.substringBefore('@').trim()
        return when {
            contrasena.isBlank() -> "La contraseña es obligatoria"
            contrasena.length < LONGITUD_MINIMA -> "Mínimo $LONGITUD_MINIMA caracteres"
            contrasena.none { it.isLetter() } -> "Debe incluir al menos una letra"
            contrasena.none { it.isDigit() } -> "Debe incluir al menos un número"
            contrasena.any { it.isWhitespace() } -> "No debe contener espacios"
            usuario.length >= 3 && contrasena.contains(usuario, ignoreCase = true) ->
                "No debe contener tu nombre de usuario"
            else -> null
        }
    }
}
