package com.taepyeong.keyboard.tools

/**
 * Small on-device phrasebook used by the first T.K.B release.
 * It intentionally makes no network requests. This is a phrasebook, not a
 * general-purpose neural translation model or a complete Korean proofreader.
 */
object OfflineTools {
    private val corrections = linkedMapOf(
        "안녕하새요" to "안녕하세요",
        "됬어" to "됐어",
        "됬어요" to "됐어요",
        "왠만하면" to "웬만하면",
        "어떻해" to "어떡해",
        "할수있어" to "할 수 있어",
        "할수없어" to "할 수 없어",
        "안되" to "안 돼",
        "안됬어" to "안 됐어",
        "몇일" to "며칠",
        "금새" to "금세",
        "설레임" to "설렘",
        "문안하다" to "무난하다",
        "역활" to "역할",
        "희안하다" to "희한하다",
        "어의없다" to "어이없다",
        "바램" to "바람",
        "잠궜다" to "잠갔다",
        "깨끗히" to "깨끗이",
        "오랫만에" to "오랜만에",
        "뵈요" to "봬요",
        "왠일" to "웬일",
        "어따대고" to "얻다 대고",
        "됫습니다" to "됐습니다",
        "되요" to "돼요", "어떡게" to "어떻게", "갈께" to "갈게",
        "할께" to "할게", "왠만한" to "웬만한", "몇 일" to "며칠",
        "그럴려고" to "그러려고", "바꼈어" to "바뀌었어",
        "일일히" to "일일이", "건들이다" to "건드리다",
        "희안한" to "희한한", "오랫동안" to "오랫동안"
    )

    private val phrases = mapOf(
        "안녕하세요" to "Hello",
        "안녕" to "Hi",
        "감사합니다" to "Thank you",
        "고마워" to "Thanks",
        "정말 고마워요" to "Thank you very much",
        "좋은 아침" to "Good morning",
        "좋은 밤" to "Good night",
        "잘 자" to "Good night",
        "잘 지냈어?" to "How have you been?",
        "잘 지내세요?" to "How are you?",
        "만나서 반가워요" to "Nice to meet you",
        "죄송합니다" to "I'm sorry",
        "괜찮아요" to "It's okay",
        "도와주세요" to "Please help me",
        "이해했어요" to "I understand",
        "모르겠어요" to "I don't know",
        "어디예요?" to "Where is it?",
        "얼마예요?" to "How much is it?",
        "화장실이 어디예요?" to "Where is the restroom?",
        "좋아해요" to "I like you",
        "사랑해" to "I love you",
        "축하해요" to "Congratulations",
        "잠시만 기다려 주세요" to "Please wait a moment",
        "Hello" to "안녕하세요",
        "Hi" to "안녕",
        "Thank you" to "감사합니다",
        "Thanks" to "고마워",
        "Good morning" to "좋은 아침",
        "Good night" to "잘 자",
        "How are you?" to "잘 지내세요?",
        "Nice to meet you" to "만나서 반가워요",
        "I'm sorry" to "죄송합니다",
        "It's okay" to "괜찮아요",
        "Please help me" to "도와주세요",
        "I understand" to "이해했어요",
        "I don't know" to "모르겠어요",
        "Where is it?" to "어디예요?",
        "How much is it?" to "얼마예요?",
        "Congratulations" to "축하해요",
        "안녕히 가세요" to "Goodbye",
        "안녕히 계세요" to "Goodbye",
        "실례합니다" to "Excuse me",
        "천천히 말해 주세요" to "Please speak slowly",
        "다시 말해 주세요" to "Please say that again",
        "도와주셔서 감사합니다" to "Thank you for your help",
        "오늘 뭐 해?" to "What are you doing today?",
        "지금 어디야?" to "Where are you now?",
        "배고파요" to "I'm hungry",
        "목말라요" to "I'm thirsty",
        "괜찮습니다" to "I'm fine",
        "문제없어요" to "No problem",
        "조금만 기다려 주세요" to "Please wait a little",
        "좋은 하루 보내세요" to "Have a nice day",
        "행운을 빌어요" to "Good luck",
        "What is your name?" to "이름이 뭐예요?",
        "My name is" to "제 이름은 입니다",
        "Where are you from?" to "어디에서 오셨어요?",
        "I am from Korea" to "저는 한국에서 왔어요",
        "I am learning Korean" to "저는 한국어를 배우고 있어요",
        "I need help" to "도움이 필요해요",
        "See you later" to "나중에 봐요",
        "Take care" to "잘 지내요",
        "Have a nice day" to "좋은 하루 보내세요",
        "I'm hungry" to "배고파요",
        "I'm thirsty" to "목말라요",
        "No problem" to "문제없어요",
        "Excuse me" to "실례합니다",
        "Please speak slowly" to "천천히 말해 주세요"
    )

