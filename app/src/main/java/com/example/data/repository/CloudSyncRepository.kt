package com.example.data.repository

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

private const val CLOUD_SYNC_TAG = "CloudSyncRepository"
private const val BACKUP_DOC_ID = "primary"
private const val BACKUP_SCHEMA_VERSION = 2L

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    GET("get"),
    LIST("list"),
    WRITE("write")
}

data class CloudUserSummary(
    val uid: String,
    val displayName: String,
    val email: String,
    val photoUrl: String = ""
)

data class CloudBackupCounts(
    val bookmarkCount: Int,
    val noteCount: Int,
    val chillaCount: Int,
    val duaCount: Int,
    val customAmalCount: Int
)

data class CloudBackupMeta(
    val updatedAtMs: Long,
    val deviceLabel: String,
    val bookmarkCount: Int,
    val noteCount: Int,
    val chillaCount: Int,
    val duaCount: Int,
    val customAmalCount: Int
)

class CloudSyncRepository(private val context: Context) {

    private val auth: FirebaseAuth by lazy { Firebase.auth }
    private val firestore: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))
    }
    private val credentialManager: CredentialManager by lazy { CredentialManager.create(context) }

    fun observeCurrentUser(): Flow<CloudUserSummary?> = callbackFlow {
        val emitCurrent = {
            val u = auth.currentUser
            trySend(
                if (u != null) {
                    CloudUserSummary(
                        uid = u.uid,
                        displayName = u.displayName.orEmpty().take(120),
                        email = u.email.orEmpty().take(200),
                        photoUrl = u.photoUrl?.toString().orEmpty()
                    )
                } else {
                    null
                }
            )
            Unit
        }
        val listener = FirebaseAuth.AuthStateListener { emitCurrent() }
        emitCurrent()
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    fun currentUserSummary(): CloudUserSummary? {
        val u = auth.currentUser ?: return null
        return CloudUserSummary(
            uid = u.uid,
            displayName = u.displayName.orEmpty().take(120),
            email = u.email.orEmpty().take(200),
            photoUrl = u.photoUrl?.toString().orEmpty()
        )
    }

    suspend fun signInWithGoogle(uiContext: Context): Result<CloudUserSummary> {
        val activity = uiContext.findActivity()
            ?: return Result.failure(IllegalStateException("Activity context unavailable for sign-in"))
        return try {
            val option = GetSignInWithGoogleOption.Builder(
                context.getString(R.string.default_web_client_id)
            ).build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(option)
                .build()

            val response = credentialManager.getCredential(
                request = request,
                context = activity
            )
            val cred = response.credential
            if (cred !is CustomCredential || cred.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                return Result.failure(IllegalStateException("Unexpected credential type"))
            }
            val googleCred = GoogleIdTokenCredential.createFrom(cred.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
            val authResult = auth.signInWithCredential(firebaseCred).await()
            val user = authResult.user
                ?: return Result.failure(IllegalStateException("Google sign-in returned null user"))

            val summary = CloudUserSummary(
                uid = user.uid,
                displayName = user.displayName.orEmpty().take(120),
                email = user.email.orEmpty().take(200),
                photoUrl = user.photoUrl?.toString().orEmpty()
            )
            ensureUserProfileDocument(summary)
            Result.success(summary)
        } catch (e: CancellationException) {
            throw e
        } catch (e: GetCredentialCancellationException) {
            Log.w(CLOUD_SYNC_TAG, "User cancelled Google Sign-In", e)
            Result.failure(e)
        } catch (e: NoCredentialException) {
            Log.w(CLOUD_SYNC_TAG, "No Google credential available on device", e)
            Result.failure(e)
        } catch (e: Exception) {
            Log.e(CLOUD_SYNC_TAG, "Google Sign-In failed", e)
            Result.failure(e)
        }
    }

    suspend fun signOut(): Result<Unit> = withContext(NonCancellable) {
        runCatching {
            runCatching {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            }.onFailure { err ->
                Log.w(CLOUD_SYNC_TAG, "Failed to clear credential state on sign-out", err)
            }
            auth.signOut()
        }
    }

    suspend fun deleteAccountAndCloudData(): Result<Unit> = withContext(NonCancellable + Dispatchers.IO) {
        val user = auth.currentUser
            ?: return@withContext Result.failure(IllegalStateException("Not signed in"))
        val uid = user.uid
        try {
            val userRef = firestore.collection("users").document(uid)
            val backupsSnap = userRef.collection("backups").get().await()
            backupsSnap.documents.forEach { doc ->
                doc.reference.delete().await()
            }
            userRef.delete().await()
            user.delete().await()
            runCatching {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            }.onFailure { err ->
                Log.w(CLOUD_SYNC_TAG, "Failed to clear credential state after account deletion", err)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(CLOUD_SYNC_TAG, "Failed to delete account and cloud data for $uid", e)
            Result.failure(e)
        }
    }

    private suspend fun ensureUserProfileDocument(user: CloudUserSummary) {
        val docPath = "users/${user.uid}"
        val ref = firestore.collection("users").document(user.uid)
        try {
            val snap = ref.get().await()
            if (!snap.exists()) {
                val createMap = buildMap<String, Any> {
                    put("uid", user.uid)
                    if (user.displayName.isNotBlank()) put("displayName", user.displayName.take(120))
                    if (user.email.isNotBlank()) put("email", user.email.take(200))
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                ref.set(createMap).await()
            } else {
                val updateMap = buildMap<String, Any> {
                    if (user.displayName.isNotBlank()) put("displayName", user.displayName.take(120))
                    if (user.email.isNotBlank()) put("email", user.email.take(200))
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                ref.update(updateMap).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
        }
    }

    suspend fun uploadCloudBackup(
        rootJson: JSONObject,
        counts: CloudBackupCounts
    ): Result<Long> = withContext(Dispatchers.IO) {
        val user = auth.currentUser
            ?: return@withContext Result.failure(IllegalStateException("Not signed in"))
        val uid = user.uid
        val nowMs = System.currentTimeMillis()
        val payloadMap = jsonObjectToFirestoreMap(rootJson)
        val deviceLabel = "${Build.MANUFACTURER} ${Build.MODEL}".trim().take(120)

        val userPath = "users/$uid"
        val backupPath = "users/$uid/backups/$BACKUP_DOC_ID"
        val userRef = firestore.collection("users").document(uid)
        val backupRef = userRef.collection("backups").document(BACKUP_DOC_ID)

        try {
            val userSnap = userRef.get().await()
            val displayName = user.displayName.orEmpty().trim().take(120)
            val email = user.email.orEmpty().trim().take(200)
            if (!userSnap.exists()) {
                val userCreate = buildMap<String, Any> {
                    put("uid", uid)
                    if (displayName.isNotBlank()) put("displayName", displayName)
                    if (email.isNotBlank()) put("email", email)
                    put("lastBackupAtMs", nowMs)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                userRef.set(userCreate).await()
            } else {
                val userUpdate = buildMap<String, Any> {
                    if (displayName.isNotBlank()) put("displayName", displayName)
                    if (email.isNotBlank()) put("email", email)
                    put("lastBackupAtMs", nowMs)
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                userRef.update(userUpdate).await()
            }

            val backupSnap = backupRef.get().await()
            if (!backupSnap.exists()) {
                val createFields = buildMap<String, Any> {
                    put("userId", uid)
                    put("schemaVersion", BACKUP_SCHEMA_VERSION)
                    put("payload", payloadMap)
                    put("bookmarkCount", counts.bookmarkCount.coerceIn(0, 100_000).toLong())
                    put("noteCount", counts.noteCount.coerceIn(0, 100_000).toLong())
                    put("chillaCount", counts.chillaCount.coerceIn(0, 100_000).toLong())
                    put("duaCount", counts.duaCount.coerceIn(0, 100_000).toLong())
                    put("customAmalCount", counts.customAmalCount.coerceIn(0, 100_000).toLong())
                    if (deviceLabel.isNotBlank()) put("deviceLabel", deviceLabel)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                backupRef.set(createFields).await()
            } else {
                val updateFields = buildMap<String, Any> {
                    put("schemaVersion", BACKUP_SCHEMA_VERSION)
                    put("payload", payloadMap)
                    put("bookmarkCount", counts.bookmarkCount.coerceIn(0, 100_000).toLong())
                    put("noteCount", counts.noteCount.coerceIn(0, 100_000).toLong())
                    put("chillaCount", counts.chillaCount.coerceIn(0, 100_000).toLong())
                    put("duaCount", counts.duaCount.coerceIn(0, 100_000).toLong())
                    put("customAmalCount", counts.customAmalCount.coerceIn(0, 100_000).toLong())
                    if (deviceLabel.isNotBlank()) put("deviceLabel", deviceLabel)
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                backupRef.update(updateFields).await()
            }
            Result.success(nowMs)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            runCatching { handleFirestoreError(e, OperationType.WRITE, "$userPath -> $backupPath") }
                .fold(onSuccess = { Result.failure(e) }, onFailure = { Result.failure(it) })
        }
    }

    suspend fun fetchCloudBackupMeta(): Result<CloudBackupMeta?> = withContext(Dispatchers.IO) {
        val user = auth.currentUser ?: return@withContext Result.success(null)
        val path = "users/${user.uid}/backups/$BACKUP_DOC_ID"
        try {
            val snap = firestore.collection("users")
                .document(user.uid)
                .collection("backups")
                .document(BACKUP_DOC_ID)
                .get()
                .await()
            if (!snap.exists()) return@withContext Result.success(null)
            val estUpdated = snap.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?.toDate()
                ?.time ?: 0L
            Result.success(
                CloudBackupMeta(
                    updatedAtMs = estUpdated,
                    deviceLabel = snap.getString("deviceLabel").orEmpty(),
                    bookmarkCount = (snap.get("bookmarkCount") as? Number)?.toInt() ?: 0,
                    noteCount = (snap.get("noteCount") as? Number)?.toInt() ?: 0,
                    chillaCount = (snap.get("chillaCount") as? Number)?.toInt() ?: 0,
                    duaCount = (snap.get("duaCount") as? Number)?.toInt() ?: 0,
                    customAmalCount = (snap.get("customAmalCount") as? Number)?.toInt() ?: 0
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            runCatching { handleFirestoreError(e, OperationType.GET, path) }
                .fold(onSuccess = { Result.failure(e) }, onFailure = { Result.failure(it) })
        }
    }

    suspend fun downloadCloudBackup(): Result<JSONObject?> = withContext(Dispatchers.IO) {
        val user = auth.currentUser
            ?: return@withContext Result.failure(IllegalStateException("Not signed in"))
        val path = "users/${user.uid}/backups/$BACKUP_DOC_ID"
        try {
            val snap = firestore.collection("users")
                .document(user.uid)
                .collection("backups")
                .document(BACKUP_DOC_ID)
                .get()
                .await()
            if (!snap.exists()) return@withContext Result.success(null)
            val rawMap = snap.get("payload", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) as? Map<*, *>
                ?: return@withContext Result.success(null)
            Result.success(firestoreMapToJsonObject(rawMap))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            runCatching { handleFirestoreError(e, OperationType.GET, path) }
                .fold(onSuccess = { Result.failure(e) }, onFailure = { Result.failure(it) })
        }
    }

    private fun handleFirestoreError(error: Throwable, operationType: OperationType, path: String?): Nothing {
        val currentUser = auth.currentUser
        val errJson = JSONObject().apply {
            put("error", error.message ?: "Unknown Firestore Error")
            put("operationType", operationType.value)
            put("path", path ?: JSONObject.NULL)
            put(
                "authInfo",
                JSONObject().apply {
                    put("userId", currentUser?.uid ?: JSONObject.NULL)
                    put("email", currentUser?.email ?: JSONObject.NULL)
                    put("emailVerified", currentUser?.isEmailVerified ?: false)
                    put("isAnonymous", currentUser?.isAnonymous ?: false)
                }
            )
        }
        Log.e("FirestoreError", errJson.toString())
        throw error
    }

    private fun jsonObjectToFirestoreMap(obj: JSONObject): Map<String, Any> {
        val out = linkedMapOf<String, Any>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            if (k.isBlank()) continue
            val value = jsonValueToFirestore(obj.get(k))
            if (value != null) {
                out[k] = value
            }
        }
        return out
    }

    private fun jsonValueToFirestore(value: Any?): Any? = when (value) {
        null, JSONObject.NULL -> null
        is JSONObject -> jsonObjectToFirestoreMap(value)
        is JSONArray -> buildList<Any> {
            for (i in 0 until value.length()) {
                val converted = jsonValueToFirestore(value.get(i))
                if (converted != null) add(converted)
            }
        }
        is Int -> value.toLong()
        is Long, is Double, is Boolean, is String -> value
        is Float -> value.toDouble()
        else -> value.toString()
    }

    private fun firestoreMapToJsonObject(map: Map<*, *>): JSONObject {
        val obj = JSONObject()
        map.forEach { (k, v) ->
            val key = k as? String ?: return@forEach
            val jsonVal = firestoreValueToJson(v)
            if (jsonVal != null) {
                obj.put(key, jsonVal)
            }
        }
        return obj
    }

    private fun firestoreValueToJson(value: Any?): Any? = when (value) {
        null -> null
        is Map<*, *> -> firestoreMapToJsonObject(value)
        is List<*> -> JSONArray().apply {
            value.forEach { item ->
                val converted = firestoreValueToJson(item)
                if (converted != null) put(converted)
            }
        }
        is Number, is Boolean, is String -> value
        else -> value.toString()
    }
}

private tailrec fun Context?.findActivity(): Activity? = when (this) {
    null -> null
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
