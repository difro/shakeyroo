package com.example.shakeyroo

import android.content.Context
import android.content.SharedPreferences

object Prefs {
    private const val PREF_NAME = "shakeyroo_prefs"
    private const val KEY_SENSITIVITY_LEVEL = "sensitivity_level"
    private const val KEY_MODE = "shake_mode"

    const val MODE_TOGGLE = 0      // 자동 회전 On/Off 토글
    const val MODE_PORTRAIT = 1    // 세로 고정 ↔ 자동 회전

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun getSensitivityLevel(context: Context): Int {
        return getPrefs(context).getInt(KEY_SENSITIVITY_LEVEL, ShakeDetector.DEFAULT_LEVEL)
    }

    fun setSensitivityLevel(context: Context, level: Int) {
        getPrefs(context).edit().putInt(KEY_SENSITIVITY_LEVEL, level).apply()
    }

    fun getMode(context: Context): Int {
        return getPrefs(context).getInt(KEY_MODE, MODE_TOGGLE)
    }

    fun setMode(context: Context, mode: Int) {
        getPrefs(context).edit().putInt(KEY_MODE, mode).apply()
    }
}
