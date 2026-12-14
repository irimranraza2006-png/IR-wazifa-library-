package com.example

import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

private const val TAG = "AppCheckInit"

// App Check contract keys defined by the Firebase SDK and runtime harness.
private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val APPCHECK_TOKEN_STORE_PREFIX = "com.google.firebase.appcheck.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

// Private marker so we ONLY reuse DebugAppCheckProviderFactory when a verified harness token
// was explicitly injected via launch Intent (never when DebugAppCheckProviderFactory itself
// auto-generated an unregistered random UUID on a user's physical phone).
private const val APPCHECK_META_PREFS = "ir_wazifa_appcheck_meta"
private const val KEY_HARNESS_TOKEN_VERIFIED = "harness_token_verified"
private const val KEY_RECAPTCHA_MIGRATED_V2 = "recaptcha_migrated_v2"

object AppCheckDiagnostics {
    @Volatile
    var activeProvider: String = "uninitialized"
        internal set

    @Volatile
    var lastTokenReady: Boolean = false
        internal set

    @Volatile
    var lastTokenError: String? = null
        internal set

    /**
     * Ensures an App Check token is fetched (or refreshed) before a Firebase AI request,
     * returning null on success or the real underlying App Check error message on failure.
     */
    suspend fun ensureTokenReady(forceRefresh: Boolean = false, timeoutMs: Long = 8_000L): String? {
        val result = withTimeoutOrNull(timeoutMs) {
            suspendCancellableCoroutine<String?> { cont ->
                try {
                    FirebaseAppCheck.getInstance()
                        .getAppCheckToken(forceRefresh)
                        .addOnSuccessListener { tokenResult ->
                            val token = tokenResult?.token
                            if (!token.isNullOrBlank()) {
                                lastTokenReady = true
                                lastTokenError = null
                                if (cont.isActive) cont.resume(null)
                            } else {
                                val msg = "Empty App Check token ($activeProvider)"
                                lastTokenReady = false
                                lastTokenError = msg
                                if (cont.isActive) cont.resume(msg)
                            }
                        }
                        .addOnFailureListener { err ->
                            val detail = err.localizedMessage?.take(160) ?: err.javaClass.simpleName
                            val msg = "App Check ($activeProvider): $detail"
                            lastTokenReady = false
                            lastTokenError = msg
                            Log.e(TAG, "App Check token fetch failed: $msg", err)
                            if (cont.isActive) cont.resume(msg)
                        }
                } catch (e: Exception) {
                    val msg = "App Check ($activeProvider): ${e.localizedMessage ?: e.javaClass.simpleName}"
                    lastTokenReady = false
                    lastTokenError = msg
                    if (cont.isActive) cont.resume(msg)
                }
            }
        }
        return result
    }
}

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        // 1. Ensure FirebaseApp is initialized
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }

        val persistenceKey = FirebaseApp.getInstance().persistenceKey
        val debugPrefs = context.getSharedPreferences(
            "$DEBUG_STORE_PREFIX$persistenceKey",
            Context.MODE_PRIVATE
        )
        val tokenStorePrefs = context.getSharedPreferences(
            "$APPCHECK_TOKEN_STORE_PREFIX$persistenceKey",
            Context.MODE_PRIVATE
        )
        val metaPrefs = context.getSharedPreferences(APPCHECK_META_PREFS, Context.MODE_PRIVATE)

        if (BuildConfig.DEBUG) {
            // 2. Debug: Check if the AI Studio emulator/test harness supplied a debug token
            val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)

            if (!debugToken.isNullOrEmpty()) {
                // CRITICAL: Use synchronous commit() so the secret is written before
                // DebugAppCheckProviderFactory reads it.
                debugPrefs.edit()
                    .putString(DEBUG_SECRET_KEY, debugToken)
                    .commit()
                metaPrefs.edit()
                    .putBoolean(KEY_HARNESS_TOKEN_VERIFIED, true)
                    .commit()
                Log.d(TAG, "App Check debug secret configured from launch Intent.")
                FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                    DebugAppCheckProviderFactory.getInstance()
                )
                AppCheckDiagnostics.activeProvider = "debug_harness"
                Log.d(TAG, "DebugAppCheckProviderFactory installed.")
            } else if (
                metaPrefs.getBoolean(KEY_HARNESS_TOKEN_VERIFIED, false) &&
                !debugPrefs.getString(DEBUG_SECRET_KEY, null).isNullOrEmpty()
            ) {
                // Same AI Studio emulator relaunched without repeating the Intent extra
                FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                    DebugAppCheckProviderFactory.getInstance()
                )
                AppCheckDiagnostics.activeProvider = "debug_harness"
                Log.d(TAG, "DebugAppCheckProviderFactory installed with verified harness token.")
            } else {
                // Real Android phone running standalone APK (fresh install OR in-place upgrade).
                // Clear any stale auto-generated debug secret or cached token from older builds,
                // then install & pre-warm reCAPTCHA Enterprise App Check.
                if (debugPrefs.contains(DEBUG_SECRET_KEY)) {
                    debugPrefs.edit().remove(DEBUG_SECRET_KEY).commit()
                }
                if (!metaPrefs.getBoolean(KEY_RECAPTCHA_MIGRATED_V2, false)) {
                    tokenStorePrefs.edit().clear().commit()
                    metaPrefs.edit().putBoolean(KEY_RECAPTCHA_MIGRATED_V2, true).commit()
                }
                if (!installRecaptchaProvider(context)) {
                    Log.w(TAG, "No debug token or recaptcha_site_key found; falling back to DebugAppCheckProviderFactory.")
                    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                        DebugAppCheckProviderFactory.getInstance()
                    )
                    AppCheckDiagnostics.activeProvider = "debug_fallback"
                }
            }
        } else {
            // 3. Release: Look up recaptcha_site_key safely without throwing Resources.NotFoundException
            installRecaptchaProvider(context)
        }
    } catch (e: Exception) {
        AppCheckDiagnostics.lastTokenError = e.localizedMessage ?: e.javaClass.simpleName
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}

