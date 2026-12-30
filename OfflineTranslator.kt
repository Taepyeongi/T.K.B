package com.taepyeong.keyboard.tools

import android.content.Context
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions

/**
 * Korean <-> English neural translation.
 * First use downloads the required language model; after that translation runs on-device offline.
 */
object OfflineTranslator {
    enum class State { DOWNLOADING, TRANSLATING, DONE, ERROR }

    fun translate(
        context: Context,
        text: String,
        onState: (State) -> Unit,
        onResult: (String?) -> Unit
    ) {
        val input = text.trim()
        if (input.isEmpty()) {
            onState(State.ERROR)
            onResult("번역할 문장을 먼저 입력해 주세요.")
            return
        }

        val hasKorean = Regex("[가-힣]").containsMatchIn(input)
        val source = if (hasKorean) "ko" else "en"
        val target = if (hasKorean) "en" else "ko"
        val options = TranslatorOptions.Builder()
            .setSourceLanguage(source)
            .setTargetLanguage(target)
            .build()
        val translator: Translator = Translation.getClient(options)
        val conditions = DownloadConditions.Builder().build()

        onState(State.DOWNLOADING)
        translator.downloadModelIfNeeded(conditions)
            .addOnSuccessListener {
                onState(State.TRANSLATING)
                translator.translate(input)
                    .addOnSuccessListener { translated ->
                        onState(State.DONE)
                        onResult(translated)
                        translator.close()
                    }
                    .addOnFailureListener { error ->
                        onState(State.ERROR)
                        onResult("번역에 실패했어요: ${error.localizedMessage ?: "알 수 없는 오류"}")
                        translator.close()
                    }
            }
            .addOnFailureListener { error ->
                onState(State.ERROR)
                onResult("번역 모델을 준비하지 못했어요. 처음 한 번은 인터넷 연결이 필요해요.\n${error.localizedMessage ?: ""}")
                translator.close()
            }
    }
}
