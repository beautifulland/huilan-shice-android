package com.example.shijian.data

import android.content.Context
import com.example.shijian.BuildConfig

class AiSettings(context: Context) {

    private val sp = context.getSharedPreferences("shijian_ai", Context.MODE_PRIVATE)

    fun keyFromSettings(): String {
        return sp.getString("key", "") ?: ""
    }

    fun key(): String {
        val saved = keyFromSettings()
        if (saved.isNotEmpty()) {
            return saved
        }
        return BuildConfig.AI_API_KEY
    }

    fun saveKey(key: String) {
        sp.edit().putString("key", key.trim()).apply()
    }

    fun model(): String {
        return sp.getString("model", "deepseek-chat") ?: "deepseek-chat"
    }

    fun saveModel(model: String) {
        sp.edit().putString("model", model.trim()).apply()
    }

    fun url(): String {
        return sp.getString("url", "https://api.deepseek.com/chat/completions")
            ?: "https://api.deepseek.com/chat/completions"
    }

    fun saveUrl(url: String) {
        sp.edit().putString("url", url.trim()).apply()
    }

    fun isConfigured(): Boolean {
        return key().isNotEmpty()
    }
}
