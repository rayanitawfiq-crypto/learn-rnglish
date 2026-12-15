package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.audio.SpeechAudioManager
import com.example.audio.rememberHapticsManager
import com.example.data.Translations
import com.example.model.NativeLanguage
import com.example.model.SupportRequest
import com.example.model.UserProfile
import com.example.model.VipAccessPolicy
import com.example.model.VipChatMessage
import com.example.model.VipTutorReply
import com.example.ui.components.AnimatedAudioWaveform
import com.example.ui.components.AnimatedWomanTutorPortrait
import com.example.ui.components.AppleGlassCard
import com.example.ui.components.AppleVipAuroraBackdrop
import com.example.ui.components.EnglishText
import com.example.ui.components.LtrContainer
import com.example.ui.components.TactileButton
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.SkySecondary
import com.example.ui.theme.SuccessGreen
import com.example.viewmodel.VipTutorUiState
import kotlinx.coroutines.delay

@Composable
fun VipTutorScreen(
    profile: UserProfile?,
    userEmail: String?,
    language: NativeLanguage,
    audioManager: SpeechAudioManager,
    vipTutorState: VipTutorUiState,
    chatMessages: List<VipChatMessage>,
    latestReply: VipTutorReply?,
    remainingSeconds: Int,
    supportRequests: List<SupportRequest>,
    upgradeNotice: String?,
    onSubmitUpgradeRequest: (note: String) -> Unit,
    onDismissUpgradeNotice: () -> Unit,
    onConsumeSecond: () -> Unit,
    onSubmitAudio: (ByteArray) -> Unit,
    onSubmitText: (String) -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isUnlocked = remember(profile, userEmail) {
        VipAccessPolicy.isVipTutorUnlocked(profile, userEmail)
    }

    DisposableEffect(Unit) {
        onDispose {
            audioManager.stopSpeaking()
        }
    }

    AppleVipAuroraBackdrop(modifier = modifier) {
        if (!isUnlocked) {
            VipLockedGate(
                language = language,
                userEmail = userEmail,
                supportRequests = supportRequests,
                upgradeNotice = upgradeNotice,
                onSubmitUpgradeRequest = onSubmitUpgradeRequest,
                onDismissUpgradeNotice = onDismissUpgradeNotice
            )
        } else {
            VipUnlockedTutorContent(
                language = language,
                audioManager = audioManager,
                vipTutorState = vipTutorState,
                chatMessages = chatMessages,
                latestReply = latestReply,
                remainingSeconds = remainingSeconds,
                onConsumeSecond = onConsumeSecond,
                onSubmitAudio = onSubmitAudio,
                onSubmitText = onSubmitText,
                onDismissError = onDismissError
            )
        }
    }
}

