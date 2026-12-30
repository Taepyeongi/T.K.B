package com.taepyeong.keyboard

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.*
import android.graphics.Color

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("tkb_settings", Context.MODE_PRIVATE) }
    private val navy = Color.rgb(7, 17, 31)
    private val cyan = Color.rgb(0, 217, 255)

    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); showHome() }
    private fun root() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; setPadding(22, 28, 22, 22)
        gravity = Gravity.CENTER_HORIZONTAL; setBackgroundColor(navy)
    }
    private fun label(text: String, size: Float = 16f) = TextView(this).apply {
        this.text = text; textSize = size; setTextColor(Color.WHITE); setPadding(0, 10, 0, 10)
    }
    private fun button(text: String, action: () -> Unit) = Button(this).apply {
        this.text = text; setOnClickListener { action() }
    }
    private fun showHome() {
        val r = root()
        r.addView(label("T.K.B", 32f).apply { setTextColor(cyan) })
        r.addView(label("Taepyeong Keyboard\\n오프라인 우선 키보드", 17f))
        r.addView(button("키보드 활성화") { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) })
        r.addView(button("기본 키보드 선택") {
            (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
        })
        r.addView(button("키보드 설정") { showSettings() })
        r.addView(label("한글/영어 QWERTY, 숫자·기호, 이모지, 클립보드, 기본 교정·예문 번역을 제공합니다.\\n\\n주의: 범용 AI 오프라인 번역 모델은 별도 모델 파일이 필요하며 아직 포함되지 않았습니다.", 13f))
        setContentView(r)
    }
    private fun showSettings() {
        val r = root()
        r.addView(label("T.K.B 설정", 28f).apply { setTextColor(cyan) })
        r.addView(label("테마"))
        val themes = listOf(
            "네이비 시안", "다크 그레이", "블랙 그린", "라이트",
            "바이올렛", "버건디", "오션 블루", "샌드 골드", "네온 퍼플", "OLED 블랙"
        )
        val spinner = Spinner(this)
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, themes)
        spinner.setSelection(prefs.getInt("theme", 0).coerceIn(0, 9)); r.addView(spinner)
        r.addView(label("키보드 높이"))
        val seek = SeekBar(this).apply { max = 30; progress = (prefs.getInt("height", 47) - 40).coerceIn(0, 30) }
        val value = label("${40 + seek.progress} 단위")
        seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) { value.text = "${40+p} 단위" }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })
        r.addView(seek); r.addView(value)
        val suggestions = CheckBox(this).apply { text = "자동 완성 및 단어 추천"; setTextColor(Color.WHITE); isChecked = prefs.getBoolean("suggestions", true) }
        val spell = CheckBox(this).apply { text = "맞춤법 검사 버튼 사용"; setTextColor(Color.WHITE); isChecked = prefs.getBoolean("spellcheck", true) }
        val numberRow = CheckBox(this).apply { text = "일반 키보드 숫자 행 표시"; setTextColor(Color.WHITE); isChecked = prefs.getBoolean("numberRow", true) }
        val haptics = CheckBox(this).apply { text = "키 입력 진동"; setTextColor(Color.WHITE); isChecked = prefs.getBoolean("haptics", true) }
        r.addView(suggestions); r.addView(spell); r.addView(numberRow); r.addView(haptics)
        r.addView(button("설정 저장") {
            prefs.edit().putInt("theme", spinner.selectedItemPosition).putInt("height", 40+seek.progress)
                .putBoolean("suggestions", suggestions.isChecked).putBoolean("spellcheck", spell.isChecked)
                .putBoolean("numberRow", numberRow.isChecked).putBoolean("haptics", haptics.isChecked).apply()
            Toast.makeText(this, "설정을 저장했어요.", Toast.LENGTH_SHORT).show(); showHome()
        })
        r.addView(button("돌아가기") { showHome() }); setContentView(r)
    }
}
