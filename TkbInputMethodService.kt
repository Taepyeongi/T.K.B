package com.taepyeong.keyboard.keyboard

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.view.View
import android.view.Gravity
import android.view.inputmethod.EditorInfo
import android.content.Context
import android.content.ClipboardManager
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.EditText
import android.widget.Toast
import android.app.AlertDialog
import android.os.Handler
import android.os.Looper
import com.taepyeong.keyboard.tools.OfflineTools
import com.taepyeong.keyboard.tools.KoreanSpellChecker
import com.taepyeong.keyboard.tools.OfflineTranslator
import com.taepyeong.keyboard.tools.LocalTextAssistant
import com.taepyeong.keyboard.tools.UserDictionary
import com.taepyeong.keyboard.tools.ClipboardHistory

class TkbInputMethodService : InputMethodService() {
    private var activeKeyColor = Color.rgb(31, 45, 62)
    private var activeTextColor = Color.WHITE
    private var activeKeyHeight = 47
    private var numberRow = true
    private var haptics = true
    private var korean = true
    private var shift = false
    private var symbols = false
    private var panel = "keys"
    private val hangul = HangulComposer()

    private val koreanMap = mapOf(
        'q' to "ㅂ", 'w' to "ㅈ", 'e' to "ㄷ", 'r' to "ㄱ", 't' to "ㅅ",
        'y' to "ㅛ", 'u' to "ㅕ", 'i' to "ㅑ", 'o' to "ㅐ", 'p' to "ㅔ",
        'a' to "ㅁ", 's' to "ㄴ", 'd' to "ㅇ", 'f' to "ㄹ", 'g' to "ㅎ",
        'h' to "ㅗ", 'j' to "ㅓ", 'k' to "ㅏ", 'l' to "ㅣ",
        'z' to "ㅋ", 'x' to "ㅌ", 'c' to "ㅊ", 'v' to "ㅍ",
        'b' to "ㅠ", 'n' to "ㅜ", 'm' to "ㅡ"
    )

    override fun onCreateInputView(): View = buildKeyboard()