    fun correct(text: String): String {
        if (text.isBlank()) return "검사할 문장을 먼저 입력해 주세요."
        var result = text
        corrections.forEach { (wrong, right) -> result = result.replace(wrong, right, ignoreCase = false) }
        return if (result == text) {
            "내장 기본 사전에서 수정할 항목을 찾지 못했습니다. 전체 맞춤법 검사는 아직 지원하지 않습니다."
        } else result
    }

    private val nextWords = mapOf(
        "안녕" to listOf("하세요", "!", "히"),
        "오늘" to listOf("날씨", "은", "도"),
        "나는" to listOf("오늘", "지금", "학교에"),
        "감사합니다" to listOf("!", "정말", "선생님"),
        "내일" to listOf("은", "학교", "만나요"),
        "좋은" to listOf("하루", "아침", "생각")
    )
    fun suggestions(prefix: String): List<String> {
        if (prefix.isBlank()) return emptyList()
        nextWords[prefix.trim()]?.let { return it }
        return corrections.filterKeys { it.startsWith(prefix) }.values.distinct().take(3)
    }

    fun translate(text: String): String {
        if (text.isBlank()) return "번역할 문장을 먼저 입력해 주세요."
        val cleaned = text.trim()
        phrases[cleaned]?.let { return it }
        phrases.entries.firstOrNull { it.key.equals(cleaned, ignoreCase = true) }?.let { return it.value }
        val words = mapOf(
            "나" to "I", "저" to "I", "너" to "you", "우리" to "we", "오늘" to "today",
            "내일" to "tomorrow", "어제" to "yesterday", "학교" to "school", "집" to "home",
            "친구" to "friend", "가족" to "family", "사람" to "person", "시간" to "time",
            "물" to "water", "음식" to "food", "밥" to "meal", "책" to "book",
            "컴퓨터" to "computer", "휴대폰" to "phone", "키보드" to "keyboard",
            "안녕" to "hello", "좋다" to "good", "크다" to "big", "작다" to "small",
            "빠르다" to "fast", "느리다" to "slow", "가다" to "go", "오다" to "come",
            "먹다" to "eat", "마시다" to "drink", "보다" to "see", "하다" to "do",
            "공부" to "study", "게임" to "game", "날씨" to "weather", "사랑" to "love",
            "행복" to "happiness", "고맙다" to "thankful", "미안하다" to "sorry"
        )
        val tokens = Regex("[가-힣]+|[A-Za-z]+|[^가-힣A-Za-z]+")
            .findAll(cleaned).map { it.value }.toList()
        if (tokens.isNotEmpty() && tokens.any { words.containsKey(it) || words.containsValue(it.lowercase()) }) {
            return tokens.joinToString("") { token ->
                words[token] ?: words.entries.firstOrNull { it.value.equals(token, true) }?.key ?: token
            }
        }
        return "내장 예문·단어 사전에 없는 표현입니다. 자유 문장 AI 번역 모델은 아직 포함되지 않았습니다."
    }
}
