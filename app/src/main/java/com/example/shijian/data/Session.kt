package com.example.shijian.data

import android.content.Context

class Session(context: Context) {

    private val sp = context.getSharedPreferences("shijian_session", Context.MODE_PRIVATE)

    fun isLoggedIn(): Boolean {
        return sp.getBoolean("logged_in", false)
    }

    fun login(userId: Int, account: String) {
        sp.edit()
            .putBoolean("logged_in", true)
            .putInt("user_id", userId)
            .putString("account", account)
            .apply()
    }

    fun logout() {
        // 只改登录状态,记住的账号密码不动
        sp.edit().putBoolean("logged_in", false).apply()
    }

    fun userId(): Int {
        return sp.getInt("user_id", -1)
    }

    fun account(): String {
        return sp.getString("account", "") ?: ""
    }

    fun setRemember(remember: Boolean, account: String, password: String) {
        val editor = sp.edit()
        editor.putBoolean("remember", remember)
        if (remember) {
            editor.putString("remember_account", account)
            editor.putString("remember_password", password)
        } else {
            editor.remove("remember_account")
            editor.remove("remember_password")
        }
        editor.apply()
    }

    fun isRemember(): Boolean {
        return sp.getBoolean("remember", false)
    }

    fun rememberAccount(): String {
        return sp.getString("remember_account", "") ?: ""
    }

    fun rememberPassword(): String {
        return sp.getString("remember_password", "") ?: ""
    }
}
