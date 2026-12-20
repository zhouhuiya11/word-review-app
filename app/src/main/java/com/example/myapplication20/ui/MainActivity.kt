package com.example.myapplication20.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.myapplication20.R
import com.example.myapplication20.WordApp
import com.example.myapplication20.data.Word
import com.example.myapplication20.reminder.ReminderScheduler
import com.example.myapplication20.widget.WordWidgetProvider
import kotlinx.coroutines.launch

class MainActivity : BaseActivity() {

    private val viewModel: MainViewModel by viewModels()

    private lateinit var swReminder: Switch
    private lateinit var llPreview: LinearLayout
    private lateinit var tvPreviewEmpty: TextView
    private lateinit var tvDue: TextView
    private lateinit var tvMastered: TextView
    private lateinit var tvTotal: TextView
    private lateinit var tvToday: TextView

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            enableReminder()
        } else {
            // 权限被拒绝时的降级处理：不启用系统通知，App 内所有功能照常可用
            val app = application as WordApp
            app.settings.reminderEnabled = false
            swReminder.isChecked = false
            Toast.makeText(
                this,
                "未授予通知权限：已关闭系统提醒，仍可在 App 内查看待复习单词",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun layoutId(): Int = R.layout.activity_main

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tvDue = findViewById(R.id.tv_due)
        tvMastered = findViewById(R.id.tv_mastered)
        tvTotal = findViewById(R.id.tv_total)
        tvToday = findViewById(R.id.tv_today)
        swReminder = findViewById(R.id.sw_reminder)
        llPreview = findViewById(R.id.ll_preview)
        tvPreviewEmpty = findViewById(R.id.tv_preview_empty)

        findViewById<View>(R.id.btn_review).setOnClickListener {
            startActivity(Intent(this, ReviewActivity::class.java))
        }
        findViewById<View>(R.id.btn_words).setOnClickListener {
            startActivity(Intent(this, WordListActivity::class.java))
        }
        findViewById<View>(R.id.btn_quiz).setOnClickListener {
            startActivity(Intent(this, QuizActivity::class.java))
        }
        findViewById<View>(R.id.btn_add_word).setOnClickListener {
            startActivity(Intent(this, WordEditActivity::class.java))
        }

        // 提醒开关：先同步已保存状态，再注册监听
        swReminder.isChecked = (application as WordApp).settings.reminderEnabled
        swReminder.setOnCheckedChangeListener { _, checked ->
            if (checked) {
                if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(
                        this, Manifest.permission.POST_NOTIFICATIONS
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    enableReminder()
                }
            } else {
                val app = application as WordApp
                if (app.settings.reminderEnabled) {
                    app.settings.reminderEnabled = false
                    ReminderScheduler.cancel(this)
                    Toast.makeText(this, "已关闭每日提醒", Toast.LENGTH_SHORT).show()
                }
            }
        }

        findViewById<View>(R.id.btn_test_reminder).setOnClickListener { testReminderNow() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.uiState.collect { render(it) } }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refresh()
        // 数据可能已变化（新增/复习/删除），同步刷新桌面小组件
        WordWidgetProvider.refresh(this)
    }

    private fun render(state: HomeUiState) {
        tvDue.text = state.dueCount.toString()
        tvMastered.text = state.masteredCount.toString()
        tvTotal.text = state.totalCount.toString()
        tvToday.text = "今日已复习 ${state.todayReviewed} 词 · 词库共 ${state.totalCount} 词"
        renderPreview(state.preview)
    }

    private fun renderPreview(list: List<Word>) {
        llPreview.removeAllViews()
        tvPreviewEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        val density = resources.displayMetrics.density
        for (w in list) {
            val tv = TextView(this)
            tv.text = "${w.word}  ${w.phonetic}  ${w.meaning}"
            tv.textSize = 14f
            tv.maxLines = 1
            tv.ellipsize = android.text.TextUtils.TruncateAt.END
            tv.setTextColor(ContextCompat.getColor(this, R.color.text_primary))
            tv.setBackgroundResource(R.drawable.bg_card)
            val padH = (14 * density).toInt()
            val padV = (12 * density).toInt()
            tv.setPadding(padH, padV, padH, padV)
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            lp.bottomMargin = (8 * density).toInt()
            tv.layoutParams = lp
            tv.setOnClickListener {
                val intent = Intent(this, WordDetailActivity::class.java)
                intent.putExtra(WordDetailActivity.EXTRA_WORD_ID, w.id)
                startActivity(intent)
            }
            llPreview.addView(tv)
        }
    }

    private fun enableReminder() {
        (application as WordApp).settings.reminderEnabled = true
        ReminderScheduler.scheduleDaily(this)
        Toast.makeText(this, "已开启每日 20:00 提醒", Toast.LENGTH_SHORT).show()
    }

    private fun testReminderNow() {
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            return
        }
        if (!NotificationManagerCompat.from(this).areNotificationsEnabled()) {
            Toast.makeText(this, "系统通知已关闭，请到系统设置中开启", Toast.LENGTH_LONG).show()
            return
        }
        ReminderScheduler.runNow(this)
        Toast.makeText(this, "正在发送测试提醒…", Toast.LENGTH_SHORT).show()
    }
}