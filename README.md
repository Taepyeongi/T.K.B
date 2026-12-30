# T.K.B — Taepyeong Keyboard v1.5

T.K.B Android QWERTY keyboard project. Existing Korean/English input, symbols, emoji, clipboard panel, settings, themes, height and suggestions are retained.

## v1.5: bundled offline Korean spell checker

- Uses the Korean Hunspell dictionary from `spellcheck-ko/hunspell-dict-ko`.
- Builds Hunspell 1.7.6 as an Android JNI library for `arm64-v8a` and `armeabi-v7a`.
- Packages `ko.aff`, `ko.dic` and the native engine inside the APK. After installation, spelling checks do not need a network connection or the phone's system spellchecker.
- If the native dictionary engine cannot be loaded (for example, when building outside the provided workflow), it falls back to the device spell checker and then the small built-in correction list.

The Korean dictionary supports word-level spelling, Korean inflection and irregular verb conjugations. It is not a complete sentence grammar or spacing corrector; proper nouns, new slang and context-sensitive forms may still be missed. No spell checker can guarantee every correction.

## Build without a PC (GitHub Actions)

1. Create a GitHub repository and upload the entire contents of this ZIP.
2. Open the repository's **Actions** tab.
3. Select **Build TKB APK with offline Korean Hunspell**.
4. Tap **Run workflow**.
5. When it finishes successfully, download `TKB-v1.5-offline-hunspell-apk` from Artifacts.
6. Extract `app-debug.apk` and install it on Android.

The workflow downloads and builds the open-source dictionary and native engine in GitHub's build environment. A plain local Gradle build without those generated files will use the fallback checker instead.

## Open-source notices

- Korean dictionary: `spellcheck-ko/hunspell-dict-ko`; generated dictionary distribution is GPL-3.0, with individual source/data file licenses described in its `LICENSE.md` and accompanying license files. The project credits Hunspell dictionary contributors and the National Institute of Korean Language.
- Hunspell engine: Hunspell 1.7.6, tri-licensed MPL 1.1 / GPL 2.0 / LGPL 2.1. See the upstream Hunspell project and license files.
- T.K.B's integration bridge is provided in `native/hunspell-jni/`.

Dictionary source: https://github.com/spellcheck-ko/hunspell-dict-ko
Hunspell source: https://github.com/hunspell/hunspell


## v1.6 통합 업데이트

- 기존 한국어/영어 QWERTY, 한글 조합, 숫자·기호, 이모지, 클립보드 기능 유지
- 설정 화면의 테마 4종, 키보드 높이, 자동 추천/맞춤법 옵션 유지
- 한국어↔영어 기본 예문과 단어 오프라인 사전 확장
- Hunspell 기반 로컬 맞춤법 검사 결과가 교정 문장일 때 입력창에 반영되도록 연결
- GitHub Actions 산출물 이름 및 앱 버전을 1.6으로 갱신

### 알려진 제한

- 자유로운 문장 전체를 번역하는 신경망 AI 번역 모델은 포함하지 않음. 내장 예문·단어 사전 기반 번역임.
- Hunspell 사전/엔진은 GitHub Actions 빌드 시 upstream 저장소에서 내려받아 APK에 포함함. 따라서 오프라인 사용은 설치 후 가능하지만 최초 빌드에는 인터넷이 필요함.
- 한국어 띄어쓰기와 문맥 기반 문장 교정은 완전하지 않음.
- 실제 Android 빌드 및 기기 테스트는 별도로 수행해야 함.


## v1.7 테마 및 사용성 업그레이드

- 테마를 4종에서 10종으로 확장: 네이비 시안, 다크 그레이, 블랙 그린, 라이트, 바이올렛, 버건디, 오션 블루, 샌드 골드, 네온 퍼플, OLED 블랙
- 설정에 숫자 행 표시, 키 입력 진동 옵션 추가
- 맞춤법 기능 켜기/끄기 설정을 키보드 버튼에 실제 반영
- 키 입력 시 선택적 햅틱 피드백
- 앱 버전 1.7 및 GitHub Actions 아티팩트 이름 갱신