private fun installRecaptchaProvider(context: Context): Boolean {
    val resId = context.resources.getIdentifier(RECAPTCHA_SITE_KEY_RES, "string", context.packageName)
    if (resId != 0) {
        val siteKey = context.getString(resId)
        if (siteKey.isNotBlank()) {
            val appCheck = FirebaseAppCheck.getInstance()
            appCheck.setTokenAutoRefreshEnabled(true)
            appCheck.installAppCheckProviderFactory(
                RecaptchaAppCheckProviderFactory.getInstance(siteKey)
            )
            AppCheckDiagnostics.activeProvider = "recaptcha"
            Log.d(TAG, "RecaptchaAppCheckProviderFactory installed; pre-warming token.")
            // Pre-warm reCAPTCHA client immediately on startup so first AI chat doesn't race cold init
            appCheck.getAppCheckToken(false)
                .addOnSuccessListener { result ->
                    AppCheckDiagnostics.lastTokenReady = !result?.token.isNullOrBlank()
                    AppCheckDiagnostics.lastTokenError = null
                    Log.d(TAG, "App Check reCAPTCHA token pre-warmed successfully.")
                }
                .addOnFailureListener { err ->
                    val detail = err.localizedMessage?.take(160) ?: err.javaClass.simpleName
                    AppCheckDiagnostics.lastTokenReady = false
                    AppCheckDiagnostics.lastTokenError = "reCAPTCHA: $detail"
                    Log.e(TAG, "App Check reCAPTCHA pre-warm failed: $detail", err)
                }
            return true
        } else {
            AppCheckDiagnostics.lastTokenError = "recaptcha_site_key is blank"
            Log.e(TAG, "recaptcha_site_key resource string is blank.")
        }
    } else {
        AppCheckDiagnostics.lastTokenError = "recaptcha_site_key missing"
        Log.e(TAG, "recaptcha_site_key string resource not found in package.")
    }
    return false
}
