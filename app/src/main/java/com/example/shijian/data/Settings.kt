package com.example.shijian.data

import android.content.Context

class Settings(context: Context) {

    private val sp = context.getSharedPreferences("shijian_settings", Context.MODE_PRIVATE)

    fun themeMode(): Int {
        return sp.getInt("theme_mode", 0)
    }

    fun setThemeMode(mode: Int) {
        val editor = sp.edit()
        editor.putInt("theme_mode", mode)
        editor.apply()
    }

    fun fontLevel(): Int {
        return sp.getInt("font_level", 1)
    }

    fun setFontLevel(level: Int) {
        val editor = sp.edit()
        editor.putInt("font_level", level)
        editor.apply()
    }

    fun isVertical(): Boolean {
        return sp.getBoolean("vertical", false)
    }

    fun setVertical(vertical: Boolean) {
        val editor = sp.edit()
        editor.putBoolean("vertical", vertical)
        editor.apply()
    }

}
