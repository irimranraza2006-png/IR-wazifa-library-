package com.example.util

import android.content.Context
import android.os.Build
import android.util.Log
import com.example.BuildConfig
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Lightweight, privacy-safe local crash & diagnostic log store.
 * Captures uncaught exceptions into private SharedPreferences (no network, no PII)
 * so users or testers can copy/share a debug report directly from Settings.
 */
object CrashLogStore {
    private const val TAG = "CrashLogStore"
    private const val PREFS_NAME = "ir_wazifa_crash_log"
    private const val KEY_LAST_CRASH = "last_crash_report"
    private const val KEY_LAST_CRASH_TS = "last_crash_timestamp"
    private const val MAX_REPORT_CHARS = 3500

    @Volatile
    private var installed = false

    fun install(context: Context) {
        if (installed) return
        val appContext = context.applicationContext
        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching {
                saveCrash(appContext, thread.name, throwable)
            }.onFailure { err ->
                Log.e(TAG, "Failed to save crash report", err)
            }
            previousHandler?.uncaughtException(thread, throwable)
        }
        installed = true
    }

    private fun saveCrash(context: Context, threadName: String, throwable: Throwable) {
        val sw = StringWriter()
        throwable.printStackTrace(PrintWriter(sw))
        val ts = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        val report = buildString {
            append("App: IR Wazifa Library v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})\n")
            append("Time: $ts\n")
            append("Device: ${Build.MANUFACTURER} ${Build.MODEL} (Android ${Build.VERSION.RELEASE}, SDK ${Build.VERSION.SDK_INT})\n")
            append("Thread: $threadName\n")
            append("Error: ${throwable::class.java.simpleName}: ${throwable.message.orEmpty()}\n\n")
            append(sw.toString())
        }.take(MAX_REPORT_CHARS)

        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LAST_CRASH, report)
            .putLong(KEY_LAST_CRASH_TS, System.currentTimeMillis())
            .commit()
    }

    fun getLastCrashReport(context: Context): String? {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LAST_CRASH, null)
            ?.takeIf { it.isNotBlank() }
    }

    fun hasCrashReport(context: Context): Boolean = getLastCrashReport(context) != null

    fun clearLastCrashReport(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_LAST_CRASH)
            .remove(KEY_LAST_CRASH_TS)
            .apply()
    }

    fun buildDiagnosticSummary(context: Context): String {
        val ts = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        val crash = getLastCrashReport(context)
        return buildString {
            append("IR Wazifa Library Diagnostic Report\n")
            append("Version: v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})\n")
            append("Time: $ts\n")
            append("Device: ${Build.MANUFACTURER} ${Build.MODEL}\n")
            append("Android: ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})\n")
            append("\n")
            if (crash != null) {
                append("--- Last Recorded Crash ---\n")
                append(crash)
            } else {
                append("No crashes recorded on this device.")
            }
        }
    }
}
