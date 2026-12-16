package com.example.shijian.data

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom

object PasswordHasher {

    // 存成"随机盐$摘要",这样一样的密码存出来也不一样
    fun hash(password: String): String {
        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)
        val saltText = Base64.encodeToString(salt, Base64.NO_WRAP)
        val digest = sha256(password + saltText)
        return saltText + "$" + Base64.encodeToString(digest, Base64.NO_WRAP)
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
        val saltText = parts[0]
        val expected = try {
            Base64.decode(parts[1], Base64.NO_WRAP)
        } catch (e: Exception) {
            return false
        }
        return sha256(password + saltText).contentEquals(expected)
    }

    fun isLegacy(stored: String): Boolean {
        return !stored.contains("$")
    }

    private fun sha256(text: String): ByteArray {
        val md = MessageDigest.getInstance("SHA-256")
        return md.digest(text.toByteArray())
    }
}
