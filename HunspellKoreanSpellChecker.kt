package com.taepyeong.keyboard.tools

import android.content.Context
import java.io.File
import java.util.Locale

/** Fully local Korean word checker backed by the official Hunspell Korean dictionary. */
object HunspellKoreanSpellChecker {
    private val lock = Any()
    @Volatile private var handle: Long = 0L
    @Volatile private var encoding: String = "UTF-8"
    @Volatile private var loadAttempted = false
    private val koreanWord = Regex("[가-힣]+")

    fun isAvailable(context: Context): Boolean = synchronized(lock) { ensureLoaded(context) }

    fun check(context: Context, text: String): String = synchronized(lock) {
        if (text.isBlank()) return "검사할 문장을 먼저 입력해 주세요."
        if (!ensureLoaded(context)) return "오프라인 한국어 사전 엔진을 불러오지 못했습니다."
        val matches = koreanWord.findAll(text).toList()
        if (matches.isEmpty()) return text
        val replacements = mutableListOf<Pair<IntRange, String>>()
        for (match in matches) {
            val word = match.value
            val bytes = word.toByteArray(charset(encoding))
            if (!HunspellNative.nativeSpell(handle, bytes)) {
                val suggestion = HunspellNative.nativeSuggest(handle, bytes, 3)
                    ?.firstOrNull()?.let { String(it, charset(encoding)) }
                if (!suggestion.isNullOrBlank() && suggestion != word) {
                    replacements += match.range to suggestion
                }
            }
        }
        if (replacements.isEmpty()) return "검사 완료: 사전에서 틀린 단어를 찾지 못했습니다."
        var corrected = text
        replacements.asReversed().forEach { (range, replacement) ->
            corrected = corrected.replaceRange(range, replacement)
        }
        corrected
    }

    private fun ensureLoaded(context: Context): Boolean {
        if (handle != 0L) return true
        if (loadAttempted) return false
        loadAttempted = true
        return try {
            val app = context.applicationContext
            val dir = File(app.filesDir, "hunspell-ko").apply { mkdirs() }
            val aff = File(dir, "ko.aff")
            val dic = File(dir, "ko.dic")
            if (!aff.exists() || !dic.exists()) {
                app.assets.open("spell/ko.aff").use { input -> aff.outputStream().use { output -> input.copyTo(output) } }
                app.assets.open("spell/ko.dic").use { input -> dic.outputStream().use { output -> input.copyTo(output) } }
            }
            val newHandle = HunspellNative.nativeOpen(aff.absolutePath, dic.absolutePath)
            if (newHandle == 0L) false else {
                handle = newHandle
                encoding = HunspellNative.nativeEncoding(newHandle).ifBlank { "UTF-8" }
                true
            }
        } catch (_: Throwable) {
            false
        }
    }
}
