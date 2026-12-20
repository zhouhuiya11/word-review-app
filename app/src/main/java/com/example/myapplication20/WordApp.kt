package com.example.myapplication20

import android.app.Application
import android.content.Context
import com.example.myapplication20.data.AppDatabase
import com.example.myapplication20.data.SettingsPrefs
import com.example.myapplication20.data.WordRepository

class WordApp : Application() {

    val repository: WordRepository by lazy {
        WordRepository(AppDatabase.get(this).wordDao())
    }

    val settings: SettingsPrefs by lazy { SettingsPrefs(this) }
}

/** 在 Activity 中获取全局仓库 / 设置 */
fun Context.wordRepository(): WordRepository = (applicationContext as WordApp).repository

fun Context.settingsPrefs(): SettingsPrefs = (applicationContext as WordApp).settings