package com.example.shijian.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import java.io.File
import java.util.Locale

// 这个类前后改了三遍,先用现在这版
class TtsPlayer(context: Context) {

    companion object {
        private const val TAG = "TtsPlayer"
    }

    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var ready = false
    private var initFailed = false
    private var pendingLines: List<String>? = null

    private val mainHandler = Handler(Looper.getMainLooper())
    private val audioManager =
        appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private var lines: List<String> = emptyList()
    private var playingIndex = -1
    private var seq = 0
    private var mediaPlayer: MediaPlayer? = null
    private var currentFile: File? = null
    private var synthesizingIndex = -1
    private var focusRequest: AudioFocusRequest? = null

    // 网络音好听,断了就换本地的
    private var networkVoice: Voice? = null
    private var localVoice: Voice? = null
    private var usingNetworkVoice = false

    var onLineStart: ((Int) -> Unit)? = null
    var onFinished: (() -> Unit)? = null

    var onError: ((String) -> Unit)? = null

    init {
        tts = TextToSpeech(appContext) { status ->
            if (status != TextToSpeech.SUCCESS) {
                initFailed = true
                Log.w(TAG, "引擎初始化失败 status=$status")
                mainHandler.post { onError?.invoke("这台设备没有可用的语音引擎") }
                return@TextToSpeech
            }

            // 中文包不一定有,一层层往下退
            val languages = listOf(Locale.SIMPLIFIED_CHINESE, Locale.CHINA, Locale.getDefault())
            var picked: Locale? = null
            for (locale in languages) {
                val result = tts?.setLanguage(locale) ?: TextToSpeech.LANG_NOT_SUPPORTED
                Log.i(TAG, "setLanguage($locale) -> $result")
                if (result != TextToSpeech.LANG_MISSING_DATA &&
                    result != TextToSpeech.LANG_NOT_SUPPORTED
                ) {
                    picked = locale
                    break
                }
            }
            if (picked == null) {
                Log.w(TAG, "没有可用语言,可能缺中文语音包")
                mainHandler.post { onError?.invoke("手机里没有中文语音包,去系统设置里下载一下") }
                return@TextToSpeech
            }

            // 发音人有一堆,默认那个最难听,挑一个像人的
            // 先找普通话网络音,再找本地的
            val zhVoices = tts?.voices?.filter {
                it.locale.language == Locale.CHINESE.language
            }.orEmpty()
            for (v in zhVoices) {
                Log.i(TAG, "候选发音人 name=${v.name} quality=${v.quality} 需联网=${v.isNetworkConnectionRequired}")
            }
            networkVoice = bestVoice(zhVoices, wantNetwork = true)
            localVoice = bestVoice(zhVoices, wantNetwork = false)
            Log.i(TAG, "网络音=${networkVoice?.name} 本地音=${localVoice?.name}")

            // 念诗要慢一点、低一点
            tts?.setSpeechRate(0.88f)
            tts?.setPitch(0.86f)

            ready = true
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                // 合成开始和结束的回调
                override fun onStart(utteranceId: String?) = Unit

                override fun onDone(utteranceId: String?) {
                    val index = synthesizingIndex
                    if (index < 0) return
                    currentFile?.let { playFile(it, index) }
                }

                override fun onError(utteranceId: String?) {
                    Log.w(TAG, "合成失败 id=$utteranceId")
                    mainHandler.post { onError?.invoke("这句没能合成出来,再点一次试试") }
                }

                @Deprecated("老系统上的回调")
                override fun onError(utteranceId: String?, errorCode: Int) {
                    onError(utteranceId)
                }
            })

