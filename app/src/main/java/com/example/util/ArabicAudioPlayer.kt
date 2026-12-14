package com.example.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.data.model.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

/**
 * Lightweight Android TextToSpeech playback controller for reciting Arabic Duas/Verses
 * or reading Bangla/Urdu/English translations aloud with play/stop state tracking.
 */
object ArabicAudioPlayer {
    private var tts: TextToSpeech? = null
    private var isReady: Boolean = false
    private var pendingSpeak: (() -> Unit)? = null

    private val _playingId = MutableStateFlow<String?>(null)
    val playingId: StateFlow<String?> = _playingId.asStateFlow()

    fun toggleSpeak(
        context: Context,
        id: String,
        arabicText: String,
        fallbackText: String,
        appLanguage: AppLanguage,
        onError: (String) -> Unit
    ) {
        if (_playingId.value == id) {
            stop()
            return
        }

        val cleanArabic = arabicText.trim()
        val cleanFallback = fallbackText.trim()
        val targetText = if (cleanArabic.isNotBlank()) cleanArabic else cleanFallback
        if (targetText.isBlank()) return

        val action: () -> Unit = {
            val engine = tts
            if (engine == null || !isReady) {
                onError(errorMessage(appLanguage))
            } else {
                val primaryLocale = if (cleanArabic.isNotBlank()) {
                    Locale("ar")
                } else {
                    localeFor(appLanguage)
                }
                val res = engine.setLanguage(primaryLocale)
                val spokeText = if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    // Fallback to app language if Arabic TTS voice isn't installed on this device
                    val altLocale = localeFor(appLanguage)
                    val altRes = engine.setLanguage(altLocale)
                    if (altRes == TextToSpeech.LANG_MISSING_DATA || altRes == TextToSpeech.LANG_NOT_SUPPORTED) {
                        engine.setLanguage(Locale.US)
                    }
                    if (cleanFallback.isNotBlank()) cleanFallback.take(800) else targetText.take(800)
                } else {
                    targetText.take(800)
                }

                engine.setSpeechRate(if (cleanArabic.isNotBlank()) 0.82f else 0.94f)
                _playingId.value = id
                engine.speak(spokeText, TextToSpeech.QUEUE_FLUSH, null, id)
            }
        }

        if (tts != null && isReady) {
            action()
        } else {
            pendingSpeak = action
            ensureInitialized(context.applicationContext, appLanguage, onError)
        }
    }

    fun stop() {
        runCatching { tts?.stop() }
        _playingId.value = null
    }

    private fun ensureInitialized(
        appContext: Context,
        appLanguage: AppLanguage,
        onError: (String) -> Unit
    ) {
        if (tts != null) return
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isReady = true
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) = Unit
                    override fun onDone(utteranceId: String?) {
                        if (_playingId.value == utteranceId) _playingId.value = null
                    }
                    @Deprecated("Deprecated in Android API")
                    override fun onError(utteranceId: String?) {
                        if (_playingId.value == utteranceId) _playingId.value = null
                    }
                    override fun onError(utteranceId: String?, errorCode: Int) {
                        if (_playingId.value == utteranceId) _playingId.value = null
                    }
                })
                pendingSpeak?.invoke()
                pendingSpeak = null
            } else {
                isReady = false
                pendingSpeak = null
                onError(errorMessage(appLanguage))
            }
        }
    }

    private fun localeFor(lang: AppLanguage): Locale = when (lang) {
        AppLanguage.BANGLA -> Locale("bn", "BD")
        AppLanguage.URDU -> Locale("ur", "PK")
        AppLanguage.ENGLISH -> Locale.US
    }

    private fun errorMessage(lang: AppLanguage): String = when (lang) {
        AppLanguage.BANGLA -> "এই ফোনে অডিও উচ্চারণ ইঞ্জিন (TTS) চালু করা যায়নি"
        AppLanguage.URDU -> "اس فون میں آڈیو پڑھنے کا انجن (TTS) دستیاب نہیں"
        AppLanguage.ENGLISH -> "Audio speech engine (TTS) is unavailable on this device"
    }
}