### 검토 중 확인된 제한
- 단어 추천은 현재 작은 내장 목록 기반이며, 입력 중 실시간 추천 갱신과 선택 단어의 기존 접두어 교체는 아직 제한적임.
- 클립보드는 현재 시스템의 기본 클립보드 항목 1개를 보여줌. 과거 기록을 자동 수집하는 클립보드 기록 기능은 포함하지 않음.
- 번역은 예문·단어 기반이며 범용 오프라인 AI 번역은 포함하지 않음.
- Hunspell은 단어 중심 검사이며 문맥·띄어쓰기 전체 교정은 보장하지 않음.
- 이 ZIP은 소스 변경본이며 Android 빌드 및 실제 기기 테스트가 완료된 APK는 아님.


## v1.8 한국어↔영어 오프라인 AI 번역

- Google ML Kit 온디바이스 신경망 번역 엔진 연결
- 한국어 입력은 영어로, 영어 입력은 한국어로 자동 번역
- 단어뿐 아니라 문장과 문단 번역 지원(모델의 입력 한도 및 품질 범위 내)
- 번역 결과를 확인하고 키보드 입력창에 바로 삽입 가능
- 번역 모델은 최초 사용 시 인터넷으로 내려받아야 하며, 다운로드 완료 후에는 네트워크 없이 기기 안에서 번역
- 최초 모델 다운로드가 끝나기 전에는 완전한 오프라인 번역이 되지 않음
- 모델 다운로드 및 실제 Android 빌드/기기 테스트는 아직 검증되지 않음


## v1.9 additions
- 오프라인 문장 도우미: 기본적인 오탈자 치환, 문장 정리, 간단한 말투 변환, 핵심 문장 추출형 요약
- 사용자 사전: 사용자가 단어를 직접 추가·삭제하고, 자동완성 후보에 반영
- 클립보드 기록: 키보드에서 확인한 클립보드 항목을 최대 30개 로컬 저장, 다시 입력 및 전체 삭제
- 기존 한글/영어 QWERTY, 테마, 높이, 숫자 행, 진동, 맞춤법 기능, ML Kit 번역 기능 유지

### 정확도 및 개인정보 관련 참고
- 문장 도우미의 맞춤법·말투·요약 기능은 작은 규칙 기반 기능이며, 생성형 AI나 전체 한국어 맞춤법 사전을 대체하지 않습니다.
- 사용자 사전과 클립보드 기록은 앱 내부 SharedPreferences에 저장됩니다. 클립보드 기록은 Android 정책상 백그라운드에서 모든 복사 내용을 몰래 수집하지 않으며, 키보드의 클립보드 패널을 열었을 때 접근 가능한 현재 항목을 저장합니다.
- 번역은 기존 Google ML Kit 온디바이스 번역 구현을 유지합니다. 최초 모델 다운로드에는 인터넷이 필요할 수 있습니다.
- 이 소스 ZIP은 APK가 아닙니다. Android 빌드 및 실제 기기 테스트가 아직 필요합니다.


## v2.0 맞춤법 교정 적용 버튼
맞춤법 검사 후 교정 결과를 미리 보여주며, 사용자가 **교정 결과 입력**을 눌렀을 때만 현재 입력창의 문장을 교체합니다. 취소를 누르면 원문은 유지됩니다.


## v2.1 입력창 자동 맞춤법 검사
- 맞춤법 버튼을 누르면 별도 입력란 없이 포커스된 앱의 기존 입력창 내용을 자동으로 가져와 검사합니다.
- 교정 결과를 확인한 뒤 `교정 결과 입력`을 누르면 원래 입력창의 문장 전체를 교정문으로 바꿉니다.
- 검사 도중 입력 내용이 바뀐 경우 잘못 덮어쓰지 않도록 다시 검사하라는 안내를 표시합니다.
- 일부 앱의 보안 입력란 또는 추출을 제한하는 입력창에서는 전체 문장을 읽지 못할 수 있습니다.
