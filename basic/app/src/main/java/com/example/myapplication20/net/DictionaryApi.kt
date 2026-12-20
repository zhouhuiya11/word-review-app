package com.example.myapplication20.net

import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * 免费在线词典接口：https://api.dictionaryapi.dev/api/v2/entries/en/{word}
 * 返回单词的音标、词性与英文释义，用于“预览单词”页面的在线补充信息。
 */
object DictionaryApi {

    private const val BASE = "https://api.dictionaryapi.dev/api/v2/entries/en/"

    /** 同步请求（需在 IO 线程调用），返回整理后的英文释义文本；失败时抛出异常 */
    fun fetch(word: String): String {
        val encoded = URLEncoder.encode(word.trim(), "UTF-8")
        val conn = (URL(BASE + encoded).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("Accept", "application/json")
        }
        try {
            val code = conn.responseCode
            if (code != HttpURLConnection.HTTP_OK) {
                throw RuntimeException("HTTP $code，词典中可能没有该词")
            }
            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            return parse(body, word)
        } finally {
            conn.disconnect()
        }
    }

    private fun parse(body: String, word: String): String {
        val array = JSONArray(body)
        val sb = StringBuilder()
        for (i in 0 until minOf(array.length(), 2)) {
            val entry = array.getJSONObject(i)
            val phonetic = entry.optString("phonetic")
            if (i == 0 && phonetic.isNotEmpty()) {
                sb.append("音标：").append(phonetic).append('\n')
            }
            val meanings = entry.optJSONArray("meanings") ?: continue
            for (m in 0 until minOf(meanings.length(), 3)) {
                val meaning = meanings.getJSONObject(m)
                val pos = meaning.optString("partOfSpeech")
                val defs = meaning.optJSONArray("definitions") ?: continue
                if (defs.length() > 0) {
                    val definition = defs.getJSONObject(0).optString("definition")
                    sb.append("· [").append(pos).append("] ").append(definition).append('\n')
                }
            }
        }
        return if (sb.isBlank()) "未找到“$word”的在线释义" else sb.toString().trim()
    }
}