    private fun buildKeyboard(): View {
        val prefs = getSharedPreferences("tkb_settings", Context.MODE_PRIVATE)
        val theme = prefs.getInt("theme", 0).coerceIn(0, 9)
        val palettes = listOf(
            intArrayOf(Color.rgb(7,17,31), Color.rgb(31,45,62), Color.WHITE),          // Navy cyan
            intArrayOf(Color.rgb(25,28,35), Color.rgb(55,60,70), Color.WHITE),        // Graphite
            intArrayOf(Color.rgb(4,20,15), Color.rgb(20,55,40), Color.WHITE),         // Forest
            intArrayOf(Color.rgb(235,240,245), Color.rgb(210,220,230), Color.rgb(15,25,35)), // Light
            intArrayOf(Color.rgb(20,12,35), Color.rgb(65,40,90), Color.WHITE),        // Violet
            intArrayOf(Color.rgb(35,12,18), Color.rgb(90,35,48), Color.WHITE),        // Burgundy
            intArrayOf(Color.rgb(10,25,40), Color.rgb(20,75,105), Color.WHITE),       // Ocean
            intArrayOf(Color.rgb(35,28,12), Color.rgb(90,70,25), Color.WHITE),        // Sand
            intArrayOf(Color.rgb(28,12,38), Color.rgb(90,35,105), Color.WHITE),       // Neon purple
            intArrayOf(Color.BLACK, Color.rgb(38,38,38), Color.WHITE)                 // OLED
        )
        val palette = palettes[theme]
        val bg = palette[0]
        activeKeyColor = palette[1]
        activeTextColor = palette[2]
        activeKeyHeight = (prefs.getInt("height", 47) * resources.displayMetrics.density).toInt()
        numberRow = prefs.getBoolean("numberRow", true)
        haptics = prefs.getBoolean("haptics", true)
        val base = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(4, 6, 4, 8)
        }
        val toolbar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf(if (korean) "한/영" else "EN/한", "맞춤법", "번역", "문장", "사전", "😀", "📋").forEach { label ->
            toolbar.addView(key(label) {
                when (label) {
                    "한/영", "EN/한" -> {
                        hangul.flush(currentInputConnection)
                        korean = !korean
                        panel = "keys"
                        setInputView(buildKeyboard())
                    }
                    "맞춤법" -> {
                        if (!prefs.getBoolean("spellcheck", true)) {
                            showTool("맞춤법", "설정에서 맞춤법 교정 기능을 켜 주세요.")
                            return@key
                        }
                        // Read the text already present in the focused app's input field.
                        // No separate spell-check text box is required.
                        val editorSnapshot = readCurrentEditorText()
                        val before = editorSnapshot.text
                        if (before.isBlank()) {
                            showTool("맞춤법 검사", "먼저 입력창에 문장을 입력해 주세요.")
                            return@key
                        }
                        KoreanSpellChecker.check(this@TkbInputMethodService, before) { result ->
                            val isMessage = result.startsWith("검사 완료") ||
                                result.startsWith("오프라인 한국어 사전 엔진") ||
                                result.startsWith("검사할 문장")
                            if (isMessage) {
                                showTool("맞춤법 검사", result)
                            } else if (result == before) {
                                showTool("맞춤법 검사", "수정할 부분이 없어요. 현재 입력창의 문장이 올바른 것으로 확인됐어요.")
                            } else {
                                AlertDialog.Builder(this@TkbInputMethodService)
                                    .setTitle("맞춤법 교정 결과")
                                    .setMessage("입력창에서 자동으로 가져온 문장입니다.\\n\\n$result")
                                    .setPositiveButton("교정 결과 입력") { _, _ ->
                                        val ic = currentInputConnection
                                        if (ic != null) {
                                            val latest = readCurrentEditorText()
                                            // Apply only if the editor still contains the text that was checked.
                                            if (latest.text != before) {
                                                showTool("맞춤법 검사", "검사하는 동안 입력 내용이 바뀌었어요. 다시 검사해 주세요.")
                                            } else {
                                                ic.beginBatchEdit()
                                                ic.setSelection(0, latest.text.length)
                                                ic.commitText(result, 1)
                                                ic.endBatchEdit()
                                                Toast.makeText(
                                                    this@TkbInputMethodService,
                                                    "입력창의 문장을 교정했어요.",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        }
                                    }
                                    .setNegativeButton("취소", null)
                                    .show()
                            }
                        }
                    }
                    "번역" -> {
                        val sourceText = currentBefore().trim()
                        if (sourceText.isBlank()) {
                            showTool("번역", "번역할 문장을 먼저 입력해 주세요.")
                        } else {
                            showTool("번역", "번역 모델을 확인하고 있어요. 첫 사용 시 인터넷 연결이 필요할 수 있어요.")
                            OfflineTranslator.translate(
                                this,
                                sourceText,
                                onState = { state ->
                                    when (state) {
                                        OfflineTranslator.State.DOWNLOADING -> showTool("번역", "오프라인 번역 모델 준비 중…")
                                        OfflineTranslator.State.TRANSLATING -> showTool("번역", "문장을 번역하고 있어요…")
                                        else -> Unit
                                    }
                                },
                                onResult = { result ->
                                    if (result.isNullOrBlank()) return@translate
                                    Handler(Looper.getMainLooper()).post {
                                        AlertDialog.Builder(this)
                                            .setTitle("번역 결과")
                                            .setMessage(result)
                                            .setPositiveButton("입력") { _, _ ->
                                                currentInputConnection?.commitText(result, 1)
                                            }
                                            .setNegativeButton("닫기", null)
                                            .show()
                                    }
                                }
                            )
                        }
                    }
                    "문장" -> showTextTools()
                    "사전" -> showUserDictionary()
                    "😀" -> { panel = "emoji"; setInputView(buildKeyboard()) }
                    "📋" -> { panel = "clipboard"; setInputView(buildKeyboard()) }
                }
            }, weight())
        }
        base.addView(toolbar)
        if (panel == "keys" && prefs.getBoolean("suggestions", true)) {
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            val prefix = currentBefore().trim().split(Regex("\\s+")).lastOrNull().orEmpty()
            (OfflineTools.suggestions(prefix) + UserDictionary.all(this)
                .filter { prefix.isNotBlank() && it.startsWith(prefix) })
                .distinct().take(5).forEach { word ->
                row.addView(key(word) {
                    val ic = currentInputConnection
                    if (ic != null) {
                        val typed = currentBefore().takeLast(prefix.length)
                        if (typed.isNotEmpty()) ic.deleteSurroundingText(typed.length, 0)
                        ic.commitText(word, 1)
                    }
                }, weight())
            }
            if (row.childCount > 0) base.addView(row)
        }
        when (panel) {
            "emoji" -> addEmojiPanel(base)
            "clipboard" -> addClipboardPanel(base)
            else -> addKeys(base)
        }
        return base
    }

    private fun addKeys(base: LinearLayout) {
        val rows = if (symbols) listOf(
            listOf("1","2","3","4","5","6","7","8","9","0"),
            listOf("@","#","$","%","&","-","+","(",")","/"),
            listOf("*", "\\\"", "'", ":", ";", "!", "?", "⌫"),
            listOf("ABC",",","공백",".","↵")
        ) else buildList {
            if (numberRow) add(listOf("1","2","3","4","5","6","7","8","9","0"))
            add(listOf("q","w","e","r","t","y","u","i","o","p"))
            add(listOf("a","s","d","f","g","h","j","k","l"))
            add(listOf("⇧","z","x","c","v","b","n","m","⌫"))
            add(listOf("?123",",","공백",".","↵"))
        }
        rows.forEach { row ->
            val line = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            row.forEach { label ->
                line.addView(key(label) { press(label) }, weight(if (label == "공백") 4f else 1f))
            }
            base.addView(line)
        }
    }

    private fun press(label: String) {
        val ic = currentInputConnection ?: return
        when (label) {
            "공백" -> { hangul.flush(ic); ic.commitText(" ", 1) }
            "⌫" -> {
                if (!hangul.backspace(ic)) ic.deleteSurroundingText(1, 0)
            }
            "↵" -> {
                hangul.flush(ic)
                val action = currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE
                if (action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) ic.performEditorAction(action)
                else ic.commitText("\n", 1)
            }
            "⇧" -> shift = !shift
            "?123" -> { hangul.flush(ic); symbols = true; setInputView(buildKeyboard()) }
            "ABC" -> { symbols = false; setInputView(buildKeyboard()) }
            "," -> { hangul.flush(ic); ic.commitText(",", 1) }
            "." -> { hangul.flush(ic); ic.commitText(".", 1) }
            else -> {
                if (symbols) {
                    hangul.flush(ic)
                    ic.commitText(label, 1)
                } else if (korean) {
                    val jamo = koreanMap[label.lowercase().firstOrNull()] 
                    if (jamo != null) hangul.input(jamo, ic)
                } else {
                    hangul.flush(ic)
                    ic.commitText(if (shift) label.uppercase() else label, 1)
                }
                shift = false
            }
        }
    }

    private fun addEmojiPanel(base: LinearLayout) {
        val emojis = listOf("😀","😂","🥹","😍","😎","😭","👍","❤️","🔥","🎉","🙏","✨","😊","😴","🤔","💙")
        emojis.chunked(4).forEach { group ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            group.forEach { emoji -> row.addView(key(emoji) { currentInputConnection?.commitText(emoji, 1) }, weight()) }
            base.addView(row)
        }
        base.addView(key("키보드로 돌아가기") { panel = "keys"; setInputView(buildKeyboard()) })
    }

    private fun addClipboardPanel(base: LinearLayout) {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = if (cm.hasPrimaryClip()) cm.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString() else null
        if (!clip.isNullOrBlank()) ClipboardHistory.add(this, clip)
        base.addView(TextView(this).apply {
            text = "최근 복사 기록 (최대 30개)"
            setTextColor(activeTextColor); textSize = 13f
        })
        val items = ClipboardHistory.all(this)
        if (items.isEmpty()) {
            base.addView(TextView(this).apply {
                text = "저장된 기록이 없습니다."; setTextColor(Color.LTGRAY)
            })
        } else {
            items.forEach { item ->
                base.addView(key(item.replace("\\n", " ").take(44)) {
                    currentInputConnection?.commitText(item, 1)
                })
            }
        }
        base.addView(key("기록 전체 삭제") {
            ClipboardHistory.clear(this)
            setInputView(buildKeyboard())
        })
        base.addView(key("키보드로 돌아가기") { panel = "keys"; setInputView(buildKeyboard()) })
    }

    private fun showTextTools() {
        val before = currentBefore().trim()
        if (before.isBlank()) {
            showTool("문장 도우미", "먼저 문장을 입력해 주세요.")
            return
        }
        val options = arrayOf("맞춤법·띄어쓰기 다듬기", "존댓말로 바꾸기", "반말로 바꾸기",
            "격식체로 바꾸기", "핵심 문장 요약")
        AlertDialog.Builder(this).setTitle("오프라인 문장 도우미")
            .setItems(options) { _, which ->
                val result = when (which) {
                    0 -> LocalTextAssistant.polish(before)
                    1 -> LocalTextAssistant.changeTone(before, 0)
                    2 -> LocalTextAssistant.changeTone(before, 1)
                    3 -> LocalTextAssistant.changeTone(before, 2)
                    else -> LocalTextAssistant.summarize(before)
                }
                AlertDialog.Builder(this).setTitle("결과").setMessage(result)
                    .setPositiveButton("입력에 적용") { _, _ ->
                        val ic = currentInputConnection
                        if (ic != null) {
                            ic.beginBatchEdit()
                            ic.deleteSurroundingText(before.length, 0)
                            ic.commitText(result, 1)
                            ic.endBatchEdit()
                        }
                    }
                    .setNeutralButton("복사") { _, _ ->
                        val manager = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        manager.setPrimaryClip(android.content.ClipData.newPlainText("T.K.B", result))
                        ClipboardHistory.add(this, result)
                    }
                    .setNegativeButton("닫기", null).show()
            }.setNegativeButton("닫기", null).show()
    }

    private fun showUserDictionary() {
        val input = EditText(this).apply { hint = "추가할 단어 입력" }
        AlertDialog.Builder(this).setTitle("사용자 사전")
            .setView(input)
            .setPositiveButton("단어 추가") { _, _ ->
                val word = input.text.toString().trim()
                if (word.isNotBlank()) {
                    UserDictionary.add(this, word)
                    showTool("사용자 사전", "'$word' 추가 완료")
                }
            }
            .setNeutralButton("저장 단어 보기") { _, _ ->
                val words = UserDictionary.all(this)
                if (words.isEmpty()) showTool("사용자 사전", "저장된 단어가 없습니다.")
                else AlertDialog.Builder(this).setTitle("저장된 단어 (누르면 삭제)")
                    .setItems(words.toTypedArray()) { _, index ->
                        UserDictionary.remove(this, words[index])
                        showTool("사용자 사전", "단어를 삭제했어요.")
                    }.setNegativeButton("닫기", null).show()
            }.setNegativeButton("닫기", null).show()
    }

    private fun showTool(title: String, result: String) =
        Toast.makeText(this, "$title: $result", Toast.LENGTH_LONG).show()

    private data class EditorSnapshot(val text: String, val selectionStart: Int, val selectionEnd: Int)

    /**
     * Gets the current editor's existing text, rather than asking the user to type it
     * into a separate dialog. Falls back to text before the cursor if the editor
     * does not expose extracted text.
     */
    private fun readCurrentEditorText(): EditorSnapshot {
        val ic = currentInputConnection
            ?: return EditorSnapshot("", 0, 0)
        val request = android.view.inputmethod.ExtractedTextRequest().apply {
            token = 1
            flags = 0
            hintMaxChars = 10000
            hintMaxLines = 1000
        }
        val extracted = try { ic.getExtractedText(request, 0) } catch (_: Exception) { null }
        val text = extracted?.text?.toString()
            ?: ic.getTextBeforeCursor(5000, 0)?.toString().orEmpty()
        val start = extracted?.selectionStart?.coerceIn(0, text.length) ?: text.length
        val end = extracted?.selectionEnd?.coerceIn(0, text.length) ?: start
        return EditorSnapshot(text, start, end)
    }

    private fun currentBefore(): String = currentInputConnection?.getTextBeforeCursor(160, 0)?.toString().orEmpty()

    private fun key(text: String, action: () -> Unit): TextView =
        TextView(this).apply {
            this.text = text
            textSize = if (text.length > 5) 11f else 18f
            setTextColor(activeTextColor)
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT
            setBackgroundColor(activeKeyColor)
            val p = (3 * resources.displayMetrics.density).toInt()
            setPadding(p, p, p, p)
            val lp = LinearLayout.LayoutParams(0, activeKeyHeight, 1f)
            lp.setMargins(2, 3, 2, 3)
            layoutParams = lp
            setOnClickListener {
                if (haptics) performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP)
                action()
            }
        }

    private fun weight(w: Float = 1f) =
        LinearLayout.LayoutParams(0, activeKeyHeight, w)
}
