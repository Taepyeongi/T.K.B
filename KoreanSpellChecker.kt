package com.taepyeong.keyboard.tools

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.textservice.SpellCheckerSession
import android.view.textservice.SuggestionsInfo
import android.view.textservice.TextInfo
import android.view.textservice.TextServicesManager
import java.util.Locale

/** Offline Hunspell first; Android's local spell-check service is a fallback only. */
object KoreanSpellChecker {
    fun check(context: Context, text: String, callback: (String) -> Unit) {
        Thread {
            val result = if (HunspellKoreanSpellChecker.isAvailable(context)) {
                HunspellKoreanSpellChecker.check(context, text)
            } else {
                checkWithAndroidFallback(context, text)
            }
            Handler(Looper.getMainLooper()).post { callback(result) }
        }.start()
    }

    private fun checkWithAndroidFallback(context: Context, text: String): String {
        if (text.isBlank()) return "검사할 문장을 먼저 입력해 주세요."
        val tokens = Regex("[가-힣A-Za-z]+(?:[가-힣A-Za-z]*)").findAll(text).map { it.value }.toList()
        if (tokens.isEmpty()) return text
        val manager = context.getSystemService(Context.TEXT_SERVICES_MANAGER_SERVICE) as? TextServicesManager
            ?: return OfflineTools.correct(text)
        val latch = java.util.concurrent.CountDownLatch(1)
        var corrected = text
        var session: SpellCheckerSession? = null
        return try {
            val listener = object : SpellCheckerSession.SpellCheckerSessionListener {
                override fun onGetSuggestions(results: Array<out SuggestionsInfo>) {
                    results.forEachIndexed { index, info ->
                        val flagged = (info.suggestionsAttributes and SuggestionsInfo.RESULT_ATTR_LOOKS_LIKE_TYPO) != 0 ||
                            (info.suggestionsAttributes and SuggestionsInfo.RESULT_ATTR_HAS_RECOMMENDED_SUGGESTIONS) != 0
                        if (flagged && info.suggestionsCount > 0) {
                            val wrong = tokens.getOrNull(index)
                            val right = info.getSuggestionAt(0)
                            if (!wrong.isNullOrBlank() && !right.isNullOrBlank()) corrected = corrected.replaceFirst(wrong, right)
                        }
                    }
                    latch.countDown()
                }
                override fun onGetSentenceSuggestions(results: Array<out android.view.textservice.SentenceSuggestionsInfo>) = Unit
            }
            session = manager.newSpellCheckerSession(null, Locale.KOREAN, listener, true)
            if (session == null) return OfflineTools.correct(text)
            session.getSuggestions(tokens.map { TextInfo(it) }.toTypedArray(), 5, false)
            latch.await(2, java.util.concurrent.TimeUnit.SECONDS)
            if (corrected != text) corrected else OfflineTools.correct(text)
        } catch (_: Exception) {
            OfflineTools.correct(text)
        } finally {
            session?.close()
        }
    }
}
