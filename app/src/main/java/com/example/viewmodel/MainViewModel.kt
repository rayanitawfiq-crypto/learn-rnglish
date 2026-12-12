package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ChatTranslatorService
import com.example.data.GeminiAudioCoach
import com.example.data.LearningRepository
import com.example.data.PreferencesRepository
import com.example.data.VipTutorCoach
import com.example.model.CefrLevel
import com.example.model.ChatMessage
import com.example.model.ChatRoom
import com.example.model.Friendship
import com.example.model.LeaderboardEntry
import com.example.model.LessonProgress
import com.example.model.NativeLanguage
import com.example.model.SpeakingAttempt
import com.example.model.SpeakingFeedback
import com.example.model.SubscriptionPlan
import com.example.model.SupportRequest
import com.example.model.ThemeMode
import com.example.model.TranslationTarget
import com.example.model.UserProfile
import com.example.model.VipAccessPolicy
import com.example.model.VipChatMessage
import com.example.model.VipTutorReply
import com.example.model.friendPairId
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface SpeakingAnalysisState {
    data object Idle : SpeakingAnalysisState
    data object Analyzing : SpeakingAnalysisState
    data class Success(val promptText: String, val feedback: SpeakingFeedback) : SpeakingAnalysisState
    data class Error(val message: String) : SpeakingAnalysisState
}

sealed interface VipTutorUiState {
    data object Idle : VipTutorUiState
    data object Thinking : VipTutorUiState
    data class Error(val message: String) : VipTutorUiState
}

