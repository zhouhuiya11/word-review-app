package com.example.myapplication20.ui

import android.content.Intent
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.myapplication20.R
import com.example.myapplication20.data.Word
import com.example.myapplication20.domain.SpacedRepetition
import com.example.myapplication20.widget.WordWidgetProvider
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 单词详情 / 预览页：
 * 本地释义 + 例句 + 复习阶段信息；支持朗读发音（TTS）、在线预览英文释义、编辑与删除。
 */
class WordDetailActivity : BaseActivity() {

    companion object {
        const val EXTRA_WORD_ID = "word_id"
    }

    private val viewModel: WordDetailViewModel by viewModels()
    private var wordId: Long = 0L
    private var current: Word? = null

    private lateinit var tvWord: TextView
    private lateinit var tvPhonetic: TextView
    private lateinit var tvStage: TextView
    private lateinit var tvSchedule: TextView
    private lateinit var tvBook: TextView
    private lateinit var tvMeaning: TextView
    private lateinit var tvExample: TextView
    private lateinit var tvOnline: TextView
    private lateinit var pbOnline: ProgressBar

    private var tts: TextToSpeech? = null
    private var ttsReady = false

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

    override fun layoutId(): Int = R.layout.activity_word_detail

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        wordId = intent.getLongExtra(EXTRA_WORD_ID, 0L)

        tvWord = findViewById(R.id.tv_word)
        tvPhonetic = findViewById(R.id.tv_phonetic)
        tvStage = findViewById(R.id.tv_stage)
        tvSchedule = findViewById(R.id.tv_schedule)
        tvBook = findViewById(R.id.tv_book)
        tvMeaning = findViewById(R.id.tv_meaning)
        tvExample = findViewById(R.id.tv_example)
        tvOnline = findViewById(R.id.tv_online)
        pbOnline = findViewById(R.id.pb_online)

        findViewById<View>(R.id.btn_back).setOnClickListener { goBack() }
        findViewById<View>(R.id.btn_online).setOnClickListener {
            current?.let { viewModel.fetchOnline(it.word) }
        }
        findViewById<View>(R.id.btn_edit).setOnClickListener {
            val intent = Intent(this, WordEditActivity::class.java)
            intent.putExtra(WordEditActivity.EXTRA_WORD_ID, wordId)
            startActivity(intent)
        }
        findViewById<View>(R.id.btn_delete).setOnClickListener { confirmDelete() }
        findViewById<View>(R.id.btn_speak).setOnClickListener { speak() }

        // 语音朗读引擎（设备本地 TTS，不需要联网）
        tts = TextToSpeech(this) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
            if (ttsReady) {
                val result = tts?.setLanguage(Locale.US)
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    ttsReady = false
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.observeWord(wordId).collect { w ->
                        if (w == null) {
                            if (!isFinishing) finish()
                        } else {
                            current = w
                            render(w)
                        }
                    }
                }
                launch {
                    viewModel.online.collect { renderOnline(it) }
                }
            }
        }
    }

    private fun render(w: Word) {
        val now = System.currentTimeMillis()
        tvWord.text = w.word
        tvPhonetic.text = w.phonetic.ifBlank { "—" }
        tvStage.text = SpacedRepetition.stageLabel(w.stage)
        tvSchedule.text = when {
            SpacedRepetition.isMastered(w.stage) -> "已掌握 · 共复习 ${w.reviewCount} 次"
            w.nextReviewAt <= now -> "待复习 · 已复习 ${w.reviewCount} 次"
            else -> "下次复习：${dateFormat.format(Date(w.nextReviewAt))}（${SpacedRepetition.stageIntervalLabel(w.stage)}）"
        }
        tvBook.text = "词库：${w.book} · 添加于 ${dateFormat.format(Date(w.createdAt))}"
        tvMeaning.text = w.meaning
        tvExample.text = w.example.ifBlank { "暂无例句" }
    }

    private fun renderOnline(state: OnlineState) {
        pbOnline.visibility = if (state.loading) View.VISIBLE else View.GONE
        if (state.loading) {
            tvOnline.text = "正在请求在线词典…"
            tvOnline.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            return
        }
        if (state.text.isNotEmpty()) {
            tvOnline.text = state.text
            tvOnline.setTextColor(
                ContextCompat.getColor(this, if (state.isError) R.color.danger else R.color.text_secondary)
            )
        }
    }

    private fun speak() {
        val w = current ?: return
        if (!ttsReady) {
            Toast.makeText(this, "设备暂无英文语音包，无法朗读", Toast.LENGTH_SHORT).show()
            return
        }
        tts?.speak(w.word, TextToSpeech.QUEUE_FLUSH, null, "word")
    }

    private fun confirmDelete() {
        val w = current ?: return
        AlertDialog.Builder(this)
            .setTitle("删除单词")
            .setMessage("确定删除“${w.word}”吗？删除后不可恢复。")
            .setPositiveButton("删除") { _, _ ->
                viewModel.delete(w) {
                    Toast.makeText(this, "已删除", Toast.LENGTH_SHORT).show()
                    WordWidgetProvider.refresh(this)
                    finish()
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }

    override fun onDestroy() {
        tts?.shutdown()
        super.onDestroy()
    }
}