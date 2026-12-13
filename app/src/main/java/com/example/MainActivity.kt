package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.audio.HapticsAndSoundManager
import com.example.audio.LocalHaptics
import com.example.audio.SpeechAudioManager
import com.example.data.CurriculumData
import com.example.data.GeminiAudioCoach
import com.example.data.LearningRepository
import com.example.data.PreferencesRepository
import com.example.data.Translations
import com.example.firebase.configureAppCheck
import com.example.model.DailyGoalPace
import com.example.model.NativeLanguage
import com.example.model.ThemeMode
import com.example.model.UserProfile
import com.example.model.VipAccessPolicy
import com.example.model.friendPairId
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.credentials.CredentialManager
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutUser
import com.example.ui.components.EnglishText
import com.example.ui.components.TactileButton
import com.example.ui.components.TopLearningHeader
import com.example.ui.components.VividBottomNavIcon
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AnimatedSplashScreen
import com.example.ui.screens.ChatRoomScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.LearningPathScreen
import com.example.ui.screens.LessonPlayerScreen
import com.example.ui.screens.PhonicsScreen
import com.example.ui.screens.PlacementTestScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SpeakingPracticeScreen
import com.example.ui.screens.StreakCelebrationScreen
import com.example.ui.screens.VipTutorScreen
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedShadow
import com.example.ui.theme.FluentPathTheme
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch

private enum class HomeTab {
    PATH,
    SOUNDS,
    SPEAKING,
    VIP_TUTOR,
    LEADERBOARD,
    PROFILE,
    ADMIN
}

private sealed interface ActiveOverlay {
    data object None : ActiveOverlay
    data object Placement : ActiveOverlay
    data class Lesson(val lessonId: String) : ActiveOverlay
    data class StreakCelebration(val streakDays: Long) : ActiveOverlay
    data class Chat(val peerUserId: String) : ActiveOverlay
}

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

class MainActivity : ComponentActivity() {

    private lateinit var audioManager: SpeechAudioManager
    private lateinit var hapticsManager: HapticsAndSoundManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Configure App Check with launch intent before Compose UI or ViewModels.
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        audioManager = SpeechAudioManager(applicationContext)
        hapticsManager = HapticsAndSoundManager(applicationContext)

        setContent {
            FluentPathApp(
                audioManager = audioManager,
                hapticsManager = hapticsManager
            )
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::audioManager.isInitialized) {
            audioManager.release()
        }
    }
}

