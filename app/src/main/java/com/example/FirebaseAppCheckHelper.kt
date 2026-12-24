package com.example

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.security.MessageDigest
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
private const val KEY_MIGRATED_VERSION_CODE = "appcheck_migrated_version_code"

// Registered AI Studio debug keystore SHA-256 for com.aistudio.shajrahaliyah.qrzatx
private const val REGISTERED_SHA256 =
    "7D:3E:0F:5B:B6:89:52:75:93:E3:27:0D:DF:28:9C:FC:15:E4:B8:19:07:26:0D:23:B3:55:78:7F:B7:92:51:33"

object AppCheckDiagnostics {
    @Volatile
    var activeProvider: String = "uninitialized"
        internal set

    @Volatile
    var lastInitError: String? = null
        internal set

    @Volatile
    var configuredInProcess: Boolean = false
        internal set

    @Volatile
    var configuredSiteKeyPrefix: String? = null
        internal set

    @Volatile
    var firstTokenOutcome: String? = null
        internal set

    /**
     * Reads this APK's own signing certificate SHA-256 locally (zero network calls) so
     * App Check failures immediately reveal whether a GitHub Actions signing key mismatch occurred.
     */
    fun getSigningSha256(context: Context): String? {
        return runCatching {
            val pm = context.packageManager
            val certBytes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val info = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
                val signers = info.signingInfo?.apkContentsSigners
                signers?.firstOrNull()?.toByteArray()
            } else {
                @Suppress("DEPRECATION")
                val info = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES)
                @Suppress("DEPRECATION")
                info.signatures?.firstOrNull()?.toByteArray()
            } ?: return null

