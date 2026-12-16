package com.example.shijian.util

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

// 朗读就用系统自带的语音,一句一句念
class TtsPlayer(context: Context) {

    private var tts: TextToSpeech? = null
    private var ready = false
    private var lines: List<String> = emptyList()
    private var index = 0
    private var pendingLines: List<String>? = null
    private val mainHandler = Handler(Looper.getMainLooper())

    var onLineStart: ((Int) -> Unit)? = null
    var onFinished: (() -> Unit)? = null
    var onError: ((String) -> Unit)? = null

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status != TextToSpeech.SUCCESS) {
                mainHandler.post { onError?.invoke("这台设备没有可用的语音引擎") }
                return@TextToSpeech
            }

            // 没有中文语音包的话提示一下
            val result = tts?.setLanguage(Locale.SIMPLIFIED_CHINESE)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                mainHandler.post { onError?.invoke("手机里没有中文语音包,去系统设置里下载一下") }
                return@TextToSpeech
            }

            // 念诗慢一点
            tts?.setSpeechRate(0.88f)
            tts?.setPitch(0.86f)
            ready = true

            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    val i = utteranceId?.replace("line_", "")?.toIntOrNull() ?: -1
                    if (i >= 0) {
                        mainHandler.post { onLineStart?.invoke(i) }
                    }
                }

                override fun onDone(utteranceId: String?) {
                    mainHandler.post {
                        index = index + 1
                        if (index < lines.size) {
                            speakOne()
                        } else {
                            onFinished?.invoke()
                        }
                    }
                }

                override fun onError(utteranceId: String?) {
                    mainHandler.post { onError?.invoke("这句没念出来,再点一次试试") }
                }
            })

            // 之前点过朗读、引擎还没准备好的,现在补上
            val pending = pendingLines
            pendingLines = null
            if (pending != null) {
                speak(pending)
            }
        }
    }

    fun speak(newLines: List<String>) {
        if (!ready) {
            pendingLines = newLines
            return
        }
        lines = newLines
        index = 0
        tts?.stop()
        if (lines.isEmpty()) {
            mainHandler.post { onFinished?.invoke() }
            return
        }
        speakOne()
    }

    private fun speakOne() {
        if (index >= lines.size) {
            mainHandler.post { onFinished?.invoke() }
            return
        }
        tts?.speak(lines[index], TextToSpeech.QUEUE_FLUSH, null, "line_$index")
    }

    fun stop() {
        tts?.stop()
        pendingLines = null
        lines = emptyList()
        index = 0
        mainHandler.post { onFinished?.invoke() }
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        ready = false
        pendingLines = null
    }
}
