package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.util.Log

/**
 * Safe, deprecation-free clipboard helper compatible with API 24–36+
 * (replaces deprecated Compose LocalClipboardManager on Compose BOM 2024.09).
 */
object ClipboardHelper {
    private const val TAG = "ClipboardHelper"

    fun copyText(context: Context, text: String, label: String = "IR Wazifa Library"): Boolean {
        return runCatching {
            val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                ?: return false
            manager.setPrimaryClip(ClipData.newPlainText(label, text))
            true
        }.onFailure { err ->
            Log.w(TAG, "Failed to copy text to clipboard", err)
        }.getOrDefault(false)
    }
}
