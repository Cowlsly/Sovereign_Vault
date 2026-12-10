package com.cowlsly.sovereignvault.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys
import com.cowlsly.sovereignvault.util.AppLogger
import java.io.IOException
import java.nio.charset.StandardCharsets
import java.security.Key
import java.security.KeyStore
import java.security.KeyStoreException
import java.security.NoSuchAlgorithmException
import java.security.UnrecoverableEntryException
import java.security.cert.CertificateException
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * KeyManager - Centralized Android Keystore management for Sovereign Vault.
 * 
 * Handles:
 * - Master key generation and retrieval for EncryptedSharedPreferences
 * - AES-GCM encryption/decryption for credential aliases
 * - Key rotation and versioning
 * - Secure key deletion on emergency lock (optional destructive mode)
 * - Non-destructive emergency lock via encrypted flag that blocks operations
 * 
 * All keys are hardware-backed when available (StrongBox/TEE).
 * Keys require user authentication (biometric/PIN) for sensitive operations.
 */
class KeyManager private constructor(private val context: Context) {

    companion object {
        private const val TAG = "KeyManager"
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val MASTER_KEY_ALIAS = "sovereign_vault_master_key"
        private const val CREDENTIAL_KEY_PREFIX = "credential_key_"
        private const val KEY_VERSION_SUFFIX = "_v"
        private const val EMERGENCY_PREFS = "emergency_state"
        @Suppress("UNUSED_PARAMETER")
        private var instance: KeyManager? = null

        fun init(context: Context): KeyManager {
            synchronized(this) {
                if (instance == null) {
                    instance = KeyManager(context.applicationContext)
                }
                return instance!!
            }
        }

        fun getInstance(context: Context): KeyManager {
            synchronized(this) {
                if (instance == null) {
                    instance = KeyManager(context.applicationContext)
                }
                return instance!!
            }
        }

        fun getInstance(): KeyManager? = instance
    }

    private val keyStore: KeyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
    private val masterKeyAlias = MASTER_KEY_ALIAS

    init {
        ensureMasterKeyExists()
    }

    /**
     * Ensure the master key exists for EncryptedSharedPreferences
     */
    private fun ensureMasterKeyExists() {
        try {
            if (!keyStore.containsAlias(masterKeyAlias)) {
                createMasterKey()
            }
            AppLogger.debug(TAG, "Master key verified: $masterKeyAlias")
        } catch (e: Exception) {
            AppLogger.error(TAG, "Failed to verify/create master key", e)
            throw SecurityException("KeyManager initialization failed", e)
        }
    }

