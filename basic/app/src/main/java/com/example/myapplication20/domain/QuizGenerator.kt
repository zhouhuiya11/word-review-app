package com.example.myapplication20.domain

import com.example.myapplication20.data.Word
import kotlin.random.Random

/** 一道四选一测试题：题干为英文单词，选项为中文释义 */
data class QuizQuestion(
    val word: Word,
    val options: List<String>,
    val correctIndex: Int
)

/**
 * 自定义业务逻辑模块：测试题生成器。
 * 从词库中随机抽取单词，并为每个单词随机挑选 3 个其它单词的释义作为干扰项，
 * 打乱顺序后组成四选一选择题。词库不足 4 个词时无法出题（返回空列表）。
 */
object QuizGenerator {

    fun generate(words: List<Word>, count: Int = 8, random: Random = Random.Default): List<QuizQuestion> {
        val pool = words.filter { it.meaning.isNotBlank() }
        if (pool.size < 4) return emptyList()
        val picked = pool.shuffled(random).take(count)
        return picked.map { target ->
            val distractors = pool.asSequence()
                .filter { it.id != target.id && it.meaning != target.meaning }
                .map { it.meaning }
                .distinct()
                .shuffled(random)
                .take(3)
                .toList()
            val options = (distractors + target.meaning).shuffled(random)
            QuizQuestion(target, options, options.indexOf(target.meaning))
        }
    }
}