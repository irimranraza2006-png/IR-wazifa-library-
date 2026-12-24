package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.util.Log
import com.example.data.model.IslamicContentBank
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileInputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.atomic.AtomicInteger

data class QuranAudioState(
    val activeKey: String? = null, // "surah:ayah" matching UI ayah number
    val isPreparing: Boolean = false,
    val isPlaying: Boolean = false,
    val isQueueMode: Boolean = false,
    val queueTag: String? = null,
    val repeatTarget: Int = 1, // 1, 3, 5, 7 for Hifz memorization
    val repeatRemaining: Int = 0,
    val errorMessage: String? = null
)

/**
 * Reliable Quran Ayah recitation player using local MP3 disk caching + FileDescriptor playback
 * from EveryAyah, avoiding NuPlayer HTTPS streaming cutoffs and properly aligning Indo-Pak vs Hafs
 * Surah Al-Fatiha numbering.
 */
object QuranAudioPlayer {
    private const val TAG = "QuranAudioPlayer"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val generation = AtomicInteger(0)

    @Volatile
    private var mediaPlayer: MediaPlayer? = null

    @Volatile
    private var downloadJob: Job? = null

    @Volatile
    private var audioManager: AudioManager? = null

    @Volatile
    private var focusRequest: AudioFocusRequest? = null

    @Volatile
    private var activeQueue: List<Pair<Int, Int>> = emptyList()

    @Volatile
    private var activeQueueIndex: Int = -1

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

    /**
     * Maps display Ayah numbering to EveryAyah's standard Hafs MP3 file numbering.
     * In Kanz-ul-Iman Translation / Tafsir mode (useStandardHafsNumbering = false), Surah Al-Fatiha
     * places Bismillah in the header (0) and numbers Alhamdulillah as 1..Ghairil-maghdubi as 7,
     * whereas EveryAyah numbers Bismillah as 001001, Alhamdulillah as 001002, and combines 6+7 in 001007.
     */
    fun resolveAudioAyahNumber(
        surahId: Int,
        displayAyahNumber: Int,
        useStandardHafsNumbering: Boolean
    ): Int {
        if (surahId != 1 || useStandardHafsNumbering) {
            return displayAyahNumber.coerceAtLeast(1)
        }
        return when (displayAyahNumber) {
            0 -> 1 // Bismillah header
            in 1..5 -> displayAyahNumber + 1 // Alhamdulillah (1->2) .. Ihdina (5->6)
            6, 7 -> 7 // Siratal-ladhina + Ghairil-maghdubi both reside in 001007.mp3
            else -> displayAyahNumber.coerceAtLeast(1)
        }
    }

    fun togglePlayQueue(
        context: Context,
        queueTag: String,
        items: List<Pair<Int, Int>>,
        qariId: String,
        useStandardHafsNumbering: Boolean = true
    ) {
        val current = _state.value
        if (current.isQueueMode && current.queueTag == queueTag && (current.isPlaying || current.isPreparing)) {
            stop()
            return
        }
        if (items.isEmpty()) return
        activeQueue = items
        activeQueueIndex = 0
        playAtQueueIndex(context.applicationContext, queueTag, qariId, useStandardHafsNumbering)
    }

    private fun playAtQueueIndex(
        appCtx: Context,
        queueTag: String,
        qariId: String,
        useStandardHafsNumbering: Boolean
    ) {
        val queue = activeQueue
        val idx = activeQueueIndex
        if (idx !in queue.indices) {
            stop()
            return
        }
        val (surahId, ayahNumber) = queue[idx]
        startPlaybackInternal(
            appCtx = appCtx,
            surahId = surahId,
            ayahNumber = ayahNumber,
            qariId = qariId,
            useStandardHafsNumbering = useStandardHafsNumbering,
            isQueue = true,
            queueTag = queueTag
        )
    }

    fun togglePlayAyah(
        context: Context,
        surahId: Int,
        ayahNumber: Int,
        qariId: String,
        useStandardHafsNumbering: Boolean = true
    ) {
        val key = "$surahId:$ayahNumber"
        val current = _state.value
        if (!current.isQueueMode && current.activeKey == key && (current.isPlaying || current.isPreparing)) {
            stop()
            return
        }
        activeQueue = emptyList()
        activeQueueIndex = -1
        startPlaybackInternal(
            appCtx = context.applicationContext,
            surahId = surahId,
            ayahNumber = ayahNumber,
            qariId = qariId,
            useStandardHafsNumbering = useStandardHafsNumbering,
            isQueue = false,
            queueTag = null
        )
    }

