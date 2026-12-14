package com.example.util

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Lightweight hardware Volume-Button event bus for eyes-closed Tasbih counting.
 * Only consumes hardware volume key presses when [isTasbihCounterActive] is true.
 */
object TasbihVolumeBus {
    private val active = AtomicBoolean(false)
    private val enabledBySettings = AtomicBoolean(true)

    private val _incrementEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 8)
    val incrementEvents: SharedFlow<Unit> = _incrementEvents.asSharedFlow()

    fun setCounterActive(isActive: Boolean) {
        active.set(isActive)
    }

    fun setEnabled(enabled: Boolean) {
        enabledBySettings.set(enabled)
    }

    fun isListening(): Boolean = active.get() && enabledBySettings.get()

    fun emitIncrement(): Boolean {
        if (!isListening()) return false
        return _incrementEvents.tryEmit(Unit)
    }
}
