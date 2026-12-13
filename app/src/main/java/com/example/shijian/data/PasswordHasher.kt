package com.example.shijian.data

import android.util.Base64
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PasswordHasher {

    private const val ITERATIONS = 10000
    private const val KEY_LENGTH = 256
    private const val SALT_LENGTH = 16

    fun hash(password: String): String {
        val salt = ByteArray(SALT_LENGTH)
        SecureRandom().nextBytes(salt)
        val digest = digest(password, salt)
        return Base64.encodeToString(salt, Base64.NO_WRAP) + "$" +
                Base64.encodeToString(digest, Base64.NO_WRAP)
    }

    fun verify(password: String, stored: String): Boolean {
        // 没有 $ 说明是以前存的明文
        if (!stored.contains("$")) {
            return password == stored
        }
        val parts = stored.split("$")
        if (parts.size != 2) {
            return false
        }
        return try {
            val salt = Base64.decode(parts[0], Base64.NO_WRAP)
            val expected = Base64.decode(parts[1], Base64.NO_WRAP)
            digest(password, salt).contentEquals(expected)
        } catch (e: Exception) {
            false
        }
    }

    fun isLegacy(stored: String): Boolean {
        return !stored.contains("$")
    }

    private fun digest(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }
}
