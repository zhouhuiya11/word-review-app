package com.example.myapplication20.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication20.data.Word
import com.example.myapplication20.wordRepository
import com.example.myapplication20.net.DictionaryApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class OnlineState(
    val loading: Boolean = false,
    val text: String = "",
    val isError: Boolean = false
)

class WordDetailViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = app.wordRepository()

    private val _online = MutableStateFlow(OnlineState())
    val online: StateFlow<OnlineState> = _online.asStateFlow()

    fun observeWord(id: Long): Flow<Word?> = repository.observeWord(id)

    /** 在线预览：调用免费词典 API 获取英文释义 */
    fun fetchOnline(word: String) {
        _online.value = OnlineState(loading = true)
        viewModelScope.launch {
            try {
                val text = withContext(Dispatchers.IO) { DictionaryApi.fetch(word) }
                _online.value = OnlineState(text = text)
            } catch (e: Exception) {
                _online.value = OnlineState(
                    text = "加载失败：${e.message ?: "网络异常"}，请检查网络后重试",
                    isError = true
                )
            }
        }
    }

    fun delete(word: Word, onDone: () -> Unit) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { repository.deleteWord(word) }
            onDone()
        }
    }
}