sealed interface MessageTranslationState {
    data object Loading : MessageTranslationState
    data class Success(val target: TranslationTarget, val text: String) : MessageTranslationState
    data class Error(val message: String) : MessageTranslationState
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val repository: LearningRepository,
    private val preferencesRepository: PreferencesRepository,
    private val audioCoach: GeminiAudioCoach,
    private val currentUserId: String,
    private val currentUserEmail: String?,
    private val initialDisplayName: String,
    private val vipTutorCoach: VipTutorCoach = VipTutorCoach(),
    private val chatTranslator: ChatTranslatorService = ChatTranslatorService()
) : ViewModel() {
    private val isAdminUser: Boolean = VipAccessPolicy.isAdmin(currentUserEmail)

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeUserProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing profile", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val lessonProgressState: StateFlow<UiState<Map<String, LessonProgress>>> =
        repository.observeLessonProgress(currentUserId)
            .map<List<LessonProgress>, UiState<Map<String, LessonProgress>>> { list ->
                UiState.Success(list.associateBy { it.lessonId })
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing lesson progress", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load lesson progress"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val speakingHistoryState: StateFlow<UiState<List<SpeakingAttempt>>> =
        repository.observeSpeakingAttempts(currentUserId)
            .map<List<SpeakingAttempt>, UiState<List<SpeakingAttempt>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing speaking history", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load speaking history"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> =
        repository.observeLeaderboard(currentUserId)
            .map<List<LeaderboardEntry>, UiState<List<LeaderboardEntry>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing leaderboard", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load leaderboard"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val friendshipsState: StateFlow<UiState<List<Friendship>>> =
        repository.observeFriendships(currentUserId)
            .map<List<Friendship>, UiState<List<Friendship>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing friendships", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load friends"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val chatRoomsState: StateFlow<UiState<List<ChatRoom>>> =
        repository.observeChatRooms(currentUserId)
            .map<List<ChatRoom>, UiState<List<ChatRoom>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing chat rooms", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load chats"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    private val _activeChatPeerId = MutableStateFlow<String?>(null)
    val activeChatPeerId: StateFlow<String?> = _activeChatPeerId.asStateFlow()

    val activeChatMessagesState: StateFlow<UiState<List<ChatMessage>>> = _activeChatPeerId
        .flatMapLatest { peerId ->
            if (peerId.isNullOrBlank()) {
                flowOf(UiState.Success(emptyList()))
            } else {
                val pairId = friendPairId(currentUserId, peerId)
                repository.observeChatMessages(pairId, currentUserId)
                    .map<List<ChatMessage>, UiState<List<ChatMessage>>> { UiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val rootError = firestoreError ?: error
                        Log.w(TAG, "Error observing chat messages", rootError)
                        emit(UiState.Error(rootError.message ?: "Failed to load messages"))
                    }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Success(emptyList())
        )

    private val _messageTranslations = MutableStateFlow<Map<String, MessageTranslationState>>(emptyMap())
    val messageTranslations: StateFlow<Map<String, MessageTranslationState>> = _messageTranslations.asStateFlow()

    val vipRemainingSeconds: StateFlow<Int> = preferencesRepository
        .observeVipTutorUsedSecondsToday(currentUserId)
        .map { used -> (VipAccessPolicy.DAILY_LIMIT_SECONDS - used).coerceAtLeast(0) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = VipAccessPolicy.DAILY_LIMIT_SECONDS
        )

    private val _speakingAnalysis = MutableStateFlow<SpeakingAnalysisState>(SpeakingAnalysisState.Idle)
    val speakingAnalysis: StateFlow<SpeakingAnalysisState> = _speakingAnalysis.asStateFlow()

    private val _vipTutorState = MutableStateFlow<VipTutorUiState>(VipTutorUiState.Idle)
    val vipTutorState: StateFlow<VipTutorUiState> = _vipTutorState.asStateFlow()

    private val _vipChatMessages = MutableStateFlow<List<VipChatMessage>>(emptyList())
    val vipChatMessages: StateFlow<List<VipChatMessage>> = _vipChatMessages.asStateFlow()

    private val _latestVipReply = MutableStateFlow<VipTutorReply?>(null)
    val latestVipReply: StateFlow<VipTutorReply?> = _latestVipReply.asStateFlow()

    val allUsersAdminState: StateFlow<UiState<List<UserProfile>>> = if (!isAdminUser) {
        MutableStateFlow<UiState<List<UserProfile>>>(UiState.Success(emptyList())).asStateFlow()
    } else {
        repository.observeAllUsersForAdmin()
            .map<List<UserProfile>, UiState<List<UserProfile>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing admin user directory", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load users"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )
    }

    val supportRequestsState: StateFlow<UiState<List<SupportRequest>>> =
        repository.observeSupportRequests(isAdmin = isAdminUser, userId = currentUserId)
            .map<List<SupportRequest>, UiState<List<SupportRequest>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing support requests", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load support requests"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    private val _upgradeRequestNotice = MutableStateFlow<String?>(null)
    val upgradeRequestNotice: StateFlow<String?> = _upgradeRequestNotice.asStateFlow()

    private val _actionError = MutableStateFlow<String?>(null)
    val actionError: StateFlow<String?> = _actionError.asStateFlow()

    init {
        viewModelScope.launch {
            val prefLang = preferencesRepository.selectedLanguage.first()
            val prefTheme = preferencesRepository.selectedTheme.first()
            val result = repository.ensureProfileInitialized(
                displayName = initialDisplayName,
                userEmail = currentUserEmail,
                preferredLanguage = prefLang,
                preferredTheme = prefTheme
            )
            result.onFailure { e ->
                _actionError.value = e.localizedMessage ?: "Failed to initialize profile"
            }
        }
    }

    fun clearActionError() {
        _actionError.value = null
    }

    fun clearUpgradeRequestNotice() {
        _upgradeRequestNotice.value = null
    }

    fun setAdminUserPlan(targetUserId: String, plan: SubscriptionPlan) {
        if (!isAdminUser) return
        viewModelScope.launch {
            repository.adminSetUserPlan(targetUserId, plan)
                .onFailure { e -> _actionError.value = e.localizedMessage }
        }
    }

    fun setAdminUserBanned(targetUserId: String, banned: Boolean) {
        if (!isAdminUser) return
        viewModelScope.launch {
            repository.adminSetUserBanned(targetUserId, banned)
                .onFailure { e -> _actionError.value = e.localizedMessage }
        }
    }

    fun resolveSupportRequest(requestId: String, targetUserId: String, approvePro: Boolean) {
        if (!isAdminUser) return
        viewModelScope.launch {
            repository.adminResolveSupportRequest(requestId, targetUserId, approvePro)
                .onFailure { e -> _actionError.value = e.localizedMessage }
        }
    }

    fun submitProUpgradeRequest(displayName: String, note: String, successMessage: String) {
        viewModelScope.launch {
            repository.submitProUpgradeRequest(
                userEmail = currentUserEmail.orEmpty(),
                displayName = displayName,
                note = note
            )
                .onSuccess { _upgradeRequestNotice.value = successMessage }
                .onFailure { e -> _actionError.value = e.localizedMessage }
        }
    }

    fun resetSpeakingAnalysis() {
        _speakingAnalysis.value = SpeakingAnalysisState.Idle
    }

    fun clearVipError() {
        if (_vipTutorState.value is VipTutorUiState.Error) {
            _vipTutorState.value = VipTutorUiState.Idle
        }
    }

    fun updatePresence(online: Boolean) {
        viewModelScope.launch {
            repository.updateOnlinePresence(online)
        }
    }

    fun updateProfilePhoto(photoBase64: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.updateProfilePhoto(photoBase64)
                .onSuccess { onSuccess() }
                .onFailure { e -> _actionError.value = e.localizedMessage }
        }
    }

    fun sendFriendRequest(targetUserId: String) {
        viewModelScope.launch {
            repository.sendFriendRequest(targetUserId)
                .onFailure { e -> _actionError.value = e.localizedMessage }
        }
    }

    fun acceptFriendRequest(pairId: String) {
        viewModelScope.launch {
            repository.acceptFriendRequest(pairId)
                .onFailure { e -> _actionError.value = e.localizedMessage }
        }
    }

    fun rejectOrRemoveFriend(pairId: String) {
        viewModelScope.launch {
            repository.rejectOrRemoveFriend(pairId)
                .onFailure { e -> _actionError.value = e.localizedMessage }
        }
    }

    fun openChatWith(peerUserId: String?) {
        _activeChatPeerId.value = peerUserId
        if (!peerUserId.isNullOrBlank()) {
            markActiveChatSeen(peerUserId)
        }
    }

    fun markActiveChatSeen(peerUserId: String) {
        viewModelScope.launch {
            val pairId = friendPairId(currentUserId, peerUserId)
            repository.markChatSeen(pairId)
        }
    }

    fun sendChatMessage(friendUserId: String, friendOnline: Boolean, text: String, onSent: () -> Unit = {}) {
        viewModelScope.launch {
            repository.sendMessage(friendUserId, friendOnline, text)
                .onSuccess { onSent() }
                .onFailure { e -> _actionError.value = e.localizedMessage }
        }
    }

    fun translateChatMessage(
        messageId: String,
        messageText: String,
        target: TranslationTarget,
        uiLanguage: NativeLanguage
    ) {
        viewModelScope.launch {
            _messageTranslations.value = _messageTranslations.value + (messageId to MessageTranslationState.Loading)
            try {
                val translated = chatTranslator.translateMessage(
                    text = messageText,
                    target = target,
                    userKurdishDialect = uiLanguage
                )
                _messageTranslations.value = _messageTranslations.value + (
                    messageId to MessageTranslationState.Success(target, translated)
                )
            } catch (e: TimeoutCancellationException) {
                _messageTranslations.value = _messageTranslations.value + (
                    messageId to MessageTranslationState.Error("Translation timed out.")
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _messageTranslations.value = _messageTranslations.value + (
                    messageId to MessageTranslationState.Error(e.localizedMessage ?: "Translation failed.")
                )
            }
        }
    }

    fun clearMessageTranslation(messageId: String) {
        _messageTranslations.value = _messageTranslations.value - messageId
    }

    fun consumeVipSessionSecond(deltaSeconds: Int = 1) {
        viewModelScope.launch {
            preferencesRepository.addVipTutorUsedSeconds(
                userId = currentUserId,
                deltaSeconds = deltaSeconds,
                maxDailySeconds = VipAccessPolicy.DAILY_LIMIT_SECONDS
            )
        }
    }

    fun interactWithVipTutor(
        audioWavBytes: ByteArray?,
        userText: String?,
        language: NativeLanguage,
        onTutorSpokenText: (String) -> Unit
    ) {
        if (vipRemainingSeconds.value <= 0) return
        viewModelScope.launch {
            _vipTutorState.value = VipTutorUiState.Thinking
            val snapshotHistory = _vipChatMessages.value
            val provisionalText = userText?.trim()?.takeIf { it.isNotBlank() }

            if (provisionalText != null) {
                _vipChatMessages.value = _vipChatMessages.value + VipChatMessage(
                    id = "u_${System.currentTimeMillis()}",
                    isUser = true,
                    userText = provisionalText
                )
            }

            try {
                val reply = vipTutorCoach.interactWithTeacher(
                    audioWavBytes = audioWavBytes,
                    userText = userText,
                    recentHistory = snapshotHistory,
                    language = language
                )
                val updatedList = _vipChatMessages.value.toMutableList()
                if (provisionalText == null && reply.heardTranscript.isNotBlank()) {
                    updatedList += VipChatMessage(
                        id = "u_${System.currentTimeMillis()}",
                        isUser = true,
                        userText = reply.heardTranscript
                    )
                }
                updatedList += VipChatMessage(
                    id = "ai_${System.currentTimeMillis() + 1}",
                    isUser = false,
                    reply = reply
                )
                _vipChatMessages.value = updatedList
                _latestVipReply.value = reply
                _vipTutorState.value = VipTutorUiState.Idle

                val speechScript = buildString {
                    if (reply.hasMistake && reply.correctedEnglish.isNotBlank()) {
                        append(reply.correctedEnglish)
                        append(". ")
                    }
                    append(reply.teacherReplyEnglish)
                }.trim()
                if (speechScript.isNotBlank()) {
                    onTutorSpokenText(speechScript)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "VIP tutor timed out", e)
                _vipTutorState.value = VipTutorUiState.Error(
                    "Connection timed out. Please try a shorter sentence."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "VIP tutor failed", e)
                _vipTutorState.value = VipTutorUiState.Error(
                    e.localizedMessage ?: "Failed to reach AI teacher."
                )
            }
        }
    }

    fun updateLanguage(language: NativeLanguage) {
        viewModelScope.launch {
            preferencesRepository.setLanguage(language)
            repository.updatePreferences(language = language).onFailure { e ->
                _actionError.value = e.localizedMessage
            }
        }
    }

    fun updateTheme(themeMode: ThemeMode) {
        viewModelScope.launch {
            preferencesRepository.setTheme(themeMode)
            repository.updatePreferences(themeMode = themeMode).onFailure { e ->
                _actionError.value = e.localizedMessage
            }
        }
    }

    fun savePlacementResult(level: CefrLevel, bonusXp: Int, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.savePlacementResult(level, bonusXp)
                .onSuccess { onDone() }
                .onFailure { e -> _actionError.value = e.localizedMessage }
        }
    }

    fun completeLesson(
        lessonId: String,
        unitId: String,
        level: CefrLevel,
        scorePercent: Int,
        xpEarned: Int,
        onDone: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.completeLesson(lessonId, unitId, level, scorePercent, xpEarned)
                .onSuccess { streak -> onDone(streak) }
                .onFailure { e -> _actionError.value = e.localizedMessage }
        }
    }

    fun evaluateSpeech(
        targetPhrase: String,
        audioWavBytes: ByteArray,
        language: NativeLanguage
    ) {
        viewModelScope.launch {
            _speakingAnalysis.value = SpeakingAnalysisState.Analyzing
            try {
                val feedback = audioCoach.evaluatePronunciation(
                    targetPhrase = targetPhrase,
                    audioWavBytes = audioWavBytes,
                    language = language
                )
                _speakingAnalysis.value = SpeakingAnalysisState.Success(targetPhrase, feedback)
                repository.saveSpeakingAttempt(targetPhrase, feedback, language)
                    .onFailure { e ->
                        Log.w(TAG, "Failed saving speaking attempt", e)
                    }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Speaking analysis timed out", e)
                _speakingAnalysis.value = SpeakingAnalysisState.Error(
                    "Audio analysis timed out. Please try a shorter recording."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Speaking analysis failed", e)
                _speakingAnalysis.value = SpeakingAnalysisState.Error(
                    e.localizedMessage ?: "Failed to analyze pronunciation."
                )
            }
        }
    }

    private companion object {
        const val TAG = "MainViewModel"
    }
}


