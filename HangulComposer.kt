package com.taepyeong.keyboard.keyboard

import android.view.inputmethod.InputConnection

/**
 * Korean 2-set (두벌식) Hangul syllable composer.
 * Receives compatibility jamo from the QWERTY key map and composes Unicode syllables.
 */
class HangulComposer {
    private val initials = listOf("ㄱ","ㄲ","ㄴ","ㄷ","ㄸ","ㄹ","ㅁ","ㅂ","ㅃ","ㅅ","ㅆ","ㅇ","ㅈ","ㅉ","ㅊ","ㅋ","ㅌ","ㅍ","ㅎ")
    private val vowels = listOf("ㅏ","ㅐ","ㅑ","ㅒ","ㅓ","ㅔ","ㅕ","ㅖ","ㅗ","ㅘ","ㅙ","ㅚ","ㅛ","ㅜ","ㅝ","ㅞ","ㅟ","ㅠ","ㅡ","ㅢ","ㅣ")
    private val finals = listOf("","ㄱ","ㄲ","ㄳ","ㄴ","ㄵ","ㄶ","ㄷ","ㄹ","ㄺ","ㄻ","ㄼ","ㄽ","ㄾ","ㄿ","ㅀ","ㅁ","ㅂ","ㅄ","ㅅ","ㅆ","ㅇ","ㅈ","ㅊ","ㅋ","ㅌ","ㅍ","ㅎ")
    private val initialIndex = initials.withIndex().associate { it.value to it.index }
    private val vowelIndex = vowels.withIndex().associate { it.value to it.index }
    private val finalIndex = finals.withIndex().associate { it.value to it.index }
    private val compoundVowels = mapOf(
        "ㅗㅏ" to "ㅘ", "ㅗㅐ" to "ㅙ", "ㅗㅣ" to "ㅚ",
        "ㅜㅓ" to "ㅝ", "ㅜㅔ" to "ㅞ", "ㅜㅣ" to "ㅟ",
        "ㅡㅣ" to "ㅢ"
    )
    private val compoundFinals = mapOf(
        "ㄱㅅ" to "ㄳ", "ㄴㅈ" to "ㄵ", "ㄴㅎ" to "ㄶ",
        "ㄹㄱ" to "ㄺ", "ㄹㅁ" to "ㄻ", "ㄹㅂ" to "ㄼ",
        "ㄹㅅ" to "ㄽ", "ㄹㅌ" to "ㄾ", "ㄹㅍ" to "ㄿ",
        "ㄹㅎ" to "ㅀ", "ㅂㅅ" to "ㅄ"
    )
    private val splitFinals = compoundFinals.entries.associate { it.value to (it.key.first().toString() to it.key.last().toString()) }

    private var l = ""
    private var v = ""
    private var t = ""

    fun input(jamo: String, ic: InputConnection) {
        if (jamo in vowelIndex) inputVowel(jamo) else if (jamo in initialIndex) inputConsonant(jamo) else {
            flush(ic); ic.commitText(jamo, 1); return
        }
        update(ic)
    }

    private fun inputConsonant(c: String) {
        if (l.isEmpty() && v.isEmpty()) {
            l = c
        } else if (v.isEmpty()) {
            flushStateToPending() // previous standalone consonant is emitted before new one by update path
            l = c
        } else if (t.isEmpty()) {
            if (c in finalIndex && c != "ㄸ" && c != "ㅃ" && c != "ㅉ") t = c
            else { l = c; v = ""; t = "" }
        } else {
            val combo = compoundFinals[t + c]
            if (combo != null) t = combo
            else { l = c; v = ""; t = "" }
        }
    }

    private fun inputVowel(vowel: String) {
        if (l.isEmpty() && v.isEmpty()) {
            l = "ㅇ"; v = vowel
        } else if (v.isEmpty()) {
            v = vowel
        } else if (t.isNotEmpty()) {
            val oldT = t
            val split = splitFinals[oldT]
            if (split != null) {
                t = split.first
                l = split.second
            } else {
                t = ""
                l = oldT
            }
            v = vowel
        } else {
            val combo = compoundVowels[v + vowel]
            if (combo != null) v = combo
            else { l = "ㅇ"; v = vowel; t = "" }
        }
    }

    private fun flushStateToPending() {
        // Kept for API clarity; composing text is replaced by update() after each input.
    }

    private fun update(ic: InputConnection) {
        ic.setComposingText(compose(), 1)
    }

    private fun compose(): String {
        if (l.isEmpty()) return v
        val li = initialIndex[l] ?: return l + v + t
        if (v.isEmpty()) return l
        val vi = vowelIndex[v] ?: return l + v + t
        val ti = finalIndex[t] ?: 0
        return (0xAC00 + (li * 21 + vi) * 28 + ti).toChar().toString()
    }

    fun flush(ic: InputConnection?) {
        if (ic != null) {
            val result = compose()
            if (result.isNotEmpty()) ic.commitText(result, 1)
        }
        reset()
    }

    fun backspace(ic: InputConnection): Boolean {
        if (l.isEmpty() && v.isEmpty() && t.isEmpty()) return false
        when {
            t.isNotEmpty() -> {
                val split = splitFinals[t]
                t = split?.first ?: ""
            }
            v.isNotEmpty() -> {
                val split = compoundVowels.entries.firstOrNull { it.value == v }
                v = split?.key?.first()?.toString() ?: ""
            }
            else -> l = ""
        }
        if (l.isEmpty() && v.isEmpty() && t.isEmpty()) ic.setComposingText("", 1)
        else ic.setComposingText(compose(), 1)
        return true
    }

    fun reset() { l = ""; v = ""; t = "" }
}
