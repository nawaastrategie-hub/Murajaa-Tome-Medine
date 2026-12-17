package com.murajaa.domain.tts

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

interface TTSEngine {
    val isSpeaking: StateFlow<Boolean>
    val currentUtterance: StateFlow<String?>

    suspend fun speak(text: String, locale: String = "ar", pitch: Float = 1.0f, rate: Float = 1.0f): TTSResult
    suspend fun stop()
    suspend fun pause()
    suspend fun resume()
    
    fun isLanguageAvailable(locale: String): Boolean
    fun getAvailableLanguages(): List<String>
}

interface TTSProvider {
    val engine: TTSEngine
    fun initialize()
    fun shutdown()
}

sealed interface TTSResult {
    data class Success(val utteranceId: String) : TTSResult
    data class Error(val message: String, val cause: Throwable?) : TTSResult
}