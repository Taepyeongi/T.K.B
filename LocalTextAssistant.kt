package com.taepyeong.keyboard.tools

import android.content.Context
import org.json.JSONArray

/**
 * Lightweight offline helpers. They are rule-based and are not a generative AI model.
 */
object LocalTextAssistant {
    fun polish(text: String): String {
        var s = text.trim()
        val fixes = linkedMapOf(
            "되요" to "돼요", "됬" to "됐", "어떻해" to "어떡해",
            "몇일" to "며칠", "금새" to "금세", "할께" to "할게",
            "갈께" to "갈게", "바램" to "바람", "왠만하면" to "웬만하면"
        )
        fixes.forEach { (wrong, right) -> s = s.replace(wrong, right) }
        return s.replace(Regex("[ \\t]{2,}"), " ")
            .replace(Regex("\\s+([,.!?])"), "$1")
            .replace(Regex("([,.!?])(?=\\S)"), "$1 ")
    }

    fun summarize(text: String): String {
        val sentences = text.replace("\n", " ")
            .split(Regex("(?<=[.!?])\\s+|(?<=다\\.)\\s+"))
            .map { it.trim() }.filter { it.length >= 8 }
        if (sentences.isEmpty()) return text.trim().take(140)
        if (sentences.size <= 2) return sentences.joinToString(" ")
        val frequency = Regex("[가-힣]{2,}").findAll(text).map { it.value }
            .groupingBy { it }.eachCount()
        return sentences.sortedByDescending { sentence ->
            Regex("[가-힣]{2,}").findAll(sentence).sumOf { frequency[it.value] ?: 0 }
        }.take(2).joinToString(" ")
    }

    fun changeTone(text: String, mode: Int): String {
        var s = polish(text)
        s = when (mode) {
            0 -> s.replace(Regex("했어[.!?]?$"), "했어요.")
                .replace(Regex("해[.!?]?$"), "해요.")
                .replace(Regex("갈게[.!?]?$"), "갈게요.")
            1 -> s.replace(Regex("했어요[.!?]?$"), "했어.")
                .replace(Regex("해요[.!?]?$"), "해.")
                .replace(Regex("갈게요[.!?]?$"), "갈게.")
            else -> s.replace(Regex("했어요[.!?]?$"), "했습니다.")
                .replace(Regex("해요[.!?]?$"), "합니다.")
                .replace(Regex("갈게요[.!?]?$"), "가겠습니다.")
        }
        return s
    }
}

object UserDictionary {
    private const val PREF = "tkb_user_dictionary"
    fun all(context: Context): List<String> = runCatching {
        val a = JSONArray(context.getSharedPreferences(PREF, 0).getString("words", "[]"))
        (0 until a.length()).map { a.getString(it) }
    }.getOrDefault(emptyList())

    fun add(context: Context, word: String) {
        val clean = word.trim()
        if (clean.isBlank()) return
        val a = JSONArray()
        (all(context) + clean).distinct().takeLast(500).forEach { a.put(it) }
        context.getSharedPreferences(PREF, 0).edit().putString("words", a.toString()).apply()
    }

    fun remove(context: Context, word: String) {
        val a = JSONArray()
        all(context).filterNot { it == word }.forEach { a.put(it) }
        context.getSharedPreferences(PREF, 0).edit().putString("words", a.toString()).apply()
    }
}

object ClipboardHistory {
    private const val PREF = "tkb_clipboard_history"
    fun all(context: Context): List<String> = runCatching {
        val a = JSONArray(context.getSharedPreferences(PREF, 0).getString("items", "[]"))
        (0 until a.length()).map { a.getString(it) }
    }.getOrDefault(emptyList())

    fun add(context: Context, value: String) {
        val clean = value.trim()
        if (clean.isBlank()) return
        val a = JSONArray()
        (listOf(clean) + all(context).filterNot { it == clean }).take(30).forEach { a.put(it) }
        context.getSharedPreferences(PREF, 0).edit().putString("items", a.toString()).apply()
    }

    fun clear(context: Context) {
        context.getSharedPreferences(PREF, 0).edit().remove("items").apply()
    }
}
