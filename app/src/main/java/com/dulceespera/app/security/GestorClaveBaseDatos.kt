package com.dulceespera.app.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Custodia de la clave de cifrado de la base de datos (ISO/IEC 27002:2022 – 8.24).
 *
 * - La frase de la base SQLCipher es aleatoria (32 bytes) y única por instalación.
 * - Se guarda cifrada con AES-256-GCM usando una clave maestra que vive en el
 *   Android Keystore y no puede extraerse del dispositivo.
 * - Ninguna clave está escrita en el código fuente ni en el APK.
 */
class GestorClaveBaseDatos(private val context: Context) {

    private val prefs get() = context.getSharedPreferences(ARCHIVO_PREFS, Context.MODE_PRIVATE)

    fun existeFrase(): Boolean = prefs.contains(CLAVE_FRASE) && prefs.contains(CLAVE_IV)

    /** Devuelve la frase de la base de datos, creándola la primera vez. */
    fun obtenerFrase(): ByteArray {
        val cifrada = prefs.getString(CLAVE_FRASE, null)
        val iv = prefs.getString(CLAVE_IV, null)
        if (cifrada != null && iv != null) {
            val cipher = Cipher.getInstance(TRANSFORMACION)
            cipher.init(Cipher.DECRYPT_MODE, claveMaestra(), GCMParameterSpec(128, b64d(iv)))
            return cipher.doFinal(b64d(cifrada))
        }
        val aleatorios = ByteArray(32).also { SecureRandom().nextBytes(it) }
        // Se usa la representación hexadecimal (ASCII) como frase para evitar bytes nulos.
        val frase = aleatorios.joinToString("") { "%02x".format(it) }.toByteArray(Charsets.US_ASCII)
        aleatorios.fill(0)
        val cipher = Cipher.getInstance(TRANSFORMACION)
        cipher.init(Cipher.ENCRYPT_MODE, claveMaestra())
        val resultado = cipher.doFinal(frase)
        prefs.edit()
            .putString(CLAVE_FRASE, b64e(resultado))
            .putString(CLAVE_IV, b64e(cipher.iv))
            .commit()
        return frase
    }

    /** Elimina la frase guardada (por ejemplo, si la clave del Keystore se perdió). */
    fun eliminarFrase() {
        prefs.edit().clear().commit()
        runCatching {
            KeyStore.getInstance(PROVEEDOR).apply { load(null) }.deleteEntry(ALIAS)
        }
    }

    private fun claveMaestra(): SecretKey {
        val keyStore = KeyStore.getInstance(PROVEEDOR).apply { load(null) }
        (keyStore.getEntry(ALIAS, null) as? KeyStore.SecretKeyEntry)?.let { return it.secretKey }
        val generador = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, PROVEEDOR)
        generador.init(
            KeyGenParameterSpec.Builder(
                ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return generador.generateKey()
    }

    private fun b64e(datos: ByteArray): String = Base64.getEncoder().encodeToString(datos)
    private fun b64d(texto: String): ByteArray = Base64.getDecoder().decode(texto)

    companion object {
        private const val PROVEEDOR = "AndroidKeyStore"
        private const val ALIAS = "dulceespera_clave_bd"
        private const val TRANSFORMACION = "AES/GCM/NoPadding"
        private const val ARCHIVO_PREFS = "dulceespera_seguridad"
        private const val CLAVE_FRASE = "frase_bd_cifrada"
        private const val CLAVE_IV = "frase_bd_iv"
    }
}