            val digest = MessageDigest.getInstance("SHA-256").digest(certBytes)
            digest.joinToString(":") { b -> "%02X".format(b) }
        }.getOrNull()
    }

    suspend fun preflightAppCheckStatus(): String {
        firstTokenOutcome?.let { existing ->
            if (existing.startsWith("tok=OK")) {
                return existing
            }
        }
        val outcome = withTimeoutOrNull(8_000L) {
            suspendCancellableCoroutine { cont ->
                runCatching {
                    FirebaseAppCheck.getInstance().getAppCheckToken(false)
                        .addOnSuccessListener { result ->
                            if (cont.isActive) {
                                cont.resume("tok=OK(${result.token.length})")
                            }
                        }
                        .addOnFailureListener { ex ->
                            if (cont.isActive) {
                                val msg = (ex.cause?.localizedMessage ?: ex.localizedMessage ?: ex.javaClass.simpleName)
                                    .replace("\n", " ")
                                    .take(180)
                                cont.resume("firstErr=$msg")
                            }
                        }
                }.onFailure { ex ->
                    if (cont.isActive) {
                        val msg = (ex.cause?.localizedMessage ?: ex.localizedMessage ?: ex.javaClass.simpleName)
                            .replace("\n", " ")
                            .take(180)
                        cont.resume("firstEx=$msg")
                    }
                }
            }
        } ?: "firstErr=timeout"
        firstTokenOutcome = outcome
        return outcome
    }

    suspend fun probeAppCheckTokenStatus(): String {
        firstTokenOutcome?.let { first ->
            if (first.startsWith("tok=OK")) {
                return first
            }
        }
        return withTimeoutOrNull(6_000L) {
            suspendCancellableCoroutine { cont ->
                runCatching {
                    FirebaseAppCheck.getInstance().getAppCheckToken(true)
                        .addOnSuccessListener { result ->
                            if (cont.isActive) {
                                val ok = "tok=OK(${result.token.length})"
                                firstTokenOutcome = ok
                                cont.resume(ok)
                            }
                        }
                        .addOnFailureListener { ex ->
                            if (cont.isActive) {
                                val msg = (ex.cause?.localizedMessage ?: ex.localizedMessage ?: ex.javaClass.simpleName)
                                    .replace("\n", " ")
                                    .take(160)
                                cont.resume("tokErr=$msg")
                            }
                        }
                }.onFailure { ex ->
                    if (cont.isActive) {
                        val msg = (ex.cause?.localizedMessage ?: ex.localizedMessage ?: ex.javaClass.simpleName)
                            .replace("\n", " ")
                            .take(160)
                        cont.resume("tokEx=$msg")
                    }
                }
            }
        } ?: "tok=timeout"
    }

    fun formatExceptionCauseChain(e: Throwable): String {
        return generateSequence(e) { it.cause }
            .take(4)
            .mapNotNull { t ->
                val name = t.javaClass.simpleName
                val msg = t.localizedMessage?.replace("\n", " ")?.trim().orEmpty()
                if (msg.isNotBlank()) "$name: $msg" else name
            }
            .distinct()
            .joinToString(" -> ")
            .take(240)
    }

    fun formatAppCheckFailure(context: Context, rawError: String, tokenProbe: String? = null): String {
        val actualSha = getSigningSha256(context)
        val shaStatus = when {
            actualSha == null -> ""
            actualSha.equals(REGISTERED_SHA256, ignoreCase = true) -> " [SHA OK]"
            else -> " [SHA mismatch: ${actualSha.take(23)}...]"
        }
        val appIdSuffix = runCatching {
            FirebaseApp.getInstance().options.applicationId.takeLast(8)
        }.getOrNull()
        val metaParts = buildList {
            add("v${BuildConfig.VERSION_NAME}")
            add(activeProvider)
            configuredSiteKeyPrefix?.let { add("key=$it") }
            appIdSuffix?.let { add("app=..$it") }
            tokenProbe?.let { add(it) }
        }.joinToString(",")
        val base = lastInitError ?: rawError
        return "$base ($metaParts)$shaStatus"
    }
}

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        // 1. Ensure FirebaseApp is initialized
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }

        val debugToken = if (BuildConfig.DEBUG) intent?.getStringExtra(DEBUG_TOKEN_EXTRA) else null
        if (AppCheckDiagnostics.configuredInProcess && debugToken.isNullOrEmpty()) {
            return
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
                AppCheckDebugResolver.debugFactoryOrNull()?.let { factory ->
                    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(factory)
                    AppCheckDiagnostics.activeProvider = "debug_harness"
                    AppCheckDiagnostics.configuredInProcess = true
                    Log.d(TAG, "DebugAppCheckProviderFactory installed.")
                }
            } else if (
                metaPrefs.getBoolean(KEY_HARNESS_TOKEN_VERIFIED, false) &&
                !debugPrefs.getString(DEBUG_SECRET_KEY, null).isNullOrEmpty()
            ) {
                // Same AI Studio emulator relaunched without repeating the Intent extra
                AppCheckDebugResolver.debugFactoryOrNull()?.let { factory ->
                    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(factory)
                    AppCheckDiagnostics.activeProvider = "debug_harness"
                    AppCheckDiagnostics.configuredInProcess = true
                    Log.d(TAG, "DebugAppCheckProviderFactory installed with verified harness token.")
                }
            } else {
                // Real Android phone running standalone APK: clear any stale debug secret and reset
                // cached App Check token/backoff store whenever the app upgrades to a new versionCode.
                if (debugPrefs.contains(DEBUG_SECRET_KEY)) {
                    debugPrefs.edit().remove(DEBUG_SECRET_KEY).commit()
                }
                val lastClearedVc = metaPrefs.getInt(KEY_MIGRATED_VERSION_CODE, -1)
                if (lastClearedVc != BuildConfig.VERSION_CODE) {
                    tokenStorePrefs.edit().clear().commit()
                    metaPrefs.edit().putInt(KEY_MIGRATED_VERSION_CODE, BuildConfig.VERSION_CODE).commit()
                }
                if (!installRecaptchaProvider(context)) {
                    AppCheckDebugResolver.debugFactoryOrNull()?.let { factory ->
                        Log.w(TAG, "No debug token or recaptcha_site_key found; falling back to DebugAppCheckProviderFactory.")
                        FirebaseAppCheck.getInstance().installAppCheckProviderFactory(factory)
                        AppCheckDiagnostics.activeProvider = "debug_fallback"
                    }
                }
                AppCheckDiagnostics.configuredInProcess = true
            }
        } else {
            // 3. Release: Look up recaptcha_site_key safely without throwing Resources.NotFoundException
            val lastClearedVc = metaPrefs.getInt(KEY_MIGRATED_VERSION_CODE, -1)
            if (lastClearedVc != BuildConfig.VERSION_CODE) {
                tokenStorePrefs.edit().clear().commit()
                metaPrefs.edit().putInt(KEY_MIGRATED_VERSION_CODE, BuildConfig.VERSION_CODE).commit()
            }
            installRecaptchaProvider(context)
            AppCheckDiagnostics.configuredInProcess = true
        }
    } catch (e: Exception) {
        AppCheckDiagnostics.lastInitError = e.localizedMessage ?: e.javaClass.simpleName
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}

private fun installRecaptchaProvider(context: Context): Boolean {
    val resId = context.resources.getIdentifier(RECAPTCHA_SITE_KEY_RES, "string", context.packageName)
    if (resId != 0) {
        val siteKey = context.getString(resId).trim()
        if (siteKey.isNotBlank()) {
            val appCheck = FirebaseAppCheck.getInstance()
            appCheck.installAppCheckProviderFactory(
                RecaptchaAppCheckProviderFactory.getInstance(siteKey),
                /* isTokenAutoRefreshEnabled = */ true
            )
            AppCheckDiagnostics.activeProvider = "recaptcha"
            AppCheckDiagnostics.configuredSiteKeyPrefix = siteKey.take(8)
            AppCheckDiagnostics.lastInitError = null
            Log.d(TAG, "RecaptchaAppCheckProviderFactory installed cleanly.")
            return true
        } else {
            AppCheckDiagnostics.lastInitError = "recaptcha_site_key is blank"
            Log.e(TAG, "recaptcha_site_key resource string is blank.")
        }
    } else {
        AppCheckDiagnostics.lastInitError = "recaptcha_site_key missing"
        Log.e(TAG, "recaptcha_site_key string resource not found in package.")
    }
    return false
}
