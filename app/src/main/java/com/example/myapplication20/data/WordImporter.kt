package com.example.myapplication20.data

import org.json.JSONArray

/**
 * 词库导入解析器：支持两种文本格式。
 * 1. 每行一个词条：“word,释义” 或 “word<空格>释义”（也支持中文逗号、制表符分隔）；
 * 2. JSON 数组：[{"word":"abandon","meaning":"v. 放弃","phonetic":"...","example":"..."}]
 */
object WordImporter {

    fun parse(raw: String, book: String = "导入词库"): List<Word> {
        val text = raw.trim()
        if (text.isEmpty()) return emptyList()
        return if (text.startsWith("[")) parseJson(text, book) else parseLines(text, book)
    }

    private fun parseJson(text: String, book: String): List<Word> {
        val result = mutableListOf<Word>()
        val array = JSONArray(text)
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val word = obj.optString("word").trim()
            val meaning = obj.optString("meaning").trim()
            if (word.isEmpty() || meaning.isEmpty()) continue
            result.add(
                Word(
                    word = word,
                    meaning = meaning,
                    phonetic = obj.optString("phonetic").trim(),
                    example = obj.optString("example").trim(),
                    book = book
                )
            )
        }
        return result
    }

    private fun parseLines(text: String, book: String): List<Word> {
        val result = mutableListOf<Word>()
        for (line in text.split('\n')) {
            val trimmed = line.trim()
            if (trimmed.isEmpty()) continue
            // 先按英文/中文逗号、制表符切分，再退化为按空白切分
            val parts = trimmed.split(',', '，', '\t').map { it.trim() }.filter { it.isNotEmpty() }
            val word: String
            val meaning: String
            if (parts.size >= 2) {
                word = parts[0]
                meaning = parts.subList(1, parts.size).joinToString("，")
            } else {
                val firstSpace = trimmed.indexOfFirst { it.isWhitespace() }
                if (firstSpace <= 0) continue
                word = trimmed.substring(0, firstSpace).trim()
                meaning = trimmed.substring(firstSpace + 1).trim()
            }
            if (word.isEmpty() || meaning.isEmpty()) continue
            result.add(Word(word = word, meaning = meaning, book = book))
        }
        return result
    }
}