    private fun startPlaybackInternal(
        appCtx: Context,
        surahId: Int,
        ayahNumber: Int,
        qariId: String,
        useStandardHafsNumbering: Boolean,
        isQueue: Boolean,
        queueTag: String?
    ) {
        val key = "$surahId:$ayahNumber"
        val current = _state.value

        val mappedAyah = resolveAudioAyahNumber(surahId, ayahNumber, useStandardHafsNumbering)
        val qari = IslamicContentBank.qariById(qariId)
        val sss = surahId.toString().padStart(3, '0')
        val aaa = mappedAyah.toString().padStart(3, '0')
        val url = "https://everyayah.com/data/${qari.everyAyahFolder}/$sss$aaa.mp3"
        val cacheDir = File(appCtx.cacheDir, "quran_audio/${qari.id}").apply { mkdirs() }
        val targetFile = File(cacheDir, "$sss$aaa.mp3")

        val gen = generation.incrementAndGet()
        downloadJob?.cancel()
        releasePlayer()

        val repeatsLeft = if (isQueue) 0 else (current.repeatTarget.coerceAtLeast(1) - 1)
        _state.value = _state.value.copy(
            activeKey = key,
            isPreparing = true,
            isPlaying = false,
            isQueueMode = isQueue,
            queueTag = queueTag,
            repeatRemaining = repeatsLeft,
            errorMessage = null
        )

        downloadJob = scope.launch {
            try {
                val cached = ensureMp3Cached(url, targetFile)
                if (generation.get() != gen) return@launch

                // Prefetch next ayah in background while playing continuously
                if (isQueue && activeQueueIndex + 1 in activeQueue.indices) {
                    val (nextS, nextA) = activeQueue[activeQueueIndex + 1]
                    val nextMapped = resolveAudioAyahNumber(nextS, nextA, useStandardHafsNumbering)
                    val nSss = nextS.toString().padStart(3, '0')
                    val nAaa = nextMapped.toString().padStart(3, '0')
                    val nextUrl = "https://everyayah.com/data/${qari.everyAyahFolder}/$nSss$nAaa.mp3"
                    val nextFile = File(cacheDir, "$nSss$nAaa.mp3")
                    scope.launch {
                        runCatching { ensureMp3Cached(nextUrl, nextFile) }
                            .onFailure { Log.w(TAG, "Audio prefetch failed for $nextUrl", it) }
                    }
                }

                requestTransientFocus(appCtx)

                val mp = MediaPlayer()
                mp.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                FileInputStream(cached).use { fis ->
                    mp.setDataSource(fis.fd)
                }
                mp.setOnCompletionListener { player ->
                    if (generation.get() != gen) return@setOnCompletionListener
                    val left = _state.value.repeatRemaining
                    if (left > 0) {
                        _state.value = _state.value.copy(repeatRemaining = left - 1)
                        runCatching {
                            player.seekTo(0)
                            player.start()
                        }.onFailure {
                            Log.w(TAG, "Repeat playback failed for $key", it)
                            stop()
                        }
                    } else if (isQueue && queueTag != null && activeQueueIndex + 1 in activeQueue.indices) {
                        activeQueueIndex++
                        playAtQueueIndex(appCtx, queueTag, qariId, useStandardHafsNumbering)
                    } else {
                        stop()
                    }
                }
                mp.setOnErrorListener { _, what, extra ->
                    Log.e(TAG, "MediaPlayer error what=$what extra=$extra file=${cached.name}")
                    // Delete potentially corrupt cached file so next tap re-fetches cleanly
                    runCatching { cached.delete() }
                        .onFailure { Log.w(TAG, "Failed to delete corrupt cached audio ${cached.name}", it) }
                    if (generation.get() == gen) {
                        releasePlayer()
                        abandonFocus()
                        _state.value = _state.value.copy(
                            activeKey = null,
                            isPreparing = false,
                            isPlaying = false,
                            repeatRemaining = 0,
                            errorMessage = "তিলাওয়াত প্লে করতে সমস্যা হয়েছে; আবার চেষ্টা করুন"
                        )
                    }
                    true
                }
                mp.prepare()
                if (generation.get() != gen) {
                    runCatching { mp.release() }
                        .onFailure { Log.w(TAG, "Failed to release cancelled MediaPlayer", it) }
                    return@launch
                }
                mediaPlayer = mp
                _state.value = _state.value.copy(isPreparing = false, isPlaying = true, errorMessage = null)
                mp.start()
            } catch (e: Exception) {
                if (generation.get() == gen) {
                    Log.e(TAG, "Failed to load/play Quran audio url=$url", e)
                    releasePlayer()
                    abandonFocus()
                    _state.value = _state.value.copy(
                        activeKey = null,
                        isPreparing = false,
                        isPlaying = false,
                        repeatRemaining = 0,
                        errorMessage = "তিলাওয়াত লোড করতে ইন্টারনেট সংযোগ প্রয়োজন"
                    )
                }
            }
        }
    }

