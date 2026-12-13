package com.example.data

import android.content.Context
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.example.model.CefrLevel
import com.example.model.ChatMessage
import com.example.model.ChatRoom
import com.example.model.Friendship
import com.example.model.LeaderboardEntry
import com.example.model.LessonProgress
import com.example.model.MessageDeliveryStatus
import com.example.model.NativeLanguage
import com.example.model.SpeakingAttempt
import com.example.model.SpeakingFeedback
import com.example.model.SubscriptionPlan
import com.example.model.SupportRequest
import com.example.model.ThemeMode
import com.example.model.UserProfile
import com.example.model.friendPairId
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class LearningRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in before accessing Firestore.")

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        UserProfile::class.java,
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
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeLessonProgress(userId: String): Flow<List<LessonProgress>> = flow {
        val path = "users/$userId/lessonProgress"
        emitAll(
            db.collection("users").document(userId).collection("lessonProgress")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LessonProgress::class.java,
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

    fun observeSpeakingAttempts(userId: String): Flow<List<SpeakingAttempt>> = flow {
        val path = "users/$userId/speakingAttempts"
        emitAll(
            db.collection("users").document(userId).collection("speakingAttempts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(20)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SpeakingAttempt::class.java,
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

    fun observeLeaderboard(userId: String): Flow<List<LeaderboardEntry>> = flow {
        val path = "leaderboard"
        emitAll(
            db.collection("leaderboard")
                .orderBy("xp", Query.Direction.DESCENDING)
                .limit(100)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LeaderboardEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).filter { !it.banned }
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

    fun observeAllUsersForAdmin(): Flow<List<UserProfile>> = flow {
        val path = "users"
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.xp }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeSupportRequests(isAdmin: Boolean, userId: String): Flow<List<SupportRequest>> = flow {
        val path = "supportRequests"
        val query = if (isAdmin) {
            db.collection("supportRequests")
        } else {
            db.collection("supportRequests").whereEqualTo("userId", userId)
        }
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SupportRequest::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeFriendships(userId: String): Flow<List<Friendship>> = flow {
        val path = "friendships"
        emitAll(
            db.collection("friendships")
                .whereArrayContains("memberUids", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Friendship::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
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

    fun observeChatRooms(userId: String): Flow<List<ChatRoom>> = flow {
        val path = "chats"
        emitAll(
            db.collection("chats")
                .whereArrayContains("memberUids", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ChatRoom::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.lastMessageAt?.toDate()?.time ?: 0L }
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

    fun observeChatMessages(pairId: String, userId: String): Flow<List<ChatMessage>> = flow {
        val path = "chats/$pairId/messages"
        emitAll(
            db.collection("chats").document(pairId).collection("messages")
                .whereArrayContains("memberUids", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ChatMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt?.toDate()?.time ?: Long.MAX_VALUE }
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

    suspend fun ensureProfileInitialized(
        displayName: String,
        userEmail: String?,
        preferredLanguage: NativeLanguage,
        preferredTheme: ThemeMode
    ): Result<UserProfile> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            val snapshot = userRef.get().await()
            val authName = auth.currentUser?.displayName?.trim().orEmpty()
            val cleanName = (if (authName.isNotBlank()) authName else displayName)
                .trim()
                .take(60)
                .ifBlank { "Learner" }
            val cleanEmail = (auth.currentUser?.email ?: userEmail).orEmpty().trim().take(160)

            if (snapshot.exists()) {
                val existing = snapshot.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: UserProfile(userId = uid, email = cleanEmail, displayName = cleanName)

                val updates = mutableMapOf<String, Any>()
                if (cleanEmail.isNotBlank() && existing.email != cleanEmail && !existing.banned) {
                    updates["email"] = cleanEmail
                }
                if (cleanName != "Learner" && existing.displayName == "Learner" && !existing.banned) {
                    updates["displayName"] = cleanName
                }
                if (updates.isNotEmpty()) {
                    updates["updatedAt"] = FieldValue.serverTimestamp()
                    runCatching { userRef.update(updates).await() }
                }
                val resolvedProfile = existing.copy(
                    email = existing.email.ifBlank { cleanEmail },
                    displayName = if (existing.displayName == "Learner") cleanName else existing.displayName
                )
                if (!resolvedProfile.banned) {
                    syncLeaderboardEntry(uid, resolvedProfile, online = true)
                }
                Result.success(resolvedProfile)
            } else {
                val newProfile = UserProfile(
                    userId = uid,
                    email = cleanEmail,
                    displayName = cleanName,
                    nativeLanguage = preferredLanguage.code,
                    currentLevel = CefrLevel.A1.code,
                    placementCompleted = false,
                    xp = 0L,
                    streakDays = 0L,
                    lastPracticeDay = null,
                    weeklyDaysMask = 0L,
                    themeMode = preferredTheme.code,
                    plan = SubscriptionPlan.BASIC.code,
                    banned = false
                )
                userRef.set(newProfile.toCreateMap()).await()
                syncLeaderboardEntry(uid, newProfile, online = true)
                Result.success(newProfile)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSetUserPlan(targetUserId: String, plan: SubscriptionPlan): Result<Unit> {
        var path = "users/$targetUserId"
        return try {
            requireUserId()
            val userRef = db.collection("users").document(targetUserId)
            path = userRef.path
            userRef.update(
                mapOf(
                    "plan" to plan.code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val lbRef = db.collection("leaderboard").document(targetUserId)
            if (lbRef.get().await().exists()) {
                lbRef.update(
                    mapOf(
                        "plan" to plan.code,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSetUserBanned(targetUserId: String, banned: Boolean): Result<Unit> {
        var path = "users/$targetUserId"
        return try {
            val adminUid = requireUserId()
            require(targetUserId != adminUid) { "Admin cannot ban own account." }
            val userRef = db.collection("users").document(targetUserId)
            path = userRef.path
            userRef.update(
                mapOf(
                    "banned" to banned,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val lbRef = db.collection("leaderboard").document(targetUserId)
            if (lbRef.get().await().exists()) {
                lbRef.update(
                    mapOf(
                        "banned" to banned,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitProUpgradeRequest(
        userEmail: String,
        displayName: String,
        note: String
    ): Result<Unit> {
        var path = "supportRequests/unknown"
        return try {
            val uid = requireUserId()
            val reqRef = db.collection("supportRequests").document(uid)
            path = reqRef.path
            val existing = reqRef.get().await()
            if (existing.exists()) {
                reqRef.delete().await()
            }
            reqRef.set(
                mapOf(
                    "userId" to uid,
                    "userEmail" to userEmail.trim().take(160),
                    "displayName" to displayName.trim().take(60).ifBlank { "Learner" },
                    "requestedPlan" to SubscriptionPlan.PRO.code,
                    "note" to note.trim().take(500),
                    "status" to "pending",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminResolveSupportRequest(
        requestId: String,
        targetUserId: String,
        approvePro: Boolean
    ): Result<Unit> {
        var path = "supportRequests/$requestId"
        return try {
            requireUserId()
            if (approvePro) {
                adminSetUserPlan(targetUserId, SubscriptionPlan.PRO).getOrThrow()
            }
            val reqRef = db.collection("supportRequests").document(requestId)
            path = reqRef.path
            reqRef.update(
                mapOf(
                    "status" to if (approvePro) "approved" else "rejected",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfilePhoto(photoBase64: String): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            val cleanPhoto = photoBase64.trim()
            require(cleanPhoto.isNotEmpty() && cleanPhoto.length <= 95_000) {
                "Selected image is too large."
            }
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            userRef.update(
                mapOf(
                    "photoBase64" to cleanPhoto,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val lbRef = db.collection("leaderboard").document(uid)
            if (lbRef.get().await().exists()) {
                lbRef.update(
                    mapOf(
                        "photoBase64" to cleanPhoto,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateOnlinePresence(online: Boolean): Result<Unit> {
        var path = "leaderboard/unknown"
        return try {
            val uid = auth.currentUser?.uid ?: return Result.success(Unit)
            val lbRef = db.collection("leaderboard").document(uid)
            path = lbRef.path
            if (lbRef.get().await().exists()) {
                lbRef.update(
                    mapOf(
                        "online" to online,
                        "lastSeenAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            if (online) {
                markIncomingMessagesDelivered(uid)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private suspend fun markIncomingMessagesDelivered(uid: String) {
        try {
            val roomsSnap = db.collection("chats")
                .whereArrayContains("memberUids", uid)
                .get()
                .await()
            for (roomDoc in roomsSnap.documents) {
                val room = roomDoc.toObject(
                    ChatRoom::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: continue
                if (room.lastSenderId != uid && room.lastMessageStatus == MessageDeliveryStatus.SENT.code) {
                    val msgsSnap = db.collection("chats").document(room.pairId).collection("messages")
                        .whereArrayContains("memberUids", uid)
                        .get()
                        .await()
                    val batch = db.batch()
                    var updates = 0
                    for (msgDoc in msgsSnap.documents) {
                        val msg = msgDoc.toObject(ChatMessage::class.java) ?: continue
                        if (msg.recipientId == uid && msg.status == MessageDeliveryStatus.SENT.code) {
                            batch.update(
                                msgDoc.reference,
                                mapOf(
                                    "status" to MessageDeliveryStatus.DELIVERED.code,
                                    "deliveredAt" to FieldValue.serverTimestamp()
                                )
                            )
                            updates++
                        }
                    }
                    batch.update(
                        roomDoc.reference,
                        mapOf(
                            "lastMessageStatus" to MessageDeliveryStatus.DELIVERED.code,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    if (updates > 0 || room.lastMessageStatus == MessageDeliveryStatus.SENT.code) {
                        batch.commit().await()
                    }
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Best-effort delivery sync
        }
    }

    suspend fun sendFriendRequest(targetUserId: String): Result<Unit> {
        var path = "friendships/unknown"
        return try {
            val uid = requireUserId()
            require(targetUserId.isNotBlank() && targetUserId != uid) { "Invalid friend target." }
            val pairId = friendPairId(uid, targetUserId)
            val docRef = db.collection("friendships").document(pairId)
            path = docRef.path
            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                return Result.success(Unit)
            }
            val members = listOf(uid, targetUserId).sorted()
            docRef.set(
                mapOf(
                    "pairId" to pairId,
                    "memberUids" to members,
                    "requesterId" to uid,
                    "recipientId" to targetUserId,
                    "status" to "pending",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun acceptFriendRequest(pairId: String): Result<Unit> {
        var path = "friendships/$pairId"
        return try {
            requireUserId()
            val docRef = db.collection("friendships").document(pairId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "status" to "accepted",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun rejectOrRemoveFriend(pairId: String): Result<Unit> {
        var path = "friendships/$pairId"
        return try {
            requireUserId()
            val docRef = db.collection("friendships").document(pairId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun sendMessage(
        friendUserId: String,
        friendOnline: Boolean,
        text: String
    ): Result<Unit> {
        var path = "chats/unknown"
        return try {
            val uid = requireUserId()
            val cleanText = text.trim().take(1000)
            require(cleanText.isNotBlank()) { "Message cannot be empty." }
            val pairId = friendPairId(uid, friendUserId)

            val friendSnap = db.collection("friendships").document(pairId).get().await()
            val friendship = friendSnap.toObject(Friendship::class.java)
            require(friendship != null && friendship.isAccepted()) {
                "Chat is only allowed after friend request is accepted."
            }

            val members = listOf(uid, friendUserId).sorted()
            val status = if (friendOnline) {
                MessageDeliveryStatus.DELIVERED.code
            } else {
                MessageDeliveryStatus.SENT.code
            }

            val roomRef = db.collection("chats").document(pairId)
            path = roomRef.path
            val roomSnap = roomRef.get().await()
            val msgRef = roomRef.collection("messages").document()

            val msgMap = mutableMapOf<String, Any?>(
                "pairId" to pairId,
                "memberUids" to members,
                "senderId" to uid,
                "recipientId" to friendUserId,
                "text" to cleanText,
                "status" to status,
                "createdAt" to FieldValue.serverTimestamp(),
                "deliveredAt" to if (friendOnline) FieldValue.serverTimestamp() else null
            ).filterValues { it != null }

            val batch = db.batch()
            batch.set(msgRef, msgMap)

            if (roomSnap.exists()) {
                val existingRoom = roomSnap.toObject(ChatRoom::class.java)
                val nextUnread = if (existingRoom?.unreadForUid == friendUserId) {
                    (existingRoom.unreadCount + 1L).coerceAtMost(100_000L)
                } else {
                    1L
                }
                batch.update(
                    roomRef,
                    mapOf(
                        "lastMessageText" to cleanText,
                        "lastSenderId" to uid,
                        "lastMessageStatus" to status,
                        "unreadForUid" to friendUserId,
                        "unreadCount" to nextUnread,
                        "lastMessageAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                batch.set(
                    roomRef,
                    mapOf(
                        "pairId" to pairId,
                        "memberUids" to members,
                        "lastMessageText" to cleanText,
                        "lastSenderId" to uid,
                        "lastMessageStatus" to status,
                        "unreadForUid" to friendUserId,
                        "unreadCount" to 1L,
                        "lastMessageAt" to FieldValue.serverTimestamp(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun markChatSeen(pairId: String): Result<Unit> {
        var path = "chats/$pairId"
        return try {
            val uid = requireUserId()
            val roomRef = db.collection("chats").document(pairId)
            path = roomRef.path
            val roomSnap = roomRef.get().await()
            if (!roomSnap.exists()) return Result.success(Unit)

            val msgsSnap = roomRef.collection("messages")
                .whereArrayContains("memberUids", uid)
                .get()
                .await()

            val batch = db.batch()
            var hasChanges = false

            for (doc in msgsSnap.documents) {
                val msg = doc.toObject(ChatMessage::class.java) ?: continue
                if (msg.recipientId == uid && msg.status != MessageDeliveryStatus.SEEN.code) {
                    val updates = mutableMapOf<String, Any>(
                        "status" to MessageDeliveryStatus.SEEN.code,
                        "seenAt" to FieldValue.serverTimestamp()
                    )
                    if (msg.deliveredAt == null) {
                        updates["deliveredAt"] = FieldValue.serverTimestamp()
                    }
                    batch.update(doc.reference, updates)
                    hasChanges = true
                }
            }

            val room = roomSnap.toObject(
                ChatRoom::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
            if (room != null && room.lastSenderId != uid &&
                (room.lastMessageStatus != MessageDeliveryStatus.SEEN.code || (room.unreadForUid == uid && room.unreadCount > 0L))
            ) {
                batch.update(
                    roomRef,
                    mapOf(
                        "lastMessageStatus" to MessageDeliveryStatus.SEEN.code,
                        "unreadForUid" to uid,
                        "unreadCount" to 0L,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                hasChanges = true
            }

            if (hasChanges) {
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePreferences(
        language: NativeLanguage? = null,
        themeMode: ThemeMode? = null
    ): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (language != null) updates["nativeLanguage"] = language.code
            if (themeMode != null) updates["themeMode"] = themeMode.code
            userRef.update(updates).await()

            if (language != null) {
                val lbRef = db.collection("leaderboard").document(uid)
                if (lbRef.get().await().exists()) {
                    lbRef.update(
                        mapOf(
                            "nativeLanguage" to language.code,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun savePlacementResult(
        level: CefrLevel,
        bonusXp: Int
    ): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            val snap = userRef.get().await()
            val existingProfile = snap.toObject(
                UserProfile::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: throw IllegalStateException("Profile not found")

            val streakUpdate = computeStreakUpdate(
                existingProfile.lastPracticeDay,
                existingProfile.streakDays,
                existingProfile.weeklyDaysMask
            )
            val newXp = (existingProfile.xp + bonusXp).coerceIn(0L, 1_000_000L)

            userRef.update(
                mapOf(
                    "currentLevel" to level.code,
                    "placementCompleted" to true,
                    "xp" to newXp,
                    "streakDays" to streakUpdate.newStreak,
                    "lastPracticeDay" to streakUpdate.todayKey,
                    "weeklyDaysMask" to streakUpdate.newWeeklyMask,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            syncLeaderboardEntry(
                uid,
                existingProfile.copy(
                    currentLevel = level.code,
                    xp = newXp,
                    streakDays = streakUpdate.newStreak
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun completeLesson(
        lessonId: String,
        unitId: String,
        level: CefrLevel,
        scorePercent: Int,
        xpEarned: Int
    ): Result<Long> {
        var path = "users/unknown/lessonProgress/$lessonId"
        return try {
            val uid = requireUserId()
            require(lessonId.isNotBlank()) { "lessonId cannot be blank" }
            val safeScore = scorePercent.coerceIn(0, 100)
            val stars = when {
                safeScore >= 90 -> 3L
                safeScore >= 65 -> 2L
                safeScore >= 40 -> 1L
                else -> 1L
            }

            val progressRef = db.collection("users").document(uid)
                .collection("lessonProgress").document(lessonId)
            path = progressRef.path
            val existingProgress = progressRef.get().await()

            if (existingProgress.exists()) {
                val prevStars = existingProgress.getLong("stars") ?: 0L
                val prevBest = existingProgress.getLong("bestScore") ?: 0L
                val prevXp = existingProgress.getLong("xpEarned") ?: 0L
                val prevCount = existingProgress.getLong("completedCount") ?: 0L
                progressRef.update(
                    mapOf(
                        "stars" to maxOf(prevStars, stars).coerceIn(0L, 3L),
                        "bestScore" to maxOf(prevBest, safeScore.toLong()).coerceIn(0L, 100L),
                        "xpEarned" to (prevXp + xpEarned).coerceIn(0L, 100_000L),
                        "completedCount" to (prevCount + 1L).coerceIn(0L, 10_000L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                progressRef.set(
                    mapOf(
                        "lessonId" to lessonId,
                        "unitId" to unitId,
                        "level" to level.code,
                        "stars" to stars,
                        "bestScore" to safeScore.toLong(),
                        "xpEarned" to xpEarned.toLong().coerceIn(0L, 100_000L),
                        "completedCount" to 1L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val streakDays = awardXpAndStreak(uid, xpEarned)
            Result.success(streakDays)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveSpeakingAttempt(
        promptText: String,
        feedback: SpeakingFeedback,
        language: NativeLanguage
    ): Result<Unit> {
        var path = "users/unknown/speakingAttempts"
        return try {
            val uid = requireUserId()
            val attemptRef = db.collection("users").document(uid)
                .collection("speakingAttempts").document()
            path = attemptRef.path
            val cleanPrompt = promptText.trim().take(240).ifBlank { "English phrase" }
            val cleanAdvice = feedback.advice.trim().take(600).ifBlank { "Keep practicing!" }
            val cleanSounds = feedback.mispronouncedSounds.take(12)

            attemptRef.set(
                mapOf(
                    "promptText" to cleanPrompt,
                    "score" to feedback.score.coerceIn(0, 100).toLong(),
                    "mispronouncedSounds" to cleanSounds,
                    "advice" to cleanAdvice,
                    "language" to language.code,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val bonusXp = if (feedback.score >= 70) 15 else 8
            awardXpAndStreak(uid, bonusXp)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    private suspend fun awardXpAndStreak(uid: String, xpToAdd: Int): Long {
        val userRef = db.collection("users").document(uid)
        val snap = userRef.get().await()
        val profile = snap.toObject(
            UserProfile::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
        ) ?: return 0L

        val streakUpdate = computeStreakUpdate(
            profile.lastPracticeDay,
            profile.streakDays,
            profile.weeklyDaysMask
        )
        val newXp = (profile.xp + xpToAdd).coerceIn(0L, 1_000_000L)

        userRef.update(
            mapOf(
                "xp" to newXp,
                "streakDays" to streakUpdate.newStreak,
                "lastPracticeDay" to streakUpdate.todayKey,
                "weeklyDaysMask" to streakUpdate.newWeeklyMask,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()

        syncLeaderboardEntry(
            uid,
            profile.copy(
                xp = newXp,
                streakDays = streakUpdate.newStreak
            )
        )
        return streakUpdate.newStreak
    }

    private suspend fun syncLeaderboardEntry(
        uid: String,
        profile: UserProfile,
        online: Boolean? = null
    ) {
        val lbRef = db.collection("leaderboard").document(uid)
        val existing = lbRef.get().await()
        val safeName = profile.displayName.trim().take(60).ifBlank { "Learner" }
        val photo = profile.photoBase64?.take(95_000)?.takeIf { it.isNotBlank() }
        if (existing.exists()) {
            val updates = mutableMapOf<String, Any>(
                "displayName" to safeName,
                "nativeLanguage" to profile.languageEnum().code,
                "currentLevel" to profile.levelEnum().code,
                "xp" to profile.xp.coerceIn(0L, 1_000_000L),
                "streakDays" to profile.streakDays.coerceIn(0L, 10_000L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (photo != null) updates["photoBase64"] = photo
            if (online != null) {
                updates["online"] = online
                updates["lastSeenAt"] = FieldValue.serverTimestamp()
            }
            lbRef.update(updates).await()
        } else {
            val data = mutableMapOf<String, Any?>(
                "userId" to uid,
                "displayName" to safeName,
                "nativeLanguage" to profile.languageEnum().code,
                "currentLevel" to profile.levelEnum().code,
                "xp" to profile.xp.coerceIn(0L, 1_000_000L),
                "streakDays" to profile.streakDays.coerceIn(0L, 10_000L),
                "photoBase64" to photo,
                "online" to (online ?: true),
                "lastSeenAt" to FieldValue.serverTimestamp(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            lbRef.set(data).await()
        }
    }

    private data class StreakCalculation(
        val todayKey: String,
        val newStreak: Long,
        val newWeeklyMask: Long
    )

    private fun computeStreakUpdate(
        lastDay: String?,
        currentStreak: Long,
        currentMask: Long
    ): StreakCalculation {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val nowCal = Calendar.getInstance()
        val todayKey = fmt.format(nowCal.time)

        val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        val yesterdayKey = fmt.format(yesterdayCal.time)

        val dayOfWeekBit = when (nowCal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 1 shl 0
            Calendar.TUESDAY -> 1 shl 1
            Calendar.WEDNESDAY -> 1 shl 2
            Calendar.THURSDAY -> 1 shl 3
            Calendar.FRIDAY -> 1 shl 4
            Calendar.SATURDAY -> 1 shl 5
            else -> 1 shl 6
        }.toLong()

        val newStreak = when (lastDay) {
            todayKey -> maxOf(1L, currentStreak)
            yesterdayKey -> (currentStreak + 1L).coerceAtMost(10_000L)
            else -> 1L
        }
        val newMask = (currentMask or dayOfWeekBit).coerceIn(0L, 127L)
        return StreakCalculation(todayKey, newStreak, newMask)
    }
}

