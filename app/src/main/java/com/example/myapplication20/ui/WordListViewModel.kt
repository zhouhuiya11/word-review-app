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

enum class WordFilter(val label: String) {
    ALL("全部"), DUE("待复习"), MASTERED("已掌握")
}

data class WordListUiState(
    val loading: Boolean = true,
    val words: List<Word> = emptyList(),
    val total: Int = 0,
    val filter: WordFilter = WordFilter.ALL
)

class WordListViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = app.wordRepository()
    private val query = MutableStateFlow("")
    private val filter = MutableStateFlow(WordFilter.ALL)
    private val now = MutableStateFlow(System.currentTimeMillis())

    val uiState: StateFlow<WordListUiState> =
        combine(repository.allWords, query, filter, now) { words, q, f, current ->
            val keyword = q.trim()
            val filtered = words.filter { w ->
                val matchQuery = keyword.isEmpty() ||
                    w.word.contains(keyword, ignoreCase = true) ||
                    w.meaning.contains(keyword, ignoreCase = true)
                val matchFilter = when (f) {
                    WordFilter.ALL -> true
                    WordFilter.DUE -> !SpacedRepetition.isMastered(w.stage) && w.nextReviewAt <= current
                    WordFilter.MASTERED -> SpacedRepetition.isMastered(w.stage)
                }
                matchQuery && matchFilter
            }
            WordListUiState(loading = false, words = filtered, total = words.size, filter = f)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WordListUiState())

    fun setQuery(q: String) {
        query.value = q
    }

    fun setFilter(f: WordFilter) {
        filter.value = f
    }

    fun refresh() {
        now.value = System.currentTimeMillis()
    }

    /** 导入内置词库，回调返回新增数量 */
    fun importBuiltin(bookName: String, onDone: (Int) -> Unit) {
        viewModelScope.launch {
            val added = withContextIo { repository.importBuiltin(bookName) }
            onDone(added)
        }
    }

    /** 导入粘贴文本词库，回调返回新增数量 */
    fun importText(raw: String, onDone: (Int) -> Unit) {
        viewModelScope.launch {
            val added = withContextIo { repository.importText(raw) }
            onDone(added)
        }
    }

    private suspend fun <T> withContextIo(block: suspend () -> T): T =
        kotlinx.coroutines.withContext(Dispatchers.IO) { block() }
}