    /**
     * Create a new master key with strong security parameters
     */
    private fun createMasterKey() {
        val keyGen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            masterKeyAlias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        ).apply {
            setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            setKeySize(256)
            setUserAuthenticationRequired(true)
            setUserAuthenticationValidityDurationSeconds(300) // 5 minutes
            setInvalidatedByBiometricEnrollment(true)
            setIsStrongBoxBacked(true) // Prefer StrongBox if available
        }.build()
        keyGen.init(spec)
        keyGen.generateKey()
        AppLogger.info(TAG, "Created new master key in Android Keystore")
    }

    /**
     * Get the master key for EncryptedSharedPreferences
     */
    fun getMasterKey(): String = masterKeyAlias

    /**
     * Create or retrieve an EncryptedSharedPreferences instance
     */
    fun getEncryptedPrefs(prefsName: String): EncryptedSharedPreferences {
        val masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC)
        return EncryptedSharedPreferences.create(
            context,
            prefsName,
            masterKeyAlias,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    /**
     * Set or clear the non-destructive emergency lock flag.
     * When active, credential operations fail closed without destroying keys.
     */
    fun setNonDestructiveEmergencyLock(active: Boolean) {
        try {
            val prefs = getEncryptedPrefs(EMERGENCY_PREFS)
            prefs.edit().putBoolean("locked", active).apply()
            AppLogger.warn(TAG, "Non-destructive emergency lock set to $active")
        } catch (e: Exception) {
            AppLogger.error(TAG, "Failed to set non-destructive emergency lock", e)
        }
    }

    /**
     * Check the non-destructive emergency lock flag.
     */
    fun isNonDestructiveEmergencyLocked(): Boolean {
        return try {
            getEncryptedPrefs(EMERGENCY_PREFS).getBoolean("locked", false)
        } catch (e: Exception) {
            AppLogger.error(TAG, "Failed to read emergency lock flag, assuming locked", e)
            true
        }
    }

    /**
     * Generate a new credential encryption key for a specific alias
     * Each credential alias gets its own key for isolation
     */
    fun generateCredentialKey(alias: String): String {
        if (isEmergencyLocked()) {
            throw SecurityException("Vault is emergency locked; cannot generate keys")
        }
        val keyAlias = "$CREDENTIAL_KEY_PREFIX$alias"
        try {
            if (keyStore.containsAlias(keyAlias)) {
                // Key exists, check version and rotate if needed
                return keyAlias
            }

            val keyGen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
            val spec = KeyGenParameterSpec.Builder(
                keyAlias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            ).apply {
                setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                setKeySize(256)
                setUserAuthenticationRequired(true)
                setUserAuthenticationValidityDurationSeconds(600) // 10 minutes for credential ops
                setInvalidatedByBiometricEnrollment(true)
                setIsStrongBoxBacked(true)
            }.build()
            keyGen.init(spec)
            keyGen.generateKey()

            AppLogger.info(TAG, "Generated credential key for alias: $alias")
            return keyAlias
        } catch (e: Exception) {
            AppLogger.error(TAG, "Failed to generate credential key for $alias", e)
            throw SecurityException("Credential key generation failed", e)
        }
    }

    /**
     * Encrypt data using a credential-specific key
     * Returns Base64-encoded ciphertext with IV prepended
     */
    fun encryptCredential(alias: String, plaintext: String): String {
        if (isEmergencyLocked()) {
            throw SecurityException("Vault is emergency locked; cannot encrypt")
        }
        val keyAlias = generateCredentialKey(alias)
        return try {
            val secretKey = getSecretKey(keyAlias)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, secretKey)

            val iv = cipher.iv
            val ciphertext = cipher.doFinal(plaintext.toByteArray(StandardCharsets.UTF_8))

            // Prepend IV to ciphertext: IV (12 bytes) + ciphertext
            val combined = ByteArray(iv.size + ciphertext.size)
            System.arraycopy(iv, 0, combined, 0, iv.size)
            System.arraycopy(ciphertext, 0, combined, iv.size, ciphertext.size)

            Base64.encodeToString(combined, Base64.NO_WRAP)
        } catch (e: Exception) {
            AppLogger.error(TAG, "Encryption failed for alias: $alias", e)
            throw SecurityException("Credential encryption failed", e)
        }
    }

    /**
     * Decrypt data using a credential-specific key
     * Expects Base64-encoded ciphertext with IV prepended
     */
    fun decryptCredential(alias: String, encryptedBase64: String): String {
        if (isEmergencyLocked()) {
            throw SecurityException("Vault is emergency locked; cannot decrypt")
        }
        val keyAlias = "$CREDENTIAL_KEY_PREFIX$alias"
        return try {
            val combined = Base64.decode(encryptedBase64, Base64.NO_WRAP)
            val ivSize = 12 // GCM standard IV size
            val iv = combined.copyOfRange(0, ivSize)
            val ciphertext = combined.copyOfRange(ivSize, combined.size)

            val secretKey = getSecretKey(keyAlias)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            val spec = GCMParameterSpec(128, iv) // 128-bit auth tag
            cipher.init(Cipher.DECRYPT_MODE, secretKey, spec)

            val plaintext = cipher.doFinal(ciphertext)
            String(plaintext, StandardCharsets.UTF_8)
        } catch (e: Exception) {
            AppLogger.error(TAG, "Decryption failed for alias: $alias", e)
            throw SecurityException("Credential decryption failed", e)
        }
    }

    /**
     * Retrieve a SecretKey from the Keystore
     */
    private fun getSecretKey(alias: String): SecretKey {
        val entry = keyStore.getEntry(alias, null) as KeyStore.SecretKeyEntry
            ?: throw KeyStoreException("No secret key entry for alias: $alias")
        return entry.secretKey
    }

    /**
     * Delete a credential key (used for revocation)
     */
    fun deleteCredentialKey(alias: String): Boolean {
        val keyAlias = "$CREDENTIAL_KEY_PREFIX$alias"
        return try {
            if (keyStore.containsAlias(keyAlias)) {
                keyStore.deleteEntry(keyAlias)
                AppLogger.info(TAG, "Deleted credential key for alias: $alias")
                true
            } else {
                false
            }
        } catch (e: Exception) {
            AppLogger.error(TAG, "Failed to delete credential key for $alias", e)
            false
        }
    }

    /**
     * Rotate a credential key (generate new version, re-encrypt data)
     */
    fun rotateCredentialKey(alias: String, currentEncryptedData: String): String {
        if (isEmergencyLocked()) {
            throw SecurityException("Vault is emergency locked; cannot rotate keys")
        }
        val oldKeyAlias = "$CREDENTIAL_KEY_PREFIX$alias"
        val newKeyAlias = "${oldKeyAlias}${KEY_VERSION_SUFFIX}${System.currentTimeMillis()}"

        try {
            // Decrypt with old key
            val plaintext = decryptCredential(alias, currentEncryptedData)

            // Delete old key
            keyStore.deleteEntry(oldKeyAlias)

            // Generate new key with new alias
            val keyGen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
            val spec = KeyGenParameterSpec.Builder(
                newKeyAlias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            ).apply {
                setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                setKeySize(256)
                setUserAuthenticationRequired(true)
                setUserAuthenticationValidityDurationSeconds(600)
                setInvalidatedByBiometricEnrollment(true)
                setIsStrongBoxBacked(true)
            }.build()
            keyGen.init(spec)
            keyGen.generateKey()

            // Encrypt with new key (using the original alias for consistency)
            // We'll store the version mapping separately
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            val secretKey = getSecretKey(newKeyAlias)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey)

            val iv = cipher.iv
            val ciphertext = cipher.doFinal(plaintext.toByteArray(StandardCharsets.UTF_8))

            val combined = ByteArray(iv.size + ciphertext.size)
            System.arraycopy(iv, 0, combined, 0, iv.size)
            System.arraycopy(ciphertext, 0, combined, iv.size, ciphertext.size)

            AppLogger.info(TAG, "Rotated credential key for alias: $alias")
            return Base64.encodeToString(combined, Base64.NO_WRAP)
        } catch (e: Exception) {
            AppLogger.error(TAG, "Key rotation failed for alias: $alias", e)
            throw SecurityException("Credential key rotation failed", e)
        }
    }

    /**
     * Emergency lock: By default non-destructive (sets reversible flag that blocks operations).
     * Pass destructive=true to irreversibly destroy all keys (original behaviour).
     */
    fun emergencyLock(destructive: Boolean = false): Boolean {
        return try {
            setNonDestructiveEmergencyLock(true)
            if (destructive) {
                // Delete all credential keys
                val aliases = keyStore.aliases()
                val credentialAliases = mutableListOf<String>()
                while (aliases.hasMoreElements()) {
                    val alias = aliases.nextElement()
                    if (alias.startsWith(CREDENTIAL_KEY_PREFIX)) {
                        credentialAliases.add(alias)
                    }
                }
                credentialAliases.forEach { keyStore.deleteEntry(it) }

                // Delete master key
                if (keyStore.containsAlias(masterKeyAlias)) {
                    keyStore.deleteEntry(masterKeyAlias)
                }
            }

            AppLogger.warn(TAG, "EMERGENCY LOCK EXECUTED - destructive=$destructive")
            true
        } catch (e: Exception) {
            AppLogger.error(TAG, "Emergency lock failed", e)
            false
        }
    }

    /**
     * Check if emergency lock is active (non-destructive flag or keys destroyed)
     */
    fun isEmergencyLocked(): Boolean {
        return isNonDestructiveEmergencyLocked() || try {
            !keyStore.containsAlias(masterKeyAlias)
        } catch (e: Exception) {
            true // Assume locked if we can't check
        }
    }

    /**
     * Check if hardware-backed keystore is available
     */
    fun isHardwareBacked(): Boolean {
        try {
            val entry = keyStore.getEntry(masterKeyAlias, null) as? KeyStore.SecretKeyEntry
            return entry?.secretKey?.let { key ->
                val provider = key.getEncoded()?.let {
                    // This is a heuristic - StrongBox keys have specific provider
                    keyStore.getCertificate(masterKeyAlias)?.let {
                        // Check if key is inside StrongBox
                        java.lang.Class.forName("android.security.keystore.KeyProperties")
                            .getMethod("isInsideSecureHardware", Key::class.java)
                            .invoke(null, key) as Boolean
                    } ?: false
                } ?: false
            } ?: false
        } catch (e: Exception) {
            return false
        }
    }

    /**
     * Get key attestation certificate chain for verification
     */
    fun getKeyAttestation(alias: String): Array<java.security.cert.Certificate>? {
        return try {
            keyStore.getCertificateChain("$CREDENTIAL_KEY_PREFIX$alias")
        } catch (e: Exception) {
            AppLogger.error(TAG, "Failed to get attestation for $alias", e)
            null
        }
    }

    /**
     * List all credential aliases
     */
    fun listCredentialAliases(): List<String> {
        val aliases = mutableListOf<String>()
        try {
            val enumeration = keyStore.aliases()
            while (enumeration.hasMoreElements()) {
                val alias = enumeration.nextElement()
                if (alias.startsWith(CREDENTIAL_KEY_PREFIX) && !alias.contains(KEY_VERSION_SUFFIX)) {
                    aliases.add(alias.substring(CREDENTIAL_KEY_PREFIX.length))
                }
            }
        } catch (e: Exception) {
            AppLogger.error(TAG, "Failed to list credential aliases", e)
        }
        return aliases
    }
}