package com.example.myapplication20.data

import android.content.Context

/** 轻量级应用设置：每日提醒开关 */
class SettingsPrefs(context: Context) {

    private val sp = context.applicationContext
        .getSharedPreferences("word_settings", Context.MODE_PRIVATE)

    var reminderEnabled: Boolean
        get() = sp.getBoolean("reminder_enabled", false)
        set(value) = sp.edit().putBoolean("reminder_enabled", value).apply()
}