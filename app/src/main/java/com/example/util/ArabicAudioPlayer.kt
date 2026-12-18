package com.example.util

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.data.model.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.ArrayDeque
import java.util.Locale

private data class SpeechSegment(
    val text: String,
    val locale: Locale,
    val speechRate: Float
)

/**
 * Lightweight Android TextToSpeech playback controller for reciting Arabic Duas/Verses
 * or reading mixed Bangla / Arabic / English AI replies aloud with per-script pronunciation.
 */
object ArabicAudioPlayer {
    private var tts: TextToSpeech? = null
    private var isReady: Boolean = false
    private var pendingSpeak: (() -> Unit)? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private val segmentQueue = ArrayDeque<SpeechSegment>()
    private var currentUttGroupId: String? = null

    private val _playingId = MutableStateFlow<String?>(null)
    val playingId: StateFlow<String?> = _playingId.asStateFlow()

    private val ARABIC_RUN_REGEX = Regex("[\\u0600-\\u06FF\\u0750-\\u077F\\uFB50-\\uFDFF\\uFE70-\\uFEFF][\\u0600-\\u06FF\\u0750-\\u077F\\uFB50-\\uFDFF\\uFE70-\\uFEFF\\s،؛؟۔!0-9٠-٩\\-]*")
    private val ENGLISH_RUN_REGEX = Regex("[A-Za-z][A-Za-z0-9'.,:;!?()\\-/\\s]*[A-Za-z0-9]|[A-Za-z]{2,}")
    private val CLEANUP_SYMBOL_REGEX = Regex("[🎯📖📿📚💡🕌🤲✨•*_#|`~]+")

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
                mainHandler.post { onError(errorMessage(appLanguage)) }
            } else {
                segmentQueue.clear()
                currentUttGroupId = id
                val primaryLocale = if (cleanArabic.isNotBlank()) Locale("ar") else localeFor(appLanguage)
                val res = engine.setLanguage(primaryLocale)
                val spokeText = if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    if (cleanFallback.isNotBlank()) cleanFallback else targetText
                } else {
                    targetText
                }
                val activeLocale = if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    localeFor(appLanguage)
                } else {
                    primaryLocale
                }
                val rate = if (cleanArabic.isNotBlank()) 0.84f else 0.96f
                splitForTts(spokeText, maxChunkLen = 750).forEach { chunk ->
                    segmentQueue.addLast(SpeechSegment(chunk, activeLocale, rate))
                }
                _playingId.value = id
                playNextQueuedSegment(appLanguage, onError)
            }
        }

        if (tts != null && isReady) {
            action()
        } else {
            pendingSpeak = action
            ensureInitialized(context.applicationContext, appLanguage, onError)
        }
    }

    /**
     * Speaks a rich AI response aloud by splitting mixed Bangla, Arabic, and English phrases into
     * per-script segments and switching TextToSpeech locale sequentially so each language sounds natural.
     */
    fun toggleSpeakMultilingual(
        context: Context,
        id: String,
        rawText: String,
        appLanguage: AppLanguage,
        onError: (String) -> Unit
    ) {
        if (_playingId.value == id) {
            stop()
            return
        }
        val cleaned = preprocessForSpeech(rawText)
        if (cleaned.isBlank()) return

        val segments = segmentMultilingualText(cleaned, appLanguage)
        if (segments.isEmpty()) return

        val action: () -> Unit = {
            val engine = tts
            if (engine == null || !isReady) {
                mainHandler.post { onError(errorMessage(appLanguage)) }
            } else {
                segmentQueue.clear()
                currentUttGroupId = id
                segments.forEach { seg -> segmentQueue.addLast(seg) }
                _playingId.value = id
                playNextQueuedSegment(appLanguage, onError)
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
        segmentQueue.clear()
        currentUttGroupId = null
        runCatching { tts?.stop() }
        _playingId.value = null
    }

    private fun playNextQueuedSegment(appLanguage: AppLanguage, onError: (String) -> Unit) {
        val engine = tts
        val next = segmentQueue.pollFirst()
        val activeId = currentUttGroupId
        if (engine == null || !isReady || next == null || activeId == null) {
            mainHandler.post {
                if (_playingId.value == activeId || segmentQueue.isEmpty()) {
                    _playingId.value = null
                }
            }
            return
        }

        val langRes = engine.setLanguage(next.locale)
        if (langRes == TextToSpeech.LANG_MISSING_DATA || langRes == TextToSpeech.LANG_NOT_SUPPORTED) {
            val fallbackLocale = localeFor(appLanguage)
            val fbRes = engine.setLanguage(fallbackLocale)
            if (fbRes == TextToSpeech.LANG_MISSING_DATA || fbRes == TextToSpeech.LANG_NOT_SUPPORTED) {
                engine.setLanguage(Locale.US)
            }
        }
        engine.setSpeechRate(next.speechRate)
        val uttId = if (segmentQueue.isEmpty()) activeId else "${activeId}__seg_${segmentQueue.size}"
        val status = engine.speak(next.text, TextToSpeech.QUEUE_FLUSH, null, uttId)
        if (status == TextToSpeech.ERROR) {
            segmentQueue.clear()
            mainHandler.post {
                _playingId.value = null
                onError(errorMessage(appLanguage))
            }
        }
    }

    private fun preprocessForSpeech(raw: String): String {
        return raw
            .replace(CLEANUP_SYMBOL_REGEX, " ")
            .replace(Regex("\\s{2,}"), " ")
            .replace(Regex("\\n{2,}"), "\n")
            .trim()
    }

    private fun segmentMultilingualText(text: String, appLanguage: AppLanguage): List<SpeechSegment> {
        val baseLocale = localeFor(appLanguage)
        val baseRate = 0.97f
        val out = mutableListOf<SpeechSegment>()

        data class Span(val start: Int, val end: Int, val locale: Locale, val rate: Float)
        val spans = mutableListOf<Span>()

        ARABIC_RUN_REGEX.findAll(text).forEach { m ->
            val piece = m.value.trim()
            if (piece.length >= 2) {
                spans.add(Span(m.range.first, m.range.last + 1, Locale("ar"), 0.85f))
            }
        }
        ENGLISH_RUN_REGEX.findAll(text).forEach { m ->
            val piece = m.value.trim()
            if (piece.length >= 3 && spans.none { it.start < m.range.last + 1 && it.end > m.range.first }) {
                spans.add(Span(m.range.first, m.range.last + 1, Locale.US, 0.98f))
            }
        }
        spans.sortBy { it.start }

        var cursor = 0
        for (sp in spans) {
            if (sp.start > cursor) {
                val baseSlice = text.substring(cursor, sp.start).trim()
                if (baseSlice.isNotBlank()) {
                    splitForTts(baseSlice, 650).forEach { chunk ->
                        out.add(SpeechSegment(chunk, baseLocale, baseRate))
                    }
                }
            }
            val segText = text.substring(sp.start, sp.end).trim()
            if (segText.isNotBlank()) {
                splitForTts(segText, 650).forEach { chunk ->
                    out.add(SpeechSegment(chunk, sp.locale, sp.rate))
                }
            }
            cursor = sp.end
        }
        if (cursor < text.length) {
            val tail = text.substring(cursor).trim()
            if (tail.isNotBlank()) {
                splitForTts(tail, 650).forEach { chunk ->
                    out.add(SpeechSegment(chunk, baseLocale, baseRate))
                }
            }
        }

        // Merge tiny consecutive same-locale segments to keep natural flow
        val merged = mutableListOf<SpeechSegment>()
        for (seg in out) {
            val prev = merged.lastOrNull()
            if (prev != null && prev.locale == seg.locale && prev.text.length + seg.text.length < 620) {
                merged[merged.lastIndex] = prev.copy(text = "${prev.text} ${seg.text}")
            } else {
                merged.add(seg)
            }
        }
        return merged
    }

    private fun splitForTts(text: String, maxChunkLen: Int): List<String> {
        val clean = text.trim()
        if (clean.length <= maxChunkLen) return listOf(clean)
        val out = mutableListOf<String>()
        var start = 0
        while (start < clean.length) {
            val endLimit = (start + maxChunkLen).coerceAtMost(clean.length)
            if (endLimit >= clean.length) {
                out.add(clean.substring(start).trim())
                break
            }
            var splitIdx = clean.lastIndexOf('\n', endLimit)
            if (splitIdx <= start + 100) splitIdx = clean.lastIndexOf('।', endLimit)
            if (splitIdx <= start + 100) splitIdx = clean.lastIndexOf('.', endLimit)
            if (splitIdx <= start + 100) splitIdx = clean.lastIndexOf(' ', endLimit)
            if (splitIdx <= start) splitIdx = endLimit
            val piece = clean.substring(start, splitIdx).trim()
            if (piece.isNotBlank()) out.add(piece)
            start = splitIdx + 1
        }
        return out.ifEmpty { listOf(clean.take(maxChunkLen)) }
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
                        val activeGroup = currentUttGroupId ?: return
                        if (utteranceId == null) return
                        if (utteranceId == activeGroup || utteranceId.startsWith("${activeGroup}__seg_")) {
                            mainHandler.post {
                                if (segmentQueue.isNotEmpty() && currentUttGroupId == activeGroup) {
                                    playNextQueuedSegment(appLanguage, onError)
                                } else if (currentUttGroupId == activeGroup) {
                                    currentUttGroupId = null
                                    _playingId.value = null
                                }
                            }
                        }
                    }

                    @Deprecated("Deprecated in Android API")
                    override fun onError(utteranceId: String?) {
                        mainHandler.post {
                            if (segmentQueue.isNotEmpty() && currentUttGroupId != null) {
                                playNextQueuedSegment(appLanguage, onError)
                            } else {
                                currentUttGroupId = null
                                _playingId.value = null
                            }
                        }
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        mainHandler.post {
                            if (segmentQueue.isNotEmpty() && currentUttGroupId != null) {
                                playNextQueuedSegment(appLanguage, onError)
                            } else {
                                currentUttGroupId = null
                                _playingId.value = null
                            }
                        }
                    }
                })
                mainHandler.post {
                    pendingSpeak?.invoke()
                    pendingSpeak = null
                }
            } else {
                isReady = false
                pendingSpeak = null
                mainHandler.post { onError(errorMessage(appLanguage)) }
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
