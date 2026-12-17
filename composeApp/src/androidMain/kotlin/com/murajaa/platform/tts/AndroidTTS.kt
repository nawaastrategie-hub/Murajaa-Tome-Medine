package com.murajaa.platform.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.murajaa.domain.tts.TTSEngine
import com.murajaa.domain.tts.TTSProvider
import com.murajaa.domain.tts.TTSResult
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.concurrent.atomic.AtomicInteger

class AndroidTTSEngine(
    private val context: Context,
    private val scope: CoroutineScope
) : TTSEngine, TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private val utteranceCounter = AtomicInteger(0)
    private val pendingUtterances = Channel<CompletableDeferred<TTSResult>>(Channel.UNLIMITED)

    private val _isSpeaking = MutableStateFlow(false)
    override val isSpeaking: kotlinx.coroutines.flow.StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _currentUtterance = MutableStateFlow<String?>(null)
    override val currentUtterance: kotlinx.coroutines.flow.StateFlow<String?> = _currentUtterance.asStateFlow()

    init {
        tts = TextToSpeech(context, this, "com.google.android.tts")
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String) {
                scope.launch { _isSpeaking.value = true }
            }
            override fun onDone(utteranceId: String) {
                scope.launch {
                    _isSpeaking.value = false
                    _currentUtterance.value = null
                    pendingUtterances.tryReceive().getOrNull()?.complete(TTSResult.Success(utteranceId))
                }
            }
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String) {
                scope.launch {
                    _isSpeaking.value = false
                    _currentUtterance.value = null
                    pendingUtterances.tryReceive().getOrNull()?.complete(
                        TTSResult.Error("TTS error for utterance $utteranceId", null)
                    )
                }
            }
        })
        scope.launch { processQueue() }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            // TTS ready
        }
    }

    override suspend fun speak(text: String, locale: String, pitch: Float, rate: Float): TTSResult {
        val utteranceId = "utt_${utteranceCounter.incrementAndGet()}"
        val deferred = CompletableDeferred<TTSResult>()
        pendingUtterances.send(deferred)
        
        scope.launch {
            tts?.let { t ->
                val loc = Locale.forLanguageTag(locale)
                if (t.isLanguageAvailable(loc) >= TextToSpeech.LANG_AVAILABLE) {
                    t.setLanguage(loc)
                    t.setPitch(pitch)
                    t.setSpeechRate(rate)
                    val params = android.os.Bundle().apply {
                        putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, utteranceId)
                    }
                    t.speak(text, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
                    _currentUtterance.value = text
                } else {
                    deferred.complete(TTSResult.Error("Language not available: $locale", null))
                }
            } ?: deferred.complete(TTSResult.Error("TTS not initialized", null))
        }
        return deferred.await()
    }

    override suspend fun stop() {
        tts?.stop()
        _isSpeaking.value = false
        _currentUtterance.value = null
    }

    override suspend fun pause() {
        // Android TTS doesn't support pause directly
    }

    override suspend fun resume() {
        // Android TTS doesn't support resume directly
    }

    override fun isLanguageAvailable(locale: String): Boolean {
        val loc = Locale.forLanguageTag(locale)
        return (tts?.isLanguageAvailable(loc) ?: TextToSpeech.LANG_NOT_SUPPORTED) >= TextToSpeech.LANG_AVAILABLE
    }

    override fun getAvailableLanguages(): List<String> {
        return tts?.availableLanguages?.map { it.toLanguageTag() } ?: emptyList()
    }

    private suspend fun processQueue() {
        for (deferred in pendingUtterances) {
            // Wait for completion is handled by onDone/onError
            deferred.await()
        }
    }

    fun shutdown() {
        tts?.shutdown()
        tts = null
    }
}

class AndroidTTSProvider(
    private val context: Context,
    private val scope: CoroutineScope
) : TTSProvider {
    override val engine: TTSEngine = AndroidTTSEngine(context, scope)

    override fun initialize() {
        // Engine initialized in constructor
    }

    override fun shutdown() {
        (engine as? AndroidTTSEngine)?.shutdown()
    }
}