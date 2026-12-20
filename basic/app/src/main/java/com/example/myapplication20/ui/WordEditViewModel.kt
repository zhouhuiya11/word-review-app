package com.example.myapplication20.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication20.data.Word
import com.example.myapplication20.wordRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class WordEditViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = app.wordRepository()

    fun load(id: Long, onLoaded: (Word?) -> Unit) {
        viewModelScope.launch {
            val word = withContext(Dispatchers.IO) { repository.getWord(id) }
            onLoaded(word)
        }
    }

    /**
     * 保存单词：空值与重复校验失败时回调 (false, 错误提示)；
     * 成功时回调 (true, 提示文案)。
     */
    fun save(
        existing: Word?,
        word: String,
        meaning: String,
        phonetic: String,
        example: String,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val w = word.trim()
            val m = meaning.trim()
            if (w.isEmpty() || m.isEmpty()) {
                onResult(false, "单词和释义不能为空")
                return@launch
            }
            if (existing == null) {
                val ok = withContext(Dispatchers.IO) {
                    repository.addWord(
                        Word(word = w, meaning = m, phonetic = phonetic.trim(), example = example.trim())
                    )
                }
                if (ok) onResult(true, "已添加") else onResult(false, "该单词已存在于词库中")
            } else {
                val exists = withContext(Dispatchers.IO) { repository.existsByName(w, existing.id) }
                if (exists) {
                    onResult(false, "已存在同名单词")
                    return@launch
                }
                withContext(Dispatchers.IO) {
                    repository.updateWord(
                        existing.copy(
                            word = w,
                            meaning = m,
                            phonetic = phonetic.trim(),
                            example = example.trim()
                        )
                    )
                }
                onResult(true, "已保存")
            }
        }
    }
}