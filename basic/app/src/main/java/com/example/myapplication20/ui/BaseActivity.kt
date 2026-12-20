package com.example.myapplication20.ui

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.myapplication20.R

/**
 * Activity 基类：统一处理 Android 15+ 强制 Edge-to-Edge 的系统栏内边距，
 * 并给内容区加 16dp 左右边距，避免内容被状态栏 / 导航栏遮挡。
 */
abstract class BaseActivity : AppCompatActivity() {

    abstract fun layoutId(): Int

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(layoutId())
        val root = findViewById<View>(R.id.root) ?: return
        val horizontal = (16 * resources.displayMetrics.density).toInt()
        val vertical = (8 * resources.displayMetrics.density).toInt()
        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(horizontal, bars.top + vertical, horizontal, bars.bottom + vertical)
            insets
        }
    }

    protected fun goBack() {
        finish()
    }
}