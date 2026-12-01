package com.example.modestovkk_02_04

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class LoginPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("login_form", Context.MODE_PRIVATE)
    private val keyName = "bank_login_key"

    // Читает сохранённое имя.
    fun readLogin(): String = prefs.getString("login", "") ?: ""

    // Читает и расшифровывает пароль.
    fun readPassword(): String {
        val saved = prefs.getString("password", null) ?: return ""
        val iv = prefs.getString("iv", null) ?: return ""
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        val params = GCMParameterSpec(128, Base64.decode(iv, Base64.NO_WRAP))
        cipher.init(Cipher.DECRYPT_MODE, key(), params)
        return cipher.doFinal(Base64.decode(saved, Base64.NO_WRAP)).toString(Charsets.UTF_8)
    }

    // Записывает логин и зашифрованный пароль.
    fun save(login: String, password: String) {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key())
        val encrypted = cipher.doFinal(password.toByteArray(Charsets.UTF_8))
        prefs.edit()
            .putString("login", login)
            .putString("password", Base64.encodeToString(encrypted, Base64.NO_WRAP))
            .putString("iv", Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
            .apply()
    }

    // Получает ключ устройства или создаёт его впервые.
    private fun key(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore")
        store.load(null)
        val existing = store.getKey(keyName, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance("AES", "AndroidKeyStore")
        val options = KeyGenParameterSpec.Builder(keyName,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .build()
        generator.init(options)
        return generator.generateKey()
    }
}
