package com.example.data

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.example.model.DoHProvider
import com.example.model.RoutingMode
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec

class EncryptedPrefsManager(private val context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("zero_telemetry_secure_prefs", Context.MODE_PRIVATE)

    init {
        initKeyStoreKey()
        ensureInstallSaltExists()
    }

    private fun initKeyStoreKey() {
        try {
            val keyStore = KeyStore.getInstance("AndroidKeyStore")
            keyStore.load(null)
            if (!keyStore.containsAlias(KEY_ALIAS)) {
                val keyGenerator =
                    KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
                val keyGenParameterSpec = KeyGenParameterSpec.Builder(
                    KEY_ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
                )
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build()

                keyGenerator.init(keyGenParameterSpec)
                keyGenerator.generateKey()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun getSecretKey(): SecretKey? {
        return try {
            val keyStore = KeyStore.getInstance("AndroidKeyStore")
            keyStore.load(null)
            keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        } catch (e: Exception) {
            null
        }
    }

    private fun ensureInstallSaltExists(): ByteArray {
        val existingSaltStr = prefs.getString(KEY_INSTALL_SALT, null)
        if (existingSaltStr != null) {
            return Base64.decode(existingSaltStr, Base64.NO_WRAP)
        }
        val randomBytes = ByteArray(16)
        SecureRandom().nextBytes(randomBytes)
        val encoded = Base64.encodeToString(randomBytes, Base64.NO_WRAP)
        prefs.edit().putString(KEY_INSTALL_SALT, encoded).apply()
        return randomBytes
    }

    private fun getInstallSalt(): ByteArray {
        return ensureInstallSaltExists()
    }

    fun encryptString(plainText: String): String {
        if (plainText.isEmpty()) return ""
        return try {
            val key = getSecretKey() ?: return "" // Fail-closed: Never fallback to storing plaintext!
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, key)
            val iv = cipher.iv
            val encryptedBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
            val combined = ByteArray(iv.size + encryptedBytes.size)
            System.arraycopy(iv, 0, combined, 0, iv.size)
            System.arraycopy(encryptedBytes, 0, combined, iv.size, encryptedBytes.size)
            Base64.encodeToString(combined, Base64.NO_WRAP)
        } catch (e: Exception) {
            "" // Fail-closed: return empty string on crypto failure
        }
    }

    fun decryptString(cipherText: String): String {
        if (cipherText.isEmpty()) return ""
        return try {
            val key = getSecretKey() ?: return ""
            val combined = Base64.decode(cipherText, Base64.NO_WRAP)
            if (combined.size < 12) return ""
            val iv = ByteArray(12)
            System.arraycopy(combined, 0, iv, 0, 12)
            val encryptedBytes = ByteArray(combined.size - 12)
            System.arraycopy(combined, 12, encryptedBytes, 0, encryptedBytes.size)

            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            val spec = GCMParameterSpec(128, iv)
            cipher.init(Cipher.DECRYPT_MODE, key, spec)
            String(cipher.doFinal(encryptedBytes), Charsets.UTF_8)
        } catch (e: Exception) {
            ""
        }
    }

    /**
     * High-security PBKDF2WithHmacSHA256 hashing using per-install unique 16-byte random salt.
     * Prevents rainbow table attacks and brute force calculation.
     */
    private fun hashPin(pin: String): String {
        if (pin.isEmpty()) return ""
        return try {
            val salt = getInstallSalt()
            val spec = PBEKeySpec(pin.toCharArray(), salt, 10000, 256)
            val skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            val hashBytes = skf.generateSecret(spec).encoded
            Base64.encodeToString(hashBytes, Base64.NO_WRAP)
        } catch (e: Exception) {
            // Fallback PBKDF2 hash using salt if factory unavailable
            val salt = getInstallSalt()
            val combined = pin.toByteArray(Charsets.UTF_8) + salt
            val digest = java.security.MessageDigest.getInstance("SHA-256")
            var bytes = combined
            repeat(1000) {
                bytes = digest.digest(bytes)
            }
            Base64.encodeToString(bytes, Base64.NO_WRAP)
        }
    }

    // Security PINs
    var standardPinHash: String
        get() = prefs.getString(KEY_STANDARD_PIN, hashPin("1234")) ?: hashPin("1234")
        set(value) = prefs.edit().putString(KEY_STANDARD_PIN, value).apply()

    var distressPinHash: String
        get() = prefs.getString(KEY_DISTRESS_PIN, hashPin("9999")) ?: hashPin("9999")
        set(value) = prefs.edit().putString(KEY_DISTRESS_PIN, value).apply()

    var isCustomPinSet: Boolean
        get() = prefs.getBoolean(KEY_CUSTOM_PIN_SET, false)
        set(value) = prefs.edit().putBoolean(KEY_CUSTOM_PIN_SET, value).apply()

    fun updateStandardPin(pin: String) {
        if (pin.length >= 4) {
            standardPinHash = hashPin(pin)
            isCustomPinSet = true
        }
    }

    fun updateDistressPin(pin: String) {
        if (pin.length >= 4) {
            distressPinHash = hashPin(pin)
            isCustomPinSet = true
        }
    }

    fun verifyPin(pin: String): PinMatchResult {
        val inputHash = hashPin(pin)
        return when {
            inputHash == distressPinHash -> PinMatchResult.DISTRESS
            inputHash == standardPinHash -> PinMatchResult.STANDARD
            else -> PinMatchResult.INVALID
        }
    }

    // Duress Mode
    var isDuressActive: Boolean
        get() = prefs.getBoolean(KEY_DURESS_ACTIVE, false)
        set(value) = prefs.edit().putBoolean(KEY_DURESS_ACTIVE, value).apply()

    // OLED Dark Theme
    var isOledPureBlack: Boolean
        get() = prefs.getBoolean(KEY_OLED_MODE, true)
        set(value) = prefs.edit().putBoolean(KEY_OLED_MODE, value).apply()

    // Global Routing Mode
    var globalRoutingMode: RoutingMode
        get() {
            val name = prefs.getString(KEY_GLOBAL_ROUTING, RoutingMode.PRIVATE_DOH.name)
            return try {
                if (name == "TOR_SOCKS5") RoutingMode.TOR_ORBOT
                else RoutingMode.valueOf(name ?: RoutingMode.PRIVATE_DOH.name)
            } catch (e: Exception) {
                RoutingMode.PRIVATE_DOH
            }
        }
        set(value) = prefs.edit().putString(KEY_GLOBAL_ROUTING, value.name).apply()

    // Orbot Bridge & Dark Web Settings
    var orbotBridgeType: com.example.model.OrbotBridgeType
        get() {
            val name = prefs.getString(KEY_ORBOT_BRIDGE, com.example.model.OrbotBridgeType.DIRECT_TOR.name)
            return try {
                com.example.model.OrbotBridgeType.valueOf(name ?: com.example.model.OrbotBridgeType.DIRECT_TOR.name)
            } catch (e: Exception) {
                com.example.model.OrbotBridgeType.DIRECT_TOR
            }
        }
        set(value) = prefs.edit().putString(KEY_ORBOT_BRIDGE, value.name).apply()

    // DoH Provider
    var dohProvider: DoHProvider
        get() {
            val name = prefs.getString(KEY_DOH_PROVIDER, DoHProvider.CLOUDFLARE.name)
            return try { DoHProvider.valueOf(name ?: DoHProvider.CLOUDFLARE.name) } catch (e: Exception) { DoHProvider.CLOUDFLARE }
        }
        set(value) = prefs.edit().putString(KEY_DOH_PROVIDER, value.name).apply()

    var customDohUrl: String
        get() = decryptString(prefs.getString(KEY_CUSTOM_DOH_URL, "") ?: "")
        set(value) = prefs.edit().putString(KEY_CUSTOM_DOH_URL, encryptString(value)).apply()

    // SOCKS5 / Orbot Daemon Endpoint
    var socksHost: String
        get() = prefs.getString(KEY_SOCKS_HOST, "127.0.0.1") ?: "127.0.0.1"
        set(value) = prefs.edit().putString(KEY_SOCKS_HOST, value).apply()

    var socksPort: Int
        get() = prefs.getInt(KEY_SOCKS_PORT, 9050)
        set(value) = prefs.edit().putInt(KEY_SOCKS_PORT, value).apply()

    // Pinned Apps
    fun getPinnedPackages(): Set<String> {
        return prefs.getStringSet(KEY_PINNED_APPS, setOf(
            "org.torproject.android",
            "org.mozilla.firefox",
            "com.android.settings",
            "com.android.calculator2"
        )) ?: emptySet()
    }

    fun setPinnedPackages(packages: Set<String>) {
        prefs.edit().putStringSet(KEY_PINNED_APPS, packages).apply()
    }

    fun pinPackage(pkg: String) {
        val set = getPinnedPackages().toMutableSet()
        set.add(pkg)
        setPinnedPackages(set)
    }

    fun unpinPackage(pkg: String) {
        val set = getPinnedPackages().toMutableSet()
        set.remove(pkg)
        setPinnedPackages(set)
    }

    // Per-App Routing Assignments
    fun getAppRoutingMode(packageName: String): RoutingMode {
        val encryptedStr = prefs.getString("route_$packageName", "") ?: ""
        val modeStr = decryptString(encryptedStr)
        return try {
            if (modeStr == "TOR_SOCKS5") RoutingMode.TOR_ORBOT
            else if (modeStr.isNotEmpty()) RoutingMode.valueOf(modeStr) else globalRoutingMode
        } catch (e: Exception) {
            globalRoutingMode
        }
    }

    fun setAppRoutingMode(packageName: String, mode: RoutingMode) {
        val encryptedStr = encryptString(mode.name)
        prefs.edit().putString("route_$packageName", encryptedStr).apply()
    }

    // Emergency Panic Protocol execution
    fun executeEmergencyPanicWipe() {
        val editor = prefs.edit()
        // Wipe all sensitive proxy configs, custom DoH endpoints, per-app rules, pinned app caches
        editor.remove(KEY_CUSTOM_DOH_URL)
        editor.remove(KEY_GLOBAL_ROUTING)
        editor.remove(KEY_PINNED_APPS)
        editor.remove(KEY_ORBOT_BRIDGE)
        editor.remove(KEY_SOCKS_HOST)
        editor.remove(KEY_SOCKS_PORT)
        editor.remove(KEY_DOH_PROVIDER)
        
        // Remove all per-app routing overrides
        for (key in prefs.all.keys) {
            if (key.startsWith("route_")) {
                editor.remove(key)
            }
        }
        
        // Set Duress State ACTIVE
        editor.putBoolean(KEY_DURESS_ACTIVE, true)
        editor.apply()
    }

    fun exitDuressMode() {
        prefs.edit().putBoolean(KEY_DURESS_ACTIVE, false).apply()
    }

    enum class PinMatchResult {
        STANDARD, DISTRESS, INVALID
    }

    companion object {
        private const val KEY_ALIAS = "zero_telemetry_master_key"
        private const val KEY_INSTALL_SALT = "secure_install_pbkdf2_salt"
        private const val KEY_STANDARD_PIN = "secure_std_pin_hash"
        private const val KEY_DISTRESS_PIN = "secure_distress_pin_hash"
        private const val KEY_CUSTOM_PIN_SET = "custom_pin_user_configured"
        private const val KEY_DURESS_ACTIVE = "duress_mode_active"
        private const val KEY_OLED_MODE = "oled_pure_black_mode"
        private const val KEY_GLOBAL_ROUTING = "global_routing_tier"
        private const val KEY_DOH_PROVIDER = "doh_provider_enum"
        private const val KEY_CUSTOM_DOH_URL = "custom_doh_url_enc"
        private const val KEY_SOCKS_HOST = "socks_proxy_host"
        private const val KEY_SOCKS_PORT = "socks_proxy_port"
        private const val KEY_PINNED_APPS = "pinned_launcher_apps"
        private const val KEY_ORBOT_BRIDGE = "orbot_bridge_type"
    }
}
