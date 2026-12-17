package com.murajaa.domain.stt

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

interface STTEngine {
    val isListening: StateFlow<Boolean>
    val recognitionState: StateFlow<RecognitionState>
    val partialResults: StateFlow<List<String>>
    val finalResult: StateFlow<String?>

    suspend fun startListening(locale: String = "ar", partialResults: Boolean = true): STTResult
    suspend fun stopListening()
    suspend fun cancel()
    
    fun isRecognitionAvailable(locale: String): Boolean
    fun getSupportedLocales(): List<String>
}

enum class RecognitionState {
    IDLE, STARTING, LISTENING, PROCESSING, COMPLETED, ERROR, CANCELLED
}

sealed interface STTResult {
    data class Success(val text: String, val confidence: Float) : STTResult
    data class PartialResult(val text: String) : STTResult
    data class Error(val message: String, val cause: Throwable?) : STTResult
    object Cancelled : STTResult
}

interface STTProvider {
    val engine: STTEngine
    fun initialize()
    fun shutdown()
}