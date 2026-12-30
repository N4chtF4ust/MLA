package com.mla.data.preferences

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.datastore.core.DataMigration
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

internal object CredentialCipher {
    private const val KEY_ALIAS = "mla-credentials-v1"
    private const val PREFIX = "encrypted:v1:"
    private val credentialNames = setOf(
        "trakt_access_token", "trakt_refresh_token", "trakt_code_verifier",
        "simkl_access_token", "simkl_code_verifier", "real_debrid_api_key",
        "all_debrid_api_key", "torbox_api_key", "supabase_access_token", "supabase_refresh_token"
    )

    @Synchronized
    private fun key(create: Boolean): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        check(create) { "Credential encryption key is unavailable" }
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").apply {
            init(KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build())
        }.generateKey()
    }

    fun encrypt(name: String, value: String): String {
        if (value.isEmpty()) return ""
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key(create = true))
        cipher.updateAAD(name.toByteArray(Charsets.UTF_8))
        val ciphertext = cipher.doFinal(value.toByteArray(Charsets.UTF_8))
        return PREFIX + Base64.encodeToString(cipher.iv + ciphertext, Base64.NO_WRAP)
    }

    fun decrypt(name: String, value: String?): String {
        if (value.isNullOrEmpty() || !value.startsWith(PREFIX)) return ""
        return runCatching {
            val bytes = Base64.decode(value.removePrefix(PREFIX), Base64.NO_WRAP)
            require(bytes.size > 12)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key(create = false), GCMParameterSpec(128, bytes, 0, 12))
            cipher.updateAAD(name.toByteArray(Charsets.UTF_8))
            cipher.doFinal(bytes, 12, bytes.size - 12).toString(Charsets.UTF_8)
        }.getOrDefault("")
    }

    fun isPlaintext(value: String?): Boolean = !value.isNullOrEmpty() && !value.startsWith(PREFIX)

    val migration = object : DataMigration<Preferences> {
        override suspend fun shouldMigrate(currentData: Preferences): Boolean = credentialNames.any {
            isPlaintext(currentData[stringPreferencesKey(it)])
        }

        override suspend fun migrate(currentData: Preferences): Preferences {
            val migrated = currentData.toMutablePreferences()
            for (name in credentialNames) {
                val preference = stringPreferencesKey(name)
                val value = currentData[preference]
                if (isPlaintext(value)) migrated[preference] = encrypt(name, requireNotNull(value))
            }
            return migrated
        }

        override suspend fun cleanUp() = Unit
    }
}