    private fun ensureMp3Cached(urlStr: String, targetFile: File): File {
        if (targetFile.exists() && targetFile.length() > 2048L) {
            return targetFile
        }
        val tmpFile = File(targetFile.parentFile, "${targetFile.name}.tmp")
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 15_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "IR-Wazifa-Library-Android")
        }
        try {
            if (conn.responseCode !in 200..299) {
                error("HTTP ${conn.responseCode}")
            }
            val expectedLen = conn.contentLengthLong
            var totalBytes = 0L
            conn.inputStream.use { input ->
                tmpFile.outputStream().use { out ->
                    val buf = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buf)
                        if (read <= 0) break
                        out.write(buf, 0, read)
                        totalBytes += read
                    }
                }
            }
            if (totalBytes < 1024L || (expectedLen > 0 && totalBytes < expectedLen)) {
                tmpFile.delete()
                error("Incomplete MP3 download: $totalBytes / $expectedLen")
            }
            if (targetFile.exists()) targetFile.delete()
            if (!tmpFile.renameTo(targetFile)) {
                tmpFile.copyTo(targetFile, overwrite = true)
                tmpFile.delete()
            }
            return targetFile
        } finally {
            if (tmpFile.exists()) tmpFile.delete()
            conn.disconnect()
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(errorMessage = null)
    }

    fun stop() {
        generation.incrementAndGet()
        downloadJob?.cancel()
        downloadJob = null
        activeQueue = emptyList()
        activeQueueIndex = -1
        releasePlayer()
        abandonFocus()
        _state.value = _state.value.copy(
            activeKey = null,
            isPreparing = false,
            isPlaying = false,
            isQueueMode = false,
            queueTag = null,
            repeatRemaining = 0,
            errorMessage = null
        )
    }

    private fun releasePlayer() {
        val player = mediaPlayer
        mediaPlayer = null
        if (player != null) {
            runCatching {
                if (player.isPlaying) player.stop()
            }.onFailure { Log.w(TAG, "Failed to stop MediaPlayer during release", it) }
            runCatching { player.release() }
                .onFailure { Log.w(TAG, "Failed to release MediaPlayer", it) }
        }
    }

    private fun requestTransientFocus(context: Context) {
        val am = audioManager ?: (context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager)?.also {
            audioManager = it
        } ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                .build()
            focusRequest = req
            runCatching { am.requestAudioFocus(req) }
                .onFailure { Log.w(TAG, "Failed to request audio focus (API 26+)", it) }
        } else {
            @Suppress("DEPRECATION")
            runCatching {
                am.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            }.onFailure { Log.w(TAG, "Failed to request legacy audio focus", it) }
        }
    }

    private fun abandonFocus() {
        val am = audioManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            focusRequest?.let { req ->
                runCatching { am.abandonAudioFocusRequest(req) }
                    .onFailure { Log.w(TAG, "Failed to abandon audio focus (API 26+)", it) }
            }
            focusRequest = null
        } else {
            @Suppress("DEPRECATION")
            runCatching { am.abandonAudioFocus(null) }
                .onFailure { Log.w(TAG, "Failed to abandon legacy audio focus", it) }
        }
    }
}
