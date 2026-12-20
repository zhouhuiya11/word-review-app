package com.example.myapplication20.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication20.data.Word
import com.example.myapplication20.wordRepository
import com.example.myapplication20.domain.ReviewRating
import com.example.myapplication20.domain.SpacedRepetition
import com.example.myapplication20.widget.WordWidgetProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class ReviewUiState(
    val loading: Boolean = true,
    val total: Int = 0,
    val index: Int = 0,
    val current: Word? = null,
    val finished: Boolean = false,
    val reviewedCount: Int = 0
)

class ReviewViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = app.wordRepository()
    private val queue = mutableListOf<Word>()
    private var loaded = false
    private var reviewed = 0

    private val _state = MutableStateFlow(ReviewUiState())
    val state: StateFlow<ReviewUiState> = _state.asStateFlow()

    /** 加载今日复习队列（所有到期单词 + 新词） */
    fun load() {
        if (loaded) return
        viewModelScope.launch {
            val due = withContext(Dispatchers.IO) { repository.getDue() }
            queue.clear()
            queue.addAll(due)
            loaded = true
            _state.value = ReviewUiState(
                loading = false,
                total = queue.size,
                index = 0,
                current = queue.firstOrNull(),
                finished = queue.isEmpty()
            )
        }
    }

    /**
     * 提交一次复习评分：按艾宾浩斯算法计算下次复习时间并写库，
     * 然后进入队列表的下一个单词。onResult 回调提示文案。
     */
    fun rate(rating: ReviewRating, onResult: (String) -> Unit) {
        val word = _state.value.current ?: return
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val updated = withContext(Dispatchers.IO) { repository.review(word, rating, now) }
            reviewed++
            val minutes = ((updated.nextReviewAt - now) / 60_000L).coerceAtLeast(1L)
            val message = "「${word.word}」→ ${SpacedRepetition.stageLabel(updated.stage)}，" +
                "${SpacedRepetition.intervalLabel(minutes)}再复习"

            val nextIndex = _state.value.index + 1
            val finished = nextIndex >= queue.size
            _state.value = _state.value.copy(
                index = nextIndex,
                current = if (finished) null else queue[nextIndex],
                finished = finished,
                reviewedCount = reviewed
            )
            onResult(message)
            // 复习结果影响了待复习数，刷新桌面小组件
            WordWidgetProvider.refresh(getApplication())
        }
    }
}