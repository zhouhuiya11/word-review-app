package com.example.myapplication20.data

import com.example.myapplication20.domain.ReviewRating
import com.example.myapplication20.domain.SpacedRepetition
import kotlinx.coroutines.flow.Flow

/**
 * 词库仓库：统一封装 Room 读写、艾宾浩斯调度、词库导入等业务操作。
 */
class WordRepository(private val dao: WordDao) {

    val allWords: Flow<List<Word>> = dao.observeAll()

    fun observeWord(id: Long): Flow<Word?> = dao.observeById(id)

    suspend fun getWord(id: Long): Word? = dao.getById(id)

    suspend fun getAll(): List<Word> = dao.getAll()

    /** 到期需要复习的单词（新词 nextReviewAt=0 也包含在内） */
    suspend fun getDue(now: Long = System.currentTimeMillis()): List<Word> =
        dao.getDue(now, SpacedRepetition.MASTERED_STAGE)

    suspend fun countAll(): Int = dao.countAll()

    suspend fun countMastered(): Int = dao.countMastered(SpacedRepetition.MASTERED_STAGE)

    suspend fun countReviewedSince(since: Long): Int = dao.countReviewedSince(since)

    /** 新增单词，若已存在同名单词返回 false */
    suspend fun addWord(word: Word): Boolean {
        if (dao.findByWord(word.word) != null) return false
        dao.insert(word)
        return true
    }

    /** 除 excludeId 之外是否已存在同名单词 */
    suspend fun existsByName(word: String, excludeId: Long): Boolean {
        val found = dao.findByWord(word) ?: return false
        return found.id != excludeId
    }

    suspend fun updateWord(word: Word) {
        dao.update(word)
    }

    suspend fun deleteWord(word: Word) {
        dao.delete(word)
    }

    /** 应用一次复习评分，写回新的阶段与下次复习时间 */
    suspend fun review(word: Word, rating: ReviewRating, now: Long = System.currentTimeMillis()): Word {
        val updated = SpacedRepetition.applyReview(word, rating, now)
        dao.update(updated)
        return updated
    }

    /** 测试中答错的单词：阶段重置为 0，立即进入复习队列 */
    suspend fun markWrong(word: Word, now: Long = System.currentTimeMillis()) {
        dao.update(
            word.copy(
                stage = 0,
                nextReviewAt = now,
                wrongCount = word.wrongCount + 1
            )
        )
    }

    /** 导入文本格式词库，返回实际新增数量（重复单词自动跳过） */
    suspend fun importText(raw: String, book: String = "导入词库"): Int {
        return insertNew(WordImporter.parse(raw, book))
    }

    /** 导入内置词库，返回实际新增数量 */
    suspend fun importBuiltin(bookName: String): Int {
        val entries = BuiltinWords.BOOKS[bookName] ?: return 0
        val words = entries.map {
            Word(
                word = it.word,
                meaning = it.meaning,
                phonetic = it.phonetic,
                example = it.example,
                book = bookName
            )
        }
        return insertNew(words)
    }

    /** 首次启动时导入默认词库，便于直接演示 */
    suspend fun seedIfEmpty() {
        if (dao.countAll() == 0) importBuiltin("四级核心词库")
    }

    private suspend fun insertNew(list: List<Word>): Int {
        var added = 0
        for (w in list) {
            if (dao.findByWord(w.word) == null) {
                dao.insert(w)
                added++
            }
        }
        return added
    }
}