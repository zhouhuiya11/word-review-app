package com.example.myapplication20.ui

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.myapplication20.R
import com.example.myapplication20.data.Word
import com.example.myapplication20.domain.ReviewRating
import com.example.myapplication20.domain.SpacedRepetition
import kotlinx.coroutines.launch

/**
 * 艾宾浩斯复习页：逐张展示到期单词卡片，
 * 先回忆再“显示释义”，然后根据“忘记了 / 模糊 / 认识”更新复习阶段。
 */
class ReviewActivity : BaseActivity() {

    private val viewModel: ReviewViewModel by viewModels()

    private lateinit var pbLoading: ProgressBar
    private lateinit var llCard: LinearLayout
    private lateinit var llDone: LinearLayout
    private lateinit var tvProgress: TextView
    private lateinit var tvWord: TextView
    private lateinit var tvPhonetic: TextView
    private lateinit var tvStage: TextView
    private lateinit var tvMeaning: TextView
    private lateinit var tvExample: TextView
    private lateinit var tvDoneSub: TextView
    private lateinit var btnShow: View
    private lateinit var llRating: View

    private var meaningShown = false
    private var renderedWordId = -1L

    override fun layoutId(): Int = R.layout.activity_review

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        pbLoading = findViewById(R.id.pb_loading)
        llCard = findViewById(R.id.ll_card)
        llDone = findViewById(R.id.ll_done)
        tvProgress = findViewById(R.id.tv_progress)
        tvWord = findViewById(R.id.tv_word)
        tvPhonetic = findViewById(R.id.tv_phonetic)
        tvStage = findViewById(R.id.tv_stage)
        tvMeaning = findViewById(R.id.tv_meaning)
        tvExample = findViewById(R.id.tv_example)
        tvDoneSub = findViewById(R.id.tv_done_sub)
        btnShow = findViewById(R.id.btn_show)
        llRating = findViewById(R.id.ll_rating)

        findViewById<View>(R.id.btn_back).setOnClickListener { goBack() }
        findViewById<View>(R.id.btn_done_back).setOnClickListener { finish() }

        btnShow.setOnClickListener {
            meaningShown = true
            tvMeaning.visibility = View.VISIBLE
            tvExample.visibility = View.VISIBLE
            btnShow.visibility = View.GONE
            llRating.visibility = View.VISIBLE
        }
        findViewById<View>(R.id.btn_forgot).setOnClickListener { submit(ReviewRating.FORGOT) }
        findViewById<View>(R.id.btn_fuzzy).setOnClickListener { submit(ReviewRating.FUZZY) }
        findViewById<View>(R.id.btn_know).setOnClickListener { submit(ReviewRating.KNOW) }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.state.collect { render(it) } }
            }
        }
        viewModel.load()
    }

    private fun render(state: ReviewUiState) {
        pbLoading.visibility = if (state.loading) View.VISIBLE else View.GONE
        if (state.loading) return

        if (state.finished) {
            llCard.visibility = View.GONE
            llDone.visibility = View.VISIBLE
            tvProgress.text = "已完成"
            tvDoneSub.text = if (state.reviewedCount > 0) {
                "本次共复习 ${state.reviewedCount} 个单词，已按艾宾浩斯曲线安排下次复习时间"
            } else {
                "没有待复习的单词，去词库逛逛或稍后再来"
            }
            return
        }

        val word: Word = state.current ?: return
        llDone.visibility = View.GONE
        llCard.visibility = View.VISIBLE
        tvProgress.text = "${state.index + 1} / ${state.total}"
        tvWord.text = word.word
        tvPhonetic.text = word.phonetic.ifBlank { "—" }
        tvStage.text = SpacedRepetition.stageLabel(word.stage)
        tvMeaning.text = word.meaning
        tvExample.text = word.example.ifBlank { "暂无例句" }

        // 切换到新单词时重置“是否显示释义”状态
        if (renderedWordId != word.id) {
            renderedWordId = word.id
            meaningShown = false
        }
        tvMeaning.visibility = if (meaningShown) View.VISIBLE else View.GONE
        tvExample.visibility = if (meaningShown) View.VISIBLE else View.GONE
        btnShow.visibility = if (meaningShown) View.GONE else View.VISIBLE
        llRating.visibility = if (meaningShown) View.VISIBLE else View.GONE
    }

    private fun submit(rating: ReviewRating) {
        viewModel.rate(rating) { message ->
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }
    }
}