@Composable
private fun VipLockedGate(
    language: NativeLanguage,
    userEmail: String?,
    supportRequests: List<SupportRequest>,
    upgradeNotice: String?,
    onSubmitUpgradeRequest: (note: String) -> Unit,
    onDismissUpgradeNotice: () -> Unit
) {
    val context = LocalContext.current
    val haptics = rememberHapticsManager()
    var noteText by remember { mutableStateOf("") }
    val hasPendingRequest = remember(supportRequests) {
        supportRequests.any { it.status == "pending" }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        AppleGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp),
            cornerRadius = 30.dp,
            borderColor = GoldAccent.copy(alpha = 0.55f)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(GoldAccent.copy(alpha = 0.25f), Color(0xFF8B5CF6).copy(alpha = 0.25f))
                            )
                        )
                        .border(1.dp, GoldAccent.copy(alpha = 0.65f), RoundedCornerShape(50.dp))
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = null,
                        tint = GoldAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "${Translations.uiText("plan_basic", language)} • ${Translations.uiText("vip_locked_badge", language)}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = GoldAccent
                    )
                }

                Box(contentAlignment = Alignment.Center) {
                    AnimatedWomanTutorPortrait(
                        isRecording = false,
                        isThinking = false,
                        isSpeaking = false,
                        amplitude = 0f,
                        size = 148.dp,
                        modifier = Modifier
                            .blur(7.dp)
                            .alpha(0.65f)
                    )
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        shadowElevation = 10.dp,
                        modifier = Modifier
                            .size(64.dp)
                            .border(2.dp, GoldAccent, CircleShape)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = Translations.uiText("vip_locked_title", language),
                                tint = GoldAccent,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }

                Text(
                    text = Translations.uiText("vip_locked_title", language),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = Translations.uiText("vip_locked_desc", language),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("vip_locked_feat_1", "vip_locked_feat_2", "vip_locked_feat_3").forEach { key ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = Translations.uiText(key, language),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                if (!upgradeNotice.isNullOrBlank() || hasPendingRequest) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SuccessGreen.copy(alpha = 0.16f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, SuccessGreen.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                            .clickable { onDismissUpgradeNotice() }
                            .testTag("vip_upgrade_pending_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = SuccessGreen
                            )
                            Text(
                                text = upgradeNotice ?: Translations.uiText("upgrade_request_sent", language),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it.take(300) },
                        placeholder = {
                            Text(Translations.uiText("upgrade_note_hint", language))
                        },
                        maxLines = 2,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("vip_upgrade_note_input")
                    )

                    TactileButton(
                        text = Translations.uiText("vip_contact_support_btn", language),
                        onClick = {
                            onSubmitUpgradeRequest(noteText.trim())
                        },
                        containerColor = GoldAccent,
                        shadowColor = Color(0xFFB45309),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.SupportAgent,
                                contentDescription = null,
                                tint = Color.White
                            )
                        },
                        testTag = "vip_contact_support_button"
                    )
                }

                OutlinedButton(
                    onClick = {
                        haptics.tap()
                        val subject = Uri.encode("Zimanek Pro Upgrade Request")
                        val body = Uri.encode("Account: ${userEmail.orEmpty()}\nNote: ${noteText.trim()}")
                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                            data = Uri.parse("mailto:${VipAccessPolicy.ADMIN_EMAIL}?subject=$subject&body=$body")
                        }
                        runCatching { context.startActivity(intent) }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vip_email_support_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Email,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = "${Translations.uiText("email_support_btn", language)} (${VipAccessPolicy.ADMIN_EMAIL})",
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun VipUnlockedTutorContent(
    language: NativeLanguage,
    audioManager: SpeechAudioManager,
    vipTutorState: VipTutorUiState,
    chatMessages: List<VipChatMessage>,
    latestReply: VipTutorReply?,
    remainingSeconds: Int,
    onConsumeSecond: () -> Unit,
    onSubmitAudio: (ByteArray) -> Unit,
    onSubmitText: (String) -> Unit,
    onDismissError: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = rememberHapticsManager()
    val lifecycleOwner = LocalLifecycleOwner.current

    val isRecording by audioManager.isRecording.collectAsStateWithLifecycle()
    val isSpeaking by audioManager.isSpeaking.collectAsStateWithLifecycle()
    val amplitude by audioManager.amplitude.collectAsStateWithLifecycle()

    var isScreenResumed by remember { mutableStateOf(true) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            isScreenResumed = event != Lifecycle.Event.ON_PAUSE && event != Lifecycle.Event.ON_STOP
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(isScreenResumed, remainingSeconds > 0) {
        while (isScreenResumed && remainingSeconds > 0) {
            delay(1000L)
            onConsumeSecond()
        }
    }

    LaunchedEffect(remainingSeconds) {
        if (remainingSeconds <= 0) {
            if (isRecording) {
                audioManager.stopRecordingAndGetWav()
            }
            audioManager.stopSpeaking()
        }
    }

    var typedInput by remember { mutableStateOf("") }
    var shortNotice by remember { mutableStateOf<String?>(null) }

    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val micLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        if (granted) haptics.success() else haptics.error()
    }

    val listState = rememberLazyListState()
    LaunchedEffect(chatMessages.size) {
        if (chatMessages.isNotEmpty()) {
            listState.animateScrollToItem(chatMessages.lastIndex)
        }
    }

    val isTimeUp = remainingSeconds <= 0
    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60
    val formattedTimer = remember(minutes, seconds) {
        String.format(java.util.Locale.US, "%02d:%02d", minutes, seconds)
    }
    val timerProgress = (remainingSeconds.toFloat() / VipAccessPolicy.DAILY_LIMIT_SECONDS.toFloat()).coerceIn(0f, 1f)

    val statusText = when {
        isRecording -> Translations.uiText("vip_listening_now", language)
        vipTutorState is VipTutorUiState.Thinking -> Translations.uiText("vip_thinking_now", language)
        isSpeaking -> Translations.uiText("vip_speaking_now", language)
        else -> Translations.uiText("vip_tutor_sub", language)
    }

    val submitTypedNow = {
        val clean = typedInput.trim()
        if (clean.isNotBlank() && !isRecording && vipTutorState !is VipTutorUiState.Thinking) {
            haptics.tap()
            audioManager.stopSpeaking()
            typedInput = ""
            shortNotice = null
            onDismissError()
            onSubmitText(clean)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Sleek Apple FaceTime / Live AI Studio Stage Card with Aria's Realistic Portrait
            AppleGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 26.dp,
                borderColor = when {
                    isRecording -> ErrorRed.copy(alpha = 0.65f)
                    isSpeaking -> SuccessGreen.copy(alpha = 0.65f)
                    vipTutorState is VipTutorUiState.Thinking -> SkySecondary.copy(alpha = 0.65f)
                    else -> null
                }
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AnimatedWomanTutorPortrait(
                            isRecording = isRecording,
                            isThinking = vipTutorState is VipTutorUiState.Thinking,
                            isSpeaking = isSpeaking,
                            amplitude = amplitude,
                            size = 92.dp
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(Color(0xFF2563EB), Color(0xFF8B5CF6))
                                            )
                                        )
                                        .padding(horizontal = 9.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = Translations.uiText("vip_badge", language),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }

                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50.dp))
                                        .background(
                                            if (remainingSeconds <= 45) ErrorRed.copy(alpha = 0.18f)
                                            else SkySecondary.copy(alpha = 0.16f)
                                        )
                                        .border(
                                            1.dp,
                                            if (remainingSeconds <= 45) ErrorRed.copy(alpha = 0.55f)
                                            else SkySecondary.copy(alpha = 0.45f),
                                            RoundedCornerShape(50.dp)
                                        )
                                        .padding(horizontal = 9.dp, vertical = 4.dp)
                                        .testTag("vip_daily_timer_badge"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Timer,
                                        contentDescription = Translations.uiText("vip_time_remaining", language),
                                        tint = if (remainingSeconds <= 45) ErrorRed else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    EnglishText(
                                        text = formattedTimer,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (remainingSeconds <= 45) ErrorRed else MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            Text(
                                text = Translations.uiText("vip_tutor_name", language),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (isSpeaking || isRecording) {
                                    AnimatedAudioWaveform(
                                        isPlaying = true,
                                        barColor = if (isRecording) ErrorRed else SuccessGreen
                                    )
                                } else if (vipTutorState is VipTutorUiState.Thinking) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(14.dp),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(SuccessGreen)
                                    )
                                }
                                Text(
                                    text = statusText,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2
                                )
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { timerProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (remainingSeconds <= 45) ErrorRed else BluePrimary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    )
                }
            }

            // Prominent Mistake Correction Box whenever user makes a mistake
            AnimatedVisibility(
                visible = latestReply?.hasMistake == true && latestReply.correctedEnglish.isNotBlank(),
                enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                latestReply?.let { reply ->
                    AppleGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("vip_mistake_correction_box"),
                        cornerRadius = 22.dp,
                        tintColor = ErrorRed,
                        borderColor = ErrorRed.copy(alpha = 0.72f)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = ErrorRed,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = Translations.uiText("vip_mistake_box_title", language),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ErrorRed
                                )
                            }

                            if (reply.heardTranscript.isNotBlank()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = Translations.uiText("vip_you_said", language),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    EnglishText(
                                        text = reply.heardTranscript,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            textDecoration = TextDecoration.LineThrough
                                        ),
                                        color = ErrorRed
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(SuccessGreen.copy(alpha = 0.16f))
                                    .border(1.dp, SuccessGreen.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                                    .clickable {
                                        haptics.tap()
                                        audioManager.speakAsWomanTutor(reply.correctedEnglish, slow = false)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = Translations.uiText("vip_correct_sentence", language),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = SuccessGreen
                                    )
                                    EnglishText(
                                        text = reply.correctedEnglish,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = Translations.uiText("vip_listen_correct", language),
                                    tint = SuccessGreen,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            if (reply.mistakeReason.isNotBlank()) {
                                Text(
                                    text = reply.mistakeReason,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Scrollable Conversation Feed
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (chatMessages.isEmpty()) {
                    item {
                        AppleGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 24.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Realistic editorial studio preview card of Aria before first turn
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(210.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_aria_tutor_1797115286385),
                                        contentDescription = "Aria AI English Teacher Portrait",
                                        contentScale = ContentScale.Crop,
                                        alignment = Alignment.TopCenter,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(
                                                        Color.Transparent,
                                                        Color(0xFF060B18).copy(alpha = 0.72f)
                                                    )
                                                )
                                            )
                                    )
                                    Row(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(SuccessGreen)
                                        )
                                        Text(
                                            text = Translations.uiText("vip_tutor_name", language),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                    }
                                }

                                Text(
                                    text = Translations.uiText("vip_teacher_greeting", language),
                                    style = MaterialTheme.typography.bodyLarge
                                )

                                Surface(
                                    onClick = {
                                        haptics.tap()
                                        audioManager.speakAsWomanTutor(
                                            "Hi! I am Aria, your English teacher. Speak or write to me anytime, and let's practice together!"
                                        )
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = BluePrimary.copy(alpha = 0.14f),
                                    modifier = Modifier.testTag("vip_greeting_play_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        EnglishText(
                                            text = "Hi! I am Aria, your English teacher.",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                items(chatMessages, key = { it.id }) { message ->
                    if (message.isUser) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = BluePrimary,
                                contentColor = Color.White,
                                modifier = Modifier.widthIn(max = 310.dp)
                            ) {
                                Text(
                                    text = message.userText,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    } else {
                        val reply = message.reply
                        if (reply != null) {
                            AppleGlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                cornerRadius = 20.dp
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (reply.hasMistake) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = if (reply.hasMistake) ErrorRed else SuccessGreen,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            EnglishText(
                                                text = reply.detectedLanguage,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                haptics.tap()
                                                audioManager.speakAsWomanTutor(reply.teacherReplyEnglish)
                                            },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                                contentDescription = Translations.uiText("vip_listen_correct", language),
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }

                                    LtrContainer(modifier = Modifier.fillMaxWidth()) {
                                        EnglishText(
                                            text = reply.teacherReplyEnglish,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Text(
                                        text = reply.teacherReplyNative,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Inline Error / Short Recording Notice (tap to dismiss)
            val errorMsg = (vipTutorState as? VipTutorUiState.Error)?.message ?: shortNotice
            if (!errorMsg.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            shortNotice = null
                            onDismissError()
                        }
                ) {
                    Text(
                        text = errorMsg,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            // Bottom Control Dock: Daily Time Up Banner OR Voice + Text Controls
            if (isTimeUp) {
                AppleGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp,
                    borderColor = GoldAccent.copy(alpha = 0.65f)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = Translations.uiText("vip_time_up_title", language),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = GoldAccent,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = Translations.uiText("vip_time_up_desc", language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                AppleGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!hasMicPermission) {
                            TactileButton(
                                text = Translations.uiText("grant_mic_btn", language),
                                onClick = { micLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                                testTag = "vip_grant_mic_button"
                            )
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Surface(
                                    onClick = {
                                        haptics.heavyButton()
                                        shortNotice = null
                                        onDismissError()
                                        if (isRecording) {
                                            val wav = audioManager.stopRecordingAndGetWav()
                                            if (wav.isEmpty()) {
                                                shortNotice = Translations.uiText("recording_too_short", language)
                                            } else {
                                                onSubmitAudio(wav)
                                            }
                                        } else {
                                            audioManager.stopSpeaking()
                                            val started = audioManager.startRecording(scope)
                                            if (!started) {
                                                haptics.error()
                                                shortNotice = Translations.uiText("mic_init_failed", language)
                                            }
                                        }
                                    },
                                    enabled = vipTutorState !is VipTutorUiState.Thinking,
                                    shape = CircleShape,
                                    color = if (isRecording) ErrorRed else BluePrimary,
                                    contentColor = Color.White,
                                    shadowElevation = 6.dp,
                                    modifier = Modifier
                                        .size(52.dp)
                                        .testTag("vip_mic_button")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                            contentDescription = Translations.uiText("vip_tap_to_speak", language),
                                            modifier = Modifier.size(25.dp)
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = typedInput,
                                    onValueChange = { typedInput = it.take(1000) },
                                    placeholder = {
                                        Text(
                                            text = if (isRecording) {
                                                Translations.uiText("vip_listening_now", language)
                                            } else {
                                                Translations.uiText("vip_type_hint", language)
                                            },
                                            maxLines = 1
                                        )
                                    },
                                    singleLine = false,
                                    minLines = 1,
                                    maxLines = 5,
                                    keyboardOptions = KeyboardOptions(
                                        capitalization = KeyboardCapitalization.Sentences
                                    ),
                                    enabled = !isRecording && vipTutorState !is VipTutorUiState.Thinking,
                                    shape = RoundedCornerShape(18.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = BluePrimary,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("vip_text_input")
                                )

                                IconButton(
                                    onClick = submitTypedNow,
                                    enabled = typedInput.isNotBlank() && !isRecording && vipTutorState !is VipTutorUiState.Thinking,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(CircleShape)
                                        .background(
                                            if (typedInput.isNotBlank()) BluePrimary
                                            else MaterialTheme.colorScheme.surfaceVariant
                                        )
                                        .testTag("vip_send_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Send,
                                        contentDescription = Translations.uiText("vip_send_btn", language),
                                        tint = if (typedInput.isNotBlank()) Color.White
                                        else MaterialTheme.colorScheme.onSurfaceVariant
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
