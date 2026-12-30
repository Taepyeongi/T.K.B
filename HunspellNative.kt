package com.taepyeong.keyboard.tools

/** JNI bridge to the bundled Hunspell engine. All words are passed as UTF-8 bytes. */
internal object HunspellNative {
    init { System.loadLibrary("tkbhunspell") }
    external fun nativeOpen(affPath: String, dicPath: String): Long
    external fun nativeClose(handle: Long)
    external fun nativeEncoding(handle: Long): String
    external fun nativeSpell(handle: Long, word: ByteArray): Boolean
    external fun nativeSuggest(handle: Long, word: ByteArray, limit: Int): Array<ByteArray>?
}
