package com.example.core.crypto

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

interface KeyProvider {
    fun getOrCreateAesKey(): SecretKey
}

class AndroidKeyStoreKeyProvider(
    private val alias: String = DEFAULT_KEY_ALIAS
) : KeyProvider {
    override fun getOrCreateAesKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existing = keyStore.getEntry(alias, null) as? KeyStore.SecretKeyEntry
        if (existing != null) {
            return existing.secretKey
        }
        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            ANDROID_KEYSTORE
        )
        val spec = KeyGenParameterSpec.Builder(
            alias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .setRandomizedEncryptionRequired(true)
            .build()
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    companion object {
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val DEFAULT_KEY_ALIAS = "pinkora_diary_aes_key_v1"
    }
}

class InMemoryTestKeyProvider : KeyProvider {
    private val key: SecretKey by lazy {
        val bytes = ByteArray(32).also { SecureRandom().nextBytes(it) }
        SecretKeySpec(bytes, "AES")
    }

    override fun getOrCreateAesKey(): SecretKey = key
}

class DiaryCryptoManager(
    private val keyProvider: KeyProvider = AndroidKeyStoreKeyProvider()
) {
    private val secureRandom = SecureRandom()

    fun encrypt(plaintext: String): String {
        if (plaintext.isEmpty()) return ""
        val key = keyProvider.getOrCreateAesKey()
        val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key)
        val iv = cipher.iv
        val cipherBytes = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
        val ivEncoded = Base64.getEncoder().encodeToString(iv)
        val dataEncoded = Base64.getEncoder().encodeToString(cipherBytes)
        return "$VERSION_PREFIX:$ivEncoded:$dataEncoded"
    }

    fun decrypt(payload: String): String {
        if (payload.isEmpty()) return ""
        val parts = payload.split(":")
        require(parts.size == 3 && parts[0] == VERSION_PREFIX) {
            "Invalid encrypted diary payload format"
        }
        val iv = Base64.getDecoder().decode(parts[1])
        val cipherBytes = Base64.getDecoder().decode(parts[2])
        val key = keyProvider.getOrCreateAesKey()
        val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
        val spec = GCMParameterSpec(GCM_TAG_BITS, iv)
        cipher.init(Cipher.DECRYPT_MODE, key, spec)
        val plainBytes = cipher.doFinal(cipherBytes)
        return String(plainBytes, Charsets.UTF_8)
    }

    fun generateSalt(): String {
        val salt = ByteArray(SALT_BYTES)
        secureRandom.nextBytes(salt)
        return Base64.getEncoder().encodeToString(salt)
    }

    fun hashPin(pin: String, saltBase64: String): String {
        val salt = Base64.getDecoder().decode(saltBase64)
        val spec = PBEKeySpec(pin.toCharArray(), salt, PBKDF2_ITERATIONS, PBKDF2_KEY_BITS)
        return try {
            val factory = SecretKeyFactory.getInstance(PBKDF2_ALGORITHM)
            val hash = factory.generateSecret(spec).encoded
            Base64.getEncoder().encodeToString(hash)
        } finally {
            spec.clearPassword()
        }
    }

    fun verifyPin(pin: String, saltBase64: String, expectedHashBase64: String): Boolean {
        val actual = Base64.getDecoder().decode(hashPin(pin, saltBase64))
        val expected = Base64.getDecoder().decode(expectedHashBase64)
        return MessageDigest.isEqual(actual, expected)
    }

    companion object {
        private const val AES_GCM_TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_TAG_BITS = 128
        private const val VERSION_PREFIX = "v1"
        private const val SALT_BYTES = 16
        private const val PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256"
        private const val PBKDF2_ITERATIONS = 120_000
        private const val PBKDF2_KEY_BITS = 256
    }
}