            // 之前点过朗读还没准备好的,现在补上
            pendingLines?.let {
                pendingLines = null
                speak(it)
            }
        }
    }

    private fun bestVoice(voices: List<Voice>, wantNetwork: Boolean): Voice? {
        val pool = voices.filter {
            if (wantNetwork) it.isNetworkConnectionRequired else !it.isNetworkConnectionRequired
        }
        if (pool.isEmpty()) return null
        return pool.maxByOrNull { v ->
            var score = v.quality / 100
            when {
                v.name.startsWith("cmn-cn") -> score += 30
                v.name.startsWith("cmn-tw") -> score += 10
            }
            // 名字里带 cca/ccb 的比通用音好听
            if (v.name.contains("language")) score -= 100
            score
        }
    }

    fun speak(newLines: List<String>) {
        if (!ready) {
            if (!initFailed) pendingLines = newLines
            return
        }
        stopInternal()
        lines = newLines
        if (lines.isEmpty()) {
            mainHandler.post { onFinished?.invoke() }
            return
        }
        requestFocus()
        // 先试网络音
        usingNetworkVoice = false
        synthesize(0)
    }

    private fun synthesize(index: Int) {
        if (index >= lines.size) {
            finishAll()
            return
        }
        val file = File(appContext.cacheDir, "tts_${seq++}.wav")
        currentFile = file
        synthesizingIndex = index

        // 网络音只能用一次,不行就退本地
        val voice = if (usingNetworkVoice || networkVoice == null) localVoice else networkVoice
        voice?.let { tts?.voice = it }

        val params = Bundle()
        params.putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, "synth_$index")
        var result = tts?.synthesizeToFile(lines[index], params, file, "synth_$index")
            ?: TextToSpeech.ERROR

        if (result != TextToSpeech.SUCCESS && !usingNetworkVoice && networkVoice != null) {
            // 网络音失败了,换本地音再念一遍
            Log.w(TAG, "网络音不可用(code=$result),改成本地音")
            usingNetworkVoice = true
            result = tts?.synthesizeToFile(lines[index], params, file, "synth_$index")
                ?: TextToSpeech.ERROR
        }
        if (result != TextToSpeech.SUCCESS) {
            Log.w(TAG, "synthesizeToFile 失败 code=$result")
            mainHandler.post { onError?.invoke("语音合成失败,换个语音引擎试试") }
        }
    }

    private fun playFile(file: File, index: Int) {
        mainHandler.post {
            val player = MediaPlayer()
            try {
                player.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                player.setDataSource(file.absolutePath)
                player.setOnPreparedListener {
                    playingIndex = index
                    it.start()
                    onLineStart?.invoke(index)
                }
                player.setOnCompletionListener {
                    it.release()
                    mediaPlayer = null
                    file.delete()
                    // 停顿跟着标点走:句号停久一点
                    val text = lines.getOrNull(index).orEmpty()
                    val pause = when {
                        text.endsWith("。") || text.endsWith("！") || text.endsWith("？") ||
                            text.endsWith("!") || text.endsWith("?") -> 420L
                        text.endsWith("，") || text.endsWith("、") ||
                            text.endsWith("；") || text.endsWith("：") -> 200L
                        else -> 300L
                    }
                    mainHandler.postDelayed({ synthesize(index + 1) }, pause)
                }
                player.setOnErrorListener { mp, _, _ ->
                    mp.release()
                    mediaPlayer = null
                    onError?.invoke("朗读播放失败")
                    true
                }
                player.prepareAsync()
                mediaPlayer = player
            } catch (e: Exception) {
                Log.e(TAG, "播放失败", e)
                player.release()
                mainHandler.post { onError?.invoke("朗读播放失败") }
            }
        }
    }

    fun stop() {
        stopInternal()
        mainHandler.post { onFinished?.invoke() }
    }

    private fun stopInternal() {
        mediaPlayer?.let {
            try {
                it.stop()
            } catch (e: Exception) {
                Log.w(TAG, "停止播放时出错", e)
            }
            it.release()
        }
        mediaPlayer = null
        currentFile?.delete()
        currentFile = null
        lines = emptyList()
        playingIndex = -1
        synthesizingIndex = -1
        abandonFocus()
    }

    private fun finishAll() {
        abandonFocus()
        mainHandler.post {
            onFinished?.invoke()
        }
    }

    fun shutdown() {
        stopInternal()
        tts?.shutdown()
        tts = null
        ready = false
        pendingLines = null
    }

    private fun requestFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (focusRequest == null) {
                focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    .build()
            }
            focusRequest?.let { audioManager.requestAudioFocus(it) }
        } else {
            @Suppress("DEPRECATION")
            audioManager.requestAudioFocus(
                null,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
            )
        }
    }

    private fun abandonFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            focusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
        } else {
            @Suppress("DEPRECATION")
            audioManager.abandonAudioFocus(null)
        }
    }
}
