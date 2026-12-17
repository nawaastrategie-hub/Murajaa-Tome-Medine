package com.murajaa.platform.stt

import android.content.Context
import android.content.Intent
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import com.murajaa.domain.stt.STTEngine
import com.murajaa.domain.stt.STTProvider
import com.murajaa.domain.stt.RecognitionState
import com.murajaa.domain.stt.STTResult
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AndroidSTTEngine(
    private val context: Context,
    private val scope: CoroutineScope
) : STTEngine, RecognitionListener {

    private var recognizer: SpeechRecognizer? = null
    private val pendingRecognition = Channel<CompletableDeferred<STTResult>>(Channel.UNLIMITED)

    private val _isListening = MutableStateFlow(false)
    override val isListening: kotlinx.coroutines.flow.StateFlow<Boolean> = _isListening.asStateFlow()

    private val _recognitionState = MutableStateFlow(RecognitionState.IDLE)
    override val recognitionState: kotlinx.coroutines.flow.StateFlow<RecognitionState> = _recognitionState.asStateFlow()

    private val _partialResults = MutableStateFlow<List<String>>(emptyList())
    override val partialResults: kotlinx.coroutines.flow.StateFlow<List<String>> = _partialResults.asStateFlow()

    private val _finalResult = MutableStateFlow<String?>(null)
    override val finalResult: kotlinx.coroutines.flow.StateFlow<String?> = _finalResult.asStateFlow()

    init {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            recognizer = SpeechRecognizer.createSpeechRecognizer(context)
            recognizer?.setRecognitionListener(this)
        }
        scope.launch { processQueue() }
    }

    override suspend fun startListening(locale: String, partialResults: Boolean): STTResult {
        val deferred = CompletableDeferred<STTResult>()
        pendingRecognition.send(deferred)
        
        scope.launch {
            recognizer?.let { rec ->
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, locale)
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, partialResults)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
                    putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 1500)
                    putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 1500)
                }
                _recognitionState.value = RecognitionState.STARTING
                rec.startListening(intent)
            } ?: deferred.complete(STTResult.Error("SpeechRecognizer not available", null))
        }
        return deferred.await()
    }

    override suspend fun stopListening() {
        recognizer?.stopListening()
    }

    override suspend fun cancel() {
        recognizer?.cancel()
        _isListening.value = false
        _recognitionState.value = RecognitionState.CANCELLED
        _partialResults.value = emptyList()
    }

    override fun isRecognitionAvailable(locale: String): Boolean {
        return SpeechRecognizer.isRecognitionAvailable(context)
    }

    override fun getSupportedLocales(): List<String> {
        // Android doesn't expose this directly, return common ones
        return listOf("ar", "ar-SA", "ar-EG", "ar-MA", "fr", "en")
    }

    // RecognitionListener callbacks
    override fun onReadyForSpeech(params: android.os.Bundle?) {
        scope.launch {
            _isListening.value = true
            _recognitionState.value = RecognitionState.LISTENING
            _partialResults.value = emptyList()
            _finalResult.value = null
        }
    }

    override fun onBeginningOfSpeech() {
        scope.launch { _recognitionState.value = RecognitionState.LISTENING }
    }

    override fun onRmsChanged(rmsdB: Float) {}

    override fun onBufferReceived(buffer: ByteArray?) {}

    override fun onEndOfSpeech() {
        scope.launch { _recognitionState.value = RecognitionState.PROCESSING }
    }

    override fun onError(error: Int) {
        val msg = when (error) {
            SpeechRecognizer.ERROR_NETWORK -> "Erreur réseau"
            SpeechRecognizer.ERROR_AUDIO -> "Erreur audio"
            SpeechRecognizer.ERROR_SERVER -> "Erreur serveur"
            SpeechRecognizer.ERROR_CLIENT -> "Erreur client"
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Timeout parole"
            SpeechRecognizer.ERROR_NO_MATCH -> "Aucune correspondance"
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Reconnaisseur occupé"
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Permissions insuffisantes"
            else -> "Erreur inconnue ($error)"
        }
        scope.launch {
            _isListening.value = false
            _recognitionState.value = RecognitionState.ERROR
            pendingRecognition.tryReceive().getOrNull()?.complete(STTResult.Error(msg, null))
        }
    }

    override fun onResults(results: android.os.Bundle?) {
        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION) ?: emptyList()
        val bestMatch = matches.firstOrNull() ?: ""
        scope.launch {
            _isListening.value = false
            _recognitionState.value = RecognitionState.COMPLETED
            _finalResult.value = bestMatch
            _partialResults.value = matches
            pendingRecognition.tryReceive().getOrNull()?.complete(STTResult.Success(bestMatch, 1.0f))
        }
    }

    override fun onPartialResults(partialResults: android.os.Bundle?) {
        val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION) ?: emptyList()
        scope.launch {
            _partialResults.value = matches
        }
    }

    override fun onEvent(eventType: Int, params: android.os.Bundle?) {}

    private suspend fun processQueue() {
        for (deferred in pendingRecognition) {
            deferred.await()
        }
    }

    fun shutdown() {
        recognizer?.destroy()
        recognizer = null
    }
}

class AndroidSTTProvider(
    private val context: Context,
    private val scope: CoroutineScope
) : STTProvider {
    override val engine: STTEngine = AndroidSTTEngine(context, scope)

    override fun initialize() {}

    override fun shutdown() {
        (engine as? AndroidSTTEngine)?.shutdown()
    }
}