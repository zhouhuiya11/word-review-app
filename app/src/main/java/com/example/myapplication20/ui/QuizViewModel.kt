package com.example.myapplication20.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication20.wordRepository
import com.example.myapplication20.domain.QuizGenerator
import com.example.myapplication20.domain.QuizQuestion
import com.example.myapplication20.widget.WordWidgetProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class QuizUiState(
    val loading: Boolean = true,
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedIndex: Int = -1,
    val answered: Boolean = false,
    val correctCount: Int = 0,
    val finished: Boolean = false,
    val empty: Boolean = false
)

class QuizViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = app.wordRepository()

    private val _state = MutableStateFlow(QuizUiState())
    val state: StateFlow<QuizUiState> = _state.asStateFlow()

    /** 生成一套测试题（最多 8 题） */
    fun load() {
        _state.value = QuizUiState(loading = true)
        viewModelScope.launch {
            val words = withContext(Dispatchers.IO) { repository.getAll() }
            val questions = QuizGenerator.generate(words, 8)
            _state.value = QuizUiState(
                loading = false,
                questions = questions,
                empty = questions.isEmpty()
            )
        }
    }

    /** 选择某个选项：判断对错，答错的单词重置复习阶段并立即到期 */
    fun select(index: Int) {
        val s = _state.value
        if (s.answered || s.finished) return
        val question = s.questions.getOrNull(s.currentIndex) ?: return
        val correct = index == question.correctIndex
        _state.value = s.copy(
            selectedIndex = index,
            answered = true,
            correctCount = if (correct) s.correctCount + 1 else s.correctCount
        )
        if (!correct) {
            viewModelScope.launch {
                withContext(Dispatchers.IO) { repository.markWrong(question.word) }
                WordWidgetProvider.refresh(getApplication())
            }
        }
    }

    /** 下一题；已经是最后一题则进入结果页 */
    fun next() {
        val s = _state.value
        if (!s.answered) return
        val nextIndex = s.currentIndex + 1
        if (nextIndex >= s.questions.size) {
            _state.value = s.copy(finished = true)
        } else {
            _state.value = s.copy(
                currentIndex = nextIndex,
                selectedIndex = -1,
                answered = false
            )
        }
    }
}