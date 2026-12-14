package com.example.util

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import com.example.data.model.IslamicContentBank
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class QuranAudioState(
    val activeKey: String? = null, // "surah:ayah"
    val isPreparing: Boolean = false,
    val isPlaying: Boolean = false,
    val repeatTarget: Int = 1, // 1, 3, 5, 7 for Hifz memorization
    val repeatRemaining: Int = 0,
    val errorMessage: String? = null
)

/**
 * Streams real Quranic Ayah recitations from EveryAyah using Android MediaPlayer,
 * supporting Qari switching and 1x / 3x / 5x / 7x Hifz memorization repeat mode.
 */
object QuranAudioPlayer {
    private const val TAG = "QuranAudioPlayer"
    private var mediaPlayer: MediaPlayer? = null
    private var lastUrl: String? = null

    private val _state = MutableStateFlow(QuranAudioState())
    val state: StateFlow<QuranAudioState> = _state.asStateFlow()

    fun cycleRepeatTarget(): Int {
        val next = when (_state.value.repeatTarget) {
            1 -> 3
            3 -> 5
            5 -> 7
            else -> 1
        }
        _state.value = _state.value.copy(repeatTarget = next)
        return next
    }

    fun togglePlayAyah(
        surahId: Int,
        ayahNumber: Int,
        qariId: String
    ) {
        val key = "$surahId:$ayahNumber"
        val current = _state.value
        if (current.activeKey == key && (current.isPlaying || current.isPreparing)) {
            stop()
            return
        }

        val qari = IslamicContentBank.qariById(qariId)
        val sss = surahId.toString().padStart(3, '0')
        val aaa = ayahNumber.toString().padStart(3, '0')
        val url = "https://everyayah.com/data/${qari.everyAyahFolder}/$sss$aaa.mp3"
        playUrl(key = key, url = url, repeatsLeft = current.repeatTarget.coerceAtLeast(1) - 1)
    }

    private fun playUrl(key: String, url: String, repeatsLeft: Int) {
        releasePlayer()
        lastUrl = url
        _state.value = _state.value.copy(
            activeKey = key,
            isPreparing = true,
            isPlaying = false,
            repeatRemaining = repeatsLeft,
            errorMessage = null
        )

        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(url)
                setOnPreparedListener { player ->
                    _state.value = _state.value.copy(isPreparing = false, isPlaying = true)
                    player.start()
                }
                setOnCompletionListener { player ->
                    val left = _state.value.repeatRemaining
                    if (left > 0) {
                        _state.value = _state.value.copy(repeatRemaining = left - 1)
                        runCatching {
                            player.seekTo(0)
                            player.start()
                        }.onFailure { stop() }
                    } else {
                        stop()
                    }
                }
                setOnErrorListener { _, what, extra ->
                    Log.e(TAG, "MediaPlayer error what=$what extra=$extra url=$url")
                    _state.value = _state.value.copy(
                        activeKey = null,
                        isPreparing = false,
                        isPlaying = false,
                        repeatRemaining = 0,
                        errorMessage = "তিলাওয়াত লোড করতে ইন্টারনেট সংযোগ প্রয়োজন"
                    )
                    releasePlayer()
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start Quran audio", e)
            _state.value = _state.value.copy(
                activeKey = null,
                isPreparing = false,
                isPlaying = false,
                errorMessage = "অডিও চালু করা যায়নি"
            )
            releasePlayer()
        }
    }

    fun stop() {
        releasePlayer()
        _state.value = _state.value.copy(
            activeKey = null,
            isPreparing = false,
            isPlaying = false,
            repeatRemaining = 0,
            errorMessage = null
        )
    }

    private fun releasePlayer() {
        runCatching {
            mediaPlayer?.stop()
        }
        runCatching {
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }
}
