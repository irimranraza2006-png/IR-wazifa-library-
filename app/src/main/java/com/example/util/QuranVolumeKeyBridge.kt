package com.example.util

import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

enum class VolumeKeyDirection {
    UP,
    DOWN
}

/**
 * Bridges hardware Volume Up / Volume Down key presses from MainActivity to active
 * Quran reading screens so users can turn pages or scroll smoothly without changing
 * device media volume.
 */
object QuranVolumeKeyBridge {
    private val activeReaders = AtomicInteger(0)
    private val _events = MutableSharedFlow<VolumeKeyDirection>(
        extraBufferCapacity = 16,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val events: SharedFlow<VolumeKeyDirection> = _events.asSharedFlow()

    fun acquire() {
        activeReaders.incrementAndGet()
    }

    fun release() {
        activeReaders.updateAndGet { current -> (current - 1).coerceAtLeast(0) }
    }

    fun isActive(): Boolean = activeReaders.get() > 0

    fun dispatch(direction: VolumeKeyDirection): Boolean {
        if (!isActive()) return false
        return _events.tryEmit(direction)
    }
}