@Composable
fun FluentPathApp(
    audioManager: SpeechAudioManager,
    hapticsManager: HapticsAndSoundManager
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefsRepo = remember { PreferencesRepository(context.applicationContext) }
    val localLanguage by prefsRepo.selectedLanguage.collectAsStateWithLifecycle(NativeLanguage.BADINI)
    val localTheme by prefsRepo.selectedTheme.collectAsStateWithLifecycle(ThemeMode.SYSTEM)
    val dailyGoalPace by prefsRepo.dailyGoalPace.collectAsStateWithLifecycle(DailyGoalPace.REGULAR)
    val hapticsEnabled by prefsRepo.hapticsEnabled.collectAsStateWithLifecycle(true)
    val soundFxEnabled by prefsRepo.soundFxEnabled.collectAsStateWithLifecycle(true)

    LaunchedEffect(hapticsEnabled, soundFxEnabled) {
        hapticsManager.hapticsEnabled = hapticsEnabled
        hapticsManager.soundEnabled = soundFxEnabled
    }

    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    var authSyncTick by remember { mutableIntStateOf(0) }
    var deferAuthTransition by remember { mutableStateOf(false) }
    var showSplash by remember { mutableStateOf(true) }

    CompositionLocalProvider(LocalHaptics provides hapticsManager) {
        if (showSplash) {
            FluentPathTheme(themeMode = localTheme) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    AnimatedSplashScreen(
                        language = localLanguage,
                        onFinished = { showSplash = false }
                    )
                }
            }
        } else {
            val user = remember(currentUser, authSyncTick, deferAuthTransition) {
                if (deferAuthTransition) null else (auth.currentUser ?: currentUser)
            }
            if (user == null) {
                FluentPathTheme(themeMode = localTheme) {
                    // All three supported languages (Badini, Sorani, Arabic) are RTL.
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        AuthScreen(
                            selectedLanguage = localLanguage,
                            themeMode = localTheme,
                            dailyGoalPace = dailyGoalPace,
                            onSelectLanguage = { lang -> scope.launch { prefsRepo.setLanguage(lang) } },
                            onSelectDailyGoal = { pace -> scope.launch { prefsRepo.setDailyGoalPace(pace) } },
                            onSelectPlacementIntent = { pending ->
                                scope.launch { prefsRepo.setPendingPlacementAfterAuth(pending) }
                            },
                            onToggleTheme = {
                                val next = if (localTheme == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
                                scope.launch { prefsRepo.setTheme(next) }
                            },
                            onAuthBusyChanged = { busy -> deferAuthTransition = busy },
                            onAuthSuccess = {
                                deferAuthTransition = false
                                authSyncTick++
                            }
                        )
                    }
                }
            } else {
                key(user.uid) {
                    AuthenticatedAppContent(
                        currentUserId = user.uid,
                        userEmail = user.email,
                        displayName = user.displayName ?: user.email?.substringBefore('@') ?: "Learner",
                        fallbackLanguage = localLanguage,
                        fallbackTheme = localTheme,
                        hapticsEnabled = hapticsEnabled,
                        soundFxEnabled = soundFxEnabled,
                        prefsRepo = prefsRepo,
                        audioManager = audioManager,
                        hapticsManager = hapticsManager
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedAppContent(
    currentUserId: String,
    userEmail: String?,
    displayName: String,
    fallbackLanguage: NativeLanguage,
    fallbackTheme: ThemeMode,
    hapticsEnabled: Boolean,
    soundFxEnabled: Boolean,
    prefsRepo: PreferencesRepository,
    audioManager: SpeechAudioManager,
    hapticsManager: HapticsAndSoundManager
) {
    val scope = rememberCoroutineScope()
    val viewModel: MainViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                MainViewModel(
                    repository = LearningRepository(db),
                    preferencesRepository = prefsRepo,
                    audioCoach = GeminiAudioCoach(),
                    currentUserId = currentUserId,
                    currentUserEmail = userEmail,
                    initialDisplayName = displayName
                )
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val lessonProgressState by viewModel.lessonProgressState.collectAsStateWithLifecycle()
    val speakingHistoryState by viewModel.speakingHistoryState.collectAsStateWithLifecycle()
    val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
    val friendshipsState by viewModel.friendshipsState.collectAsStateWithLifecycle()
    val chatRoomsState by viewModel.chatRoomsState.collectAsStateWithLifecycle()
    val activeChatMessagesState by viewModel.activeChatMessagesState.collectAsStateWithLifecycle()
    val messageTranslations by viewModel.messageTranslations.collectAsStateWithLifecycle()
    val speakingAnalysisState by viewModel.speakingAnalysis.collectAsStateWithLifecycle()
    val vipTutorState by viewModel.vipTutorState.collectAsStateWithLifecycle()
    val vipChatMessages by viewModel.vipChatMessages.collectAsStateWithLifecycle()
    val latestVipReply by viewModel.latestVipReply.collectAsStateWithLifecycle()
    val vipRemainingSeconds by viewModel.vipRemainingSeconds.collectAsStateWithLifecycle()
    val allUsersAdminState by viewModel.allUsersAdminState.collectAsStateWithLifecycle()
    val supportRequestsState by viewModel.supportRequestsState.collectAsStateWithLifecycle()
    val upgradeRequestNotice by viewModel.upgradeRequestNotice.collectAsStateWithLifecycle()
    val actionError by viewModel.actionError.collectAsStateWithLifecycle()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, currentUserId) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewModel.updatePresence(true)
                Lifecycle.Event.ON_STOP -> viewModel.updatePresence(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.updatePresence(false)
        }
    }

    val isAdmin = remember(userEmail) { VipAccessPolicy.isAdmin(userEmail) }
    val visibleTabs = remember(isAdmin) {
        if (isAdmin) HomeTab.entries else HomeTab.entries.filter { it != HomeTab.ADMIN }
    }

    val pendingPlacement by prefsRepo.pendingPlacementAfterAuth.collectAsStateWithLifecycle(false)
    val practicedPhonicsIds by prefsRepo.practicedPhonicsIds.collectAsStateWithLifecycle(emptySet())

    val profile = when (val s = profileState) {
        is UiState.Success -> s.data
        else -> null
    } ?: UserProfile(
        userId = currentUserId,
        email = userEmail.orEmpty(),
        displayName = displayName,
        nativeLanguage = fallbackLanguage.code,
        themeMode = fallbackTheme.code
    )
    val isVipUnlocked = remember(profile, userEmail) {
        VipAccessPolicy.isVipTutorUnlocked(profile, userEmail)
    }

    val activeLanguage = profile.languageEnum()
    val activeTheme = profile.themeEnum()
    val lessonProgressMap = when (val s = lessonProgressState) {
        is UiState.Success -> s.data
        else -> emptyMap()
    }

    var currentTab by remember { mutableStateOf(HomeTab.PATH) }
    var activeOverlay by remember { mutableStateOf<ActiveOverlay>(ActiveOverlay.None) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(pendingPlacement, profileState) {
        val loaded = profileState as? UiState.Success
        if (pendingPlacement && loaded != null) {
            prefsRepo.setPendingPlacementAfterAuth(false)
            if (loaded.data?.placementCompleted != true && activeOverlay == ActiveOverlay.None) {
                activeOverlay = ActiveOverlay.Placement
            }
        }
    }

    LaunchedEffect(actionError) {
        val msg = actionError
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearActionError()
        }
    }

    FluentPathTheme(themeMode = activeTheme) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            if (profile.banned && !isAdmin) {
                BannedAccountScreen(
                    language = activeLanguage,
                    userEmail = userEmail,
                    onSignedOut = { viewModel.updatePresence(false) }
                )
            } else when (val overlay = activeOverlay) {
                ActiveOverlay.Placement -> {
                    PlacementTestScreen(
                        language = activeLanguage,
                        audioManager = audioManager,
                        onCompletePlacement = { level, bonusXp ->
                            viewModel.savePlacementResult(level, bonusXp) {
                                activeOverlay = ActiveOverlay.None
                            }
                        },
                        onClose = { activeOverlay = ActiveOverlay.None }
                    )
                }

                is ActiveOverlay.Lesson -> {
                    LessonPlayerScreen(
                        lessonId = overlay.lessonId,
                        language = activeLanguage,
                        audioManager = audioManager,
                        speakingState = speakingAnalysisState,
                        onEvaluateSpeech = { phrase, wav ->
                            viewModel.evaluateSpeech(phrase, wav, activeLanguage)
                        },
                        onResetSpeaking = { viewModel.resetSpeakingAnalysis() },
                        onLessonFinished = { unitId, level, scorePercent, xpEarned ->
                            viewModel.completeLesson(
                                lessonId = overlay.lessonId,
                                unitId = unitId,
                                level = level,
                                scorePercent = scorePercent,
                                xpEarned = xpEarned
                            ) { streak ->
                                activeOverlay = ActiveOverlay.StreakCelebration(streak)
                            }
                        },
                        onClose = { activeOverlay = ActiveOverlay.None }
                    )
                }

                is ActiveOverlay.StreakCelebration -> {
                    BackHandler {
                        hapticsManager.tap()
                        activeOverlay = ActiveOverlay.None
                    }
                    val activeDays = overlay.streakDays.coerceIn(1L, 7L).toInt()
                    val weeklyMask = (0 until activeDays).fold(0) { acc, i -> acc or (1 shl i) }
                    StreakCelebrationScreen(
                        language = activeLanguage,
                        streakDays = overlay.streakDays,
                        weeklyMask = weeklyMask,
                        onContinue = { activeOverlay = ActiveOverlay.None }
                    )
                }

                is ActiveOverlay.Chat -> {
                    val peerEntry = (leaderboardState as? UiState.Success)?.data
                        ?.firstOrNull { it.userId == overlay.peerUserId }
                    val friendships = (friendshipsState as? UiState.Success)?.data.orEmpty()
                    val pairId = friendPairId(currentUserId, overlay.peerUserId)
                    val isAcceptedFriend = friendships.any { it.pairId == pairId && it.isAccepted() }

                    LaunchedEffect(overlay.peerUserId) {
                        viewModel.openChatWith(overlay.peerUserId)
                    }

                    ChatRoomScreen(
                        currentUserId = currentUserId,
                        peerUserId = overlay.peerUserId,
                        peerEntry = peerEntry,
                        isAcceptedFriend = isAcceptedFriend,
                        language = activeLanguage,
                        messagesState = activeChatMessagesState,
                        messageTranslations = messageTranslations,
                        onMarkSeen = { viewModel.markActiveChatSeen(overlay.peerUserId) },
                        onSendMessage = { text, onSent ->
                            viewModel.sendChatMessage(
                                friendUserId = overlay.peerUserId,
                                friendOnline = peerEntry?.online == true,
                                text = text,
                                onSent = onSent
                            )
                        },
                        onTranslateMessage = { msgId, msgText, target ->
                            viewModel.translateChatMessage(
                                messageId = msgId,
                                messageText = msgText,
                                target = target,
                                uiLanguage = activeLanguage
                            )
                        },
                        onClearTranslation = { msgId -> viewModel.clearMessageTranslation(msgId) },
                        onClose = {
                            viewModel.openChatWith(null)
                            activeOverlay = ActiveOverlay.None
                        }
                    )
                }

                ActiveOverlay.None -> {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val useRail = maxWidth >= 600.dp

                        Scaffold(
                            containerColor = MaterialTheme.colorScheme.background,
                            contentWindowInsets = WindowInsets(0, 0, 0, 0),
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            topBar = {
                                TopLearningHeader(
                                    level = profile.levelEnum(),
                                    streakDays = profile.streakDays,
                                    xp = profile.xp,
                                    themeMode = activeTheme,
                                    onToggleTheme = {
                                        val next = if (activeTheme == ThemeMode.DARK) {
                                            ThemeMode.LIGHT
                                        } else {
                                            ThemeMode.DARK
                                        }
                                        viewModel.updateTheme(next)
                                    },
                                    onStreakClick = {
                                        activeOverlay = ActiveOverlay.StreakCelebration(profile.streakDays)
                                    }
                                )
                            },
                            bottomBar = {
                                if (!useRail) {
                                    Column {
                                        HorizontalDivider(
                                            thickness = 1.dp,
                                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                                        )
                                        NavigationBar(
                                            containerColor = MaterialTheme.colorScheme.surface
                                        ) {
                                            visibleTabs.forEach { tab ->
                                                val label = tabLabel(tab, activeLanguage)
                                                val isSelected = currentTab == tab
                                                NavigationBarItem(
                                                    selected = isSelected,
                                                    onClick = {
                                                        hapticsManager.tap()
                                                        currentTab = tab
                                                    },
                                                    icon = {
                                                        VividBottomNavIcon(
                                                            tabIndex = tab.ordinal,
                                                            selected = isSelected,
                                                            isVipLocked = tab == HomeTab.VIP_TUTOR && !isVipUnlocked
                                                        )
                                                    },
                                                    label = {
                                                        Text(
                                                            text = label,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    },
                                                    colors = NavigationBarItemDefaults.colors(
                                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                                    ),
                                                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        ) { innerPadding ->
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                if (useRail) {
                                    NavigationRail(
                                        containerColor = MaterialTheme.colorScheme.surface
                                    ) {
                                        visibleTabs.forEach { tab ->
                                            val label = tabLabel(tab, activeLanguage)
                                            val isSelected = currentTab == tab
                                            NavigationRailItem(
                                                selected = isSelected,
                                                onClick = {
                                                    hapticsManager.tap()
                                                    currentTab = tab
                                                },
                                                icon = {
                                                    VividBottomNavIcon(
                                                        tabIndex = tab.ordinal,
                                                        selected = isSelected,
                                                        isVipLocked = tab == HomeTab.VIP_TUTOR && !isVipUnlocked
                                                    )
                                                },
                                                label = {
                                                    Text(
                                                        text = label,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                },
                                                colors = NavigationRailItemDefaults.colors(
                                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                                ),
                                                modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
                                            )
                                        }
                                    }
                                }

                                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                                    if (profileState is UiState.Loading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.align(Alignment.Center)
                                        )
                                    } else {
                                        when (currentTab) {
                                            HomeTab.PATH -> LearningPathScreen(
                                                profile = profile,
                                                lessonProgressMap = lessonProgressMap,
                                                audioManager = audioManager,
                                                onStartPlacementTest = {
                                                    activeOverlay = ActiveOverlay.Placement
                                                },
                                                onStartLesson = { lessonId ->
                                                    activeOverlay = ActiveOverlay.Lesson(lessonId)
                                                }
                                            )

                                            HomeTab.SOUNDS -> PhonicsScreen(
                                                language = activeLanguage,
                                                audioManager = audioManager,
                                                practicedSoundIds = practicedPhonicsIds,
                                                onMarkSoundPracticed = { soundId ->
                                                    scope.launch {
                                                        prefsRepo.markPhonicsPracticed(soundId)
                                                    }
                                                },
                                                onStartPhonicsDrill = {
                                                    activeOverlay = ActiveOverlay.Lesson(
                                                        CurriculumData.phonicsDrillLesson.id
                                                    )
                                                }
                                            )

                                            HomeTab.SPEAKING -> SpeakingPracticeScreen(
                                                language = activeLanguage,
                                                audioManager = audioManager,
                                                speakingState = speakingAnalysisState,
                                                historyState = speakingHistoryState,
                                                onEvaluateSpeech = { phrase, wav ->
                                                    viewModel.evaluateSpeech(phrase, wav, activeLanguage)
                                                },
                                                onResetSpeaking = { viewModel.resetSpeakingAnalysis() }
                                            )

                                            HomeTab.VIP_TUTOR -> VipTutorScreen(
                                                profile = profile,
                                                userEmail = userEmail,
                                                language = activeLanguage,
                                                audioManager = audioManager,
                                                vipTutorState = vipTutorState,
                                                chatMessages = vipChatMessages,
                                                latestReply = latestVipReply,
                                                remainingSeconds = vipRemainingSeconds,
                                                supportRequests = (supportRequestsState as? UiState.Success)?.data.orEmpty(),
                                                upgradeNotice = upgradeRequestNotice,
                                                onSubmitUpgradeRequest = { note ->
                                                    viewModel.submitProUpgradeRequest(
                                                        displayName = profile.displayName,
                                                        note = note,
                                                        successMessage = Translations.uiText("upgrade_request_sent", activeLanguage)
                                                    )
                                                },
                                                onDismissUpgradeNotice = {
                                                    viewModel.clearUpgradeRequestNotice()
                                                },
                                                onConsumeSecond = { viewModel.consumeVipSessionSecond(1) },
                                                onSubmitAudio = { wav ->
                                                    viewModel.interactWithVipTutor(
                                                        audioWavBytes = wav,
                                                        userText = null,
                                                        language = activeLanguage,
                                                        onTutorSpokenText = { spoken ->
                                                            audioManager.speakAsWomanTutor(spoken)
                                                        }
                                                    )
                                                },
                                                onSubmitText = { text ->
                                                    viewModel.interactWithVipTutor(
                                                        audioWavBytes = null,
                                                        userText = text,
                                                        language = activeLanguage,
                                                        onTutorSpokenText = { spoken ->
                                                            audioManager.speakAsWomanTutor(spoken)
                                                        }
                                                    )
                                                },
                                                onDismissError = { viewModel.clearVipError() }
                                            )

                                            HomeTab.LEADERBOARD -> LeaderboardScreen(
                                                currentUserId = currentUserId,
                                                language = activeLanguage,
                                                leaderboardState = leaderboardState,
                                                friendshipsState = friendshipsState,
                                                chatRoomsState = chatRoomsState,
                                                onSendFriendRequest = { targetUid ->
                                                    viewModel.sendFriendRequest(targetUid)
                                                },
                                                onAcceptFriendRequest = { pairId ->
                                                    viewModel.acceptFriendRequest(pairId)
                                                },
                                                onRejectOrRemoveFriend = { pairId ->
                                                    viewModel.rejectOrRemoveFriend(pairId)
                                                },
                                                onOpenChat = { peerUid ->
                                                    viewModel.openChatWith(peerUid)
                                                    activeOverlay = ActiveOverlay.Chat(peerUid)
                                                }
                                            )

                                            HomeTab.PROFILE -> ProfileScreen(
                                                profile = profile,
                                                isAdmin = isAdmin,
                                                hapticsEnabled = hapticsEnabled,
                                                soundFxEnabled = soundFxEnabled,
                                                onToggleHaptics = { enabled ->
                                                    scope.launch { prefsRepo.setHapticsEnabled(enabled) }
                                                },
                                                onToggleSoundFx = { enabled ->
                                                    scope.launch { prefsRepo.setSoundFxEnabled(enabled) }
                                                },
                                                onSelectLanguage = { viewModel.updateLanguage(it) },
                                                onSelectTheme = { viewModel.updateTheme(it) },
                                                onUpdatePhoto = { photoBase64, onSuccess ->
                                                    viewModel.updateProfilePhoto(photoBase64, onSuccess)
                                                },
                                                onRetakePlacement = {
                                                    activeOverlay = ActiveOverlay.Placement
                                                },
                                                onSignedOut = {
                                                    viewModel.updatePresence(false)
                                                }
                                            )

                                            HomeTab.ADMIN -> AdminPanelScreen(
                                                currentAdminUid = currentUserId,
                                                language = activeLanguage,
                                                usersState = allUsersAdminState,
                                                supportRequestsState = supportRequestsState,
                                                onSetUserPlan = { targetUid, plan ->
                                                    viewModel.setAdminUserPlan(targetUid, plan)
                                                },
                                                onSetUserBanned = { targetUid, banned ->
                                                    viewModel.setAdminUserBanned(targetUid, banned)
                                                },
                                                onResolveSupportRequest = { reqId, targetUid, approvePro ->
                                                    viewModel.resolveSupportRequest(reqId, targetUid, approvePro)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BannedAccountScreen(
    language: NativeLanguage,
    userEmail: String?,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .testTag("banned_account_screen")
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Block,
                    contentDescription = null,
                    tint = ErrorRed,
                    modifier = Modifier.size(64.dp)
                )
                Text(
                    text = Translations.uiText("account_banned_title", language),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = ErrorRed,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = Translations.uiText("account_banned_desc", language),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                if (!userEmail.isNullOrBlank()) {
                    EnglishText(
                        text = userEmail,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = {
                        val subject = Uri.encode("Zimanek Account Support")
                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                            data = Uri.parse("mailto:${VipAccessPolicy.ADMIN_EMAIL}?subject=$subject")
                        }
                        runCatching { context.startActivity(intent) }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Email,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("${Translations.uiText("email_support_btn", language)} (${VipAccessPolicy.ADMIN_EMAIL})")
                }
                TactileButton(
                    text = Translations.uiText("sign_out", language),
                    containerColor = ErrorRed,
                    shadowColor = ErrorRedShadow,
                    onClick = {
                        signOutUser(
                            credentialManager = credentialManager,
                            scope = scope,
                            onSignOutComplete = onSignedOut
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = null,
                            tint = Color.White
                        )
                    },
                    testTag = "banned_sign_out"
                )
            }
        }
    }
}

private fun tabLabel(tab: HomeTab, language: NativeLanguage): String = when (tab) {
    HomeTab.PATH -> Translations.uiText("nav_path", language)
    HomeTab.SOUNDS -> Translations.uiText("nav_sounds", language)
    HomeTab.SPEAKING -> Translations.uiText("nav_speaking", language)
    HomeTab.VIP_TUTOR -> Translations.uiText("nav_vip_tutor", language)
    HomeTab.LEADERBOARD -> Translations.uiText("nav_leaderboard", language)
    HomeTab.PROFILE -> Translations.uiText("nav_profile", language)
    HomeTab.ADMIN -> Translations.uiText("nav_admin", language)
}
