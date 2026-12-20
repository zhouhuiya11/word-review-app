package com.example.myapplication20.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication20.data.Word
import com.example.myapplication20.wordRepository
import com.example.myapplication20.domain.SpacedRepetition
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class HomeUiState(
    val loading: Boolean = true,
    val dueCount: Int = 0,
    val masteredCount: Int = 0,
    val totalCount: Int = 0,
    val todayReviewed: Int = 0,
    val preview: List<Word> = emptyList()
)

class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = app.wordRepository()
    private val now = MutableStateFlow(System.currentTimeMillis())

    val uiState: StateFlow<HomeUiState> =
        combine(repository.allWords, now) { words, current ->
            val due = words
                .filter { !SpacedRepetition.isMastered(it.stage) && it.nextReviewAt <= current }
                .sortedBy { it.nextReviewAt }
            val startOfDay = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            HomeUiState(
                loading = false,
                dueCount = due.size,
                masteredCount = words.count { SpacedRepetition.isMastered(it.stage) },
                totalCount = words.size,
                todayReviewed = words.count { it.lastReviewedAt >= startOfDay },
                preview = due.take(3)
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    init {
        // 首次启动导入内置词库，方便直接演示
        viewModelScope.launch(Dispatchers.IO) { repository.seedIfEmpty() }
    }

    /** 刷新“当前时间”，重新计算到期单词 */
    fun refresh() {
        now.value = System.currentTimeMillis()
    }
}