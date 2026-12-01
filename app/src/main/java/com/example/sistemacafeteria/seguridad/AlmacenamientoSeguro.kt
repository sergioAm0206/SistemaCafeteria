
package com.example.sistemacafeteria.seguridad

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.nio.ByteBuffer
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

object AlmacenamientoSeguro {

    private const val ALIAS_CLAVE = "clave_token_cafeteria"
    private const val ARCHIVO_PREFERENCIAS = "sesion_segura"
    private const val CLAVE_TOKEN = "token_cifrado"

    private fun obtenerPreferencias(context: Context): SharedPreferences {
        return context.getSharedPreferences(
            ARCHIVO_PREFERENCIAS,
            Context.MODE_PRIVATE
        )
    }

    private fun obtenerClave(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore")
        keyStore.load(null)

        val claveExistente = keyStore.getKey(ALIAS_CLAVE, null)

        if (claveExistente is SecretKey) {
            return claveExistente
        }

        val generador = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            "AndroidKeyStore"
        )

        generador.init(
            KeyGenParameterSpec.Builder(
                ALIAS_CLAVE,
                KeyProperties.PURPOSE_ENCRYPT or
                        KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(
                    KeyProperties.ENCRYPTION_PADDING_NONE
                )
                .setRandomizedEncryptionRequired(true)
                .build()
        )

        return generador.generateKey()
    }

    fun guardarToken(context: Context, token: String) {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, obtenerClave())

        val datosCifrados = cipher.doFinal(
            token.toByteArray(Charsets.UTF_8)
        )

        val iv = cipher.iv

        val resultado = ByteBuffer.allocate(
            4 + iv.size + datosCifrados.size
        ).putInt(iv.size)
            .put(iv)
            .put(datosCifrados)
            .array()

        val tokenCodificado = Base64.encodeToString(
            resultado,
            Base64.NO_WRAP
        )

        obtenerPreferencias(context)
            .edit()
            .putString(CLAVE_TOKEN, tokenCodificado)
            .apply()
    }

    fun obtenerToken(context: Context): String? {
        val tokenCodificado = obtenerPreferencias(context)
            .getString(CLAVE_TOKEN, null) ?: return null

        return try {
            val datos = Base64.decode(
                tokenCodificado,
                Base64.NO_WRAP
            )

            val buffer = ByteBuffer.wrap(datos)
            val longitudIV = buffer.int

            require(longitudIV > 0 && longitudIV <= buffer.remaining())

            val iv = ByteArray(longitudIV)
            buffer.get(iv)

            val datosCifrados = ByteArray(buffer.remaining())
            buffer.get(datosCifrados)

            val cipher = Cipher.getInstance("AES/GCM/NoPadding")

            cipher.init(
                Cipher.DECRYPT_MODE,
                obtenerClave(),
                GCMParameterSpec(128, iv)
            )

            String(
                cipher.doFinal(datosCifrados),
                Charsets.UTF_8
            )
        } catch (e: Exception) {
            eliminarToken(context)
            null
        }
    }

    fun eliminarToken(context: Context) {
        obtenerPreferencias(context)
            .edit()
            .remove(CLAVE_TOKEN)
            .apply()
    }
}
