package com.example.myapplication20.ui

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.myapplication20.R
import com.example.myapplication20.domain.QuizQuestion
import kotlinx.coroutines.launch

/** 测试模式：四选一选择题，检验记忆效果 */
class QuizActivity : BaseActivity() {

    private val viewModel: QuizViewModel by viewModels()

    private lateinit var pbLoading: ProgressBar
    private lateinit var tvProgress: TextView
    private lateinit var llQuiz: LinearLayout
    private lateinit var llEmpty: LinearLayout
    private lateinit var llResult: LinearLayout
    private lateinit var tvQuestion: TextView
    private lateinit var tvQuestionPhonetic: TextView
    private lateinit var tvFeedback: TextView
    private lateinit var btnNext: Button
    private lateinit var tvResultScore: TextView
    private lateinit var optionButtons: List<Button>

    override fun layoutId(): Int = R.layout.activity_quiz

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        pbLoading = findViewById(R.id.pb_loading)
        tvProgress = findViewById(R.id.tv_progress)
        llQuiz = findViewById(R.id.ll_quiz)
        llEmpty = findViewById(R.id.ll_empty)
        llResult = findViewById(R.id.ll_result)
        tvQuestion = findViewById(R.id.tv_question)
        tvQuestionPhonetic = findViewById(R.id.tv_question_phonetic)
        tvFeedback = findViewById(R.id.tv_feedback)
        btnNext = findViewById(R.id.btn_next)
        tvResultScore = findViewById(R.id.tv_result_score)
        optionButtons = listOf(
            findViewById(R.id.btn_option_1),
            findViewById(R.id.btn_option_2),
            findViewById(R.id.btn_option_3),
            findViewById(R.id.btn_option_4)
        )

        findViewById<View>(R.id.btn_back).setOnClickListener { goBack() }
        findViewById<View>(R.id.btn_finish).setOnClickListener { finish() }
        findViewById<View>(R.id.btn_go_words).setOnClickListener {
            startActivity(Intent(this, WordListActivity::class.java))
            finish()
        }
        findViewById<View>(R.id.btn_restart).setOnClickListener { viewModel.load() }
        btnNext.setOnClickListener { viewModel.next() }
        optionButtons.forEachIndexed { index, button ->
            button.setOnClickListener { viewModel.select(index) }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.state.collect { render(it) } }
            }
        }
        viewModel.load()
    }

    private fun render(state: QuizUiState) {
        pbLoading.visibility = if (state.loading) View.VISIBLE else View.GONE
        llQuiz.visibility = View.GONE
        llEmpty.visibility = View.GONE
        llResult.visibility = View.GONE
        if (state.loading) {
            tvProgress.text = "第 0 / 0 题"
            return
        }
        if (state.empty) {
            llEmpty.visibility = View.VISIBLE
            tvProgress.text = "暂无题目"
            return
        }
        if (state.finished) {
            llResult.visibility = View.VISIBLE
            tvResultScore.text = "答对 ${state.correctCount} / ${state.questions.size} 题"
            tvProgress.text = "已完成"
            return
        }

        val question: QuizQuestion = state.questions[state.currentIndex]
        llQuiz.visibility = View.VISIBLE
        tvProgress.text = "第 ${state.currentIndex + 1} / ${state.questions.size} 题"
        tvQuestion.text = question.word.word
        tvQuestionPhonetic.text = question.word.phonetic.ifBlank { " " }

        val normalTint = ContextCompat.getColor(this, R.color.card_bg)
        val successTint = ContextCompat.getColor(this, R.color.success)
        val dangerTint = ContextCompat.getColor(this, R.color.danger)
        val white = ContextCompat.getColor(this, R.color.white)

        optionButtons.forEachIndexed { i, button ->
            if (i < question.options.size) {
                button.visibility = View.VISIBLE
                button.text = "${'A' + i}. ${question.options[i]}"
                button.isEnabled = !state.answered
                val tint = when {
                    !state.answered -> normalTint
                    i == question.correctIndex -> successTint
                    i == state.selectedIndex -> dangerTint
                    else -> normalTint
                }
                val textColor = when {
                    state.answered && (i == question.correctIndex || i == state.selectedIndex) -> white
                    else -> ContextCompat.getColor(this, R.color.text_primary)
                }
                button.backgroundTintList = ColorStateList.valueOf(tint)
                button.setTextColor(textColor)
            } else {
                button.visibility = View.GONE
            }
        }

        if (state.answered) {
            val correct = state.selectedIndex == question.correctIndex
            tvFeedback.visibility = View.VISIBLE
            tvFeedback.text = if (correct) {
                "回答正确！"
            } else {
                "回答错误，正确答案：${'A' + question.correctIndex}. ${question.options[question.correctIndex]}"
            }
            tvFeedback.setTextColor(ContextCompat.getColor(this, if (correct) R.color.success else R.color.danger))
            btnNext.visibility = View.VISIBLE
            btnNext.text = if (state.currentIndex == state.questions.size - 1) "查看结果" else "下一题"
        } else {
            tvFeedback.visibility = View.GONE
            btnNext.visibility = View.GONE
        }
    }
}