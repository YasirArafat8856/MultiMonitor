package com.multimonitor.crypto

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Hardware-backed key management via the Android Keystore.
 * Phase 1 ships the AES-256-GCM data-at-rest key. The EC identity keypair,
 * ECDH key exchange and HKDF derivation land in Phase 2 (see docs/12).
 */
@Singleton
class KeystoreManager @Inject constructor() {

    private val keyStore: KeyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }

    /** Returns the persistent AES data key, creating it on first use. Non-exportable. */
    fun getOrCreateDataKey(alias: String = DATA_KEY_ALIAS): SecretKey {
        (keyStore.getEntry(alias, null) as? KeyStore.SecretKeyEntry)?.let { return it.secretKey }

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                alias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build(),
        )
        return generator.generateKey()
    }

    fun hasDataKey(alias: String = DATA_KEY_ALIAS): Boolean = keyStore.containsAlias(alias)

    companion object {
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val DATA_KEY_ALIAS = "mm_data_key"
    }
}
