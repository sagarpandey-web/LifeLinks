package com.example.data

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

@Keep
@IgnoreExtraProperties
data class UserPreferencesDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val preferredRegion: String = "United States",
    val themePreference: String = ThemePreference.LIGHT.name,
    val largeTextEnabled: Boolean = false,
    val bookmarkedArticleIds: List<String> = emptyList(),
    val bookmarkedCenterIds: List<String> = emptyList(),
    val bookmarkedNewsIds: List<String> = emptyList(),
    val completedChecklistIds: List<String> = emptyList(),
    val feedbackSubmittedCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toUserPreferences(): UserPreferences {
        val parsedTheme = ThemePreference.entries.firstOrNull { it.name == themePreference }
            ?: ThemePreference.LIGHT
        val validRegion = if (VerifiedContentRepository.availableRegions.contains(preferredRegion)) {
            preferredRegion
        } else {
            "United States"
        }
        return UserPreferences(
            themePreference = parsedTheme,
            displayName = displayName,
            preferredRegion = validRegion,
            largeTextEnabled = largeTextEnabled,
            bookmarkedArticleIds = bookmarkedArticleIds.toSet(),
            bookmarkedCenterIds = bookmarkedCenterIds.toSet(),
            bookmarkedNewsIds = bookmarkedNewsIds.toSet(),
            completedChecklistIds = completedChecklistIds.toSet(),
            feedbackSubmittedCount = feedbackSubmittedCount.toInt()
        )
    }
}

@Keep
@IgnoreExtraProperties
data class ChatMessageDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val role: String = "user",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

internal fun resolveFirestoreDatabaseId(context: Context): String {
    val resId = context.resources.getIdentifier(
        "firestore_database_id",
        "string",
        context.packageName
    )
    check(resId != 0) {
        "Missing firestore_database_id string resource (firebase_applet_config.xml)."
    }
    return context.getString(resId)
}

class FirestoreUserRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            resolveFirestoreDatabaseId(context.applicationContext)
        )
    )

    private fun requireMatchingUserId(expectedUid: String): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        check(uid == expectedUid && uid.isNotBlank()) {
            "Signed-in user changed; refusing cross-user Firestore operation."
        }
        return uid
    }

    fun observeUserPreferences(userId: String): Flow<UserPreferences?> = flow {
        requireMatchingUserId(userId)
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        UserPreferencesDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )?.toUserPreferences()
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserDocument(userId: String, initialDisplayName: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireMatchingUserId(userId)
            val docRef = db.collection("users").document(uid)
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val safeName = initialDisplayName.trim().take(60)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "preferredRegion" to "United States",
                    "themePreference" to ThemePreference.LIGHT.name,
                    "largeTextEnabled" to false,
                    "bookmarkedArticleIds" to emptyList<String>(),
                    "bookmarkedCenterIds" to emptyList<String>(),
                    "bookmarkedNewsIds" to emptyList<String>(),
                    "completedChecklistIds" to emptyList<String>(),
                    "feedbackSubmittedCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePreferencesFields(
        userId: String,
        fields: Map<String, Any>
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireMatchingUserId(userId)
            val docRef = db.collection("users").document(uid)
            val updateMap = fields.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.update(updateMap).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun resetUserPreferences(userId: String, defaultDisplayName: String): Result<Unit> {
        return updatePreferencesFields(
            userId = userId,
            fields = mapOf(
                "displayName" to defaultDisplayName.trim().take(60),
                "preferredRegion" to "United States",
                "themePreference" to ThemePreference.LIGHT.name,
                "largeTextEnabled" to false,
                "bookmarkedArticleIds" to emptyList<String>(),
                "bookmarkedCenterIds" to emptyList<String>(),
                "bookmarkedNewsIds" to emptyList<String>(),
                "completedChecklistIds" to emptyList<String>(),
                "feedbackSubmittedCount" to 0L
            )
        )
    }

    fun observeChatMessages(userId: String): Flow<List<ChatMessageDoc>> = flow {
        requireMatchingUserId(userId)
        val path = "users/$userId/chatMessages"
        emitAll(
            db.collection("users").document(userId).collection("chatMessages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ChatMessageDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveChatMessage(
        userId: String,
        role: String,
        text: String
    ): Result<Unit> {
        val safeText = text.trim().take(6000)
        if (safeText.isEmpty() || (role != "user" && role != "model")) {
            return Result.failure(IllegalArgumentException("Invalid chat message payload"))
        }
        var path = "users/$userId/chatMessages"
        return try {
            val uid = requireMatchingUserId(userId)
            val docRef = db.collection("users").document(uid)
                .collection("chatMessages").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "role" to role,
                "text" to safeText,
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun clearChatHistory(userId: String): Result<Unit> {
        val path = "users/$userId/chatMessages"
        return try {
            val uid = requireMatchingUserId(userId)
            val docs = db.collection("users").document(uid)
                .collection("chatMessages")
                .get()
                .await()
            if (!docs.isEmpty) {
                val batch = db.batch()
                docs.documents.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
