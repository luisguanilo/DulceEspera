package com.dulceespera.app.security

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Almacenamiento seguro de contraseñas (ISO/IEC 27002:2022 – 5.17, 8.5 y 8.24).
 *
 * Las contraseñas nunca se guardan en texto plano: se deriva un hash con
 * PBKDF2-HMAC-SHA256, una sal aleatoria de 16 bytes por usuario y 120 000
 * iteraciones. El formato almacenado es:
 *     pbkdf2_sha256$<iteraciones>$<sal Base64>$<hash Base64>
 */
object PasswordHasher {

    private const val PREFIJO = "pbkdf2_sha256"
    private const val ALGORITMO = "PBKDF2WithHmacSHA256"
    const val ITERACIONES = 120_000
    private const val LONGITUD_SAL_BYTES = 16
    private const val LONGITUD_HASH_BITS = 256

    private val aleatorio = SecureRandom()

    fun hash(contrasena: String, iteraciones: Int = ITERACIONES): String {
        val sal = ByteArray(LONGITUD_SAL_BYTES).also { aleatorio.nextBytes(it) }
        val derivado = derivar(contrasena.toCharArray(), sal, iteraciones)
        val b64 = Base64.getEncoder()
        return "$PREFIJO\$$iteraciones\$${b64.encodeToString(sal)}\$${b64.encodeToString(derivado)}"
    }

    /** Compara en tiempo constante para no filtrar información por el tiempo de respuesta. */
    fun verificar(contrasena: String, almacenado: String): Boolean {
        val partes = almacenado.split('$')
        if (partes.size != 4 || partes[0] != PREFIJO) return false
        val iteraciones = partes[1].toIntOrNull() ?: return false
        if (iteraciones < 1) return false
        val b64 = Base64.getDecoder()
        val sal = runCatching { b64.decode(partes[2]) }.getOrNull() ?: return false
        val esperado = runCatching { b64.decode(partes[3]) }.getOrNull() ?: return false
        val calculado = derivar(contrasena.toCharArray(), sal, iteraciones)
        return MessageDigest.isEqual(esperado, calculado)
    }

    private fun derivar(contrasena: CharArray, sal: ByteArray, iteraciones: Int): ByteArray {
        val spec = PBEKeySpec(contrasena, sal, iteraciones, LONGITUD_HASH_BITS)
        return try {
            SecretKeyFactory.getInstance(ALGORITMO).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
            contrasena.fill('\u0000')
        }
    }
}
