package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.audio.SpeechAudioManager
import com.example.audio.rememberHapticsManager
import com.example.data.CurriculumData
import com.example.data.Translations
import com.example.model.NativeLanguage
import com.example.model.SpeakingAttempt
import com.example.ui.components.AudioPlayRow
import com.example.ui.components.EnglishText
import com.example.ui.components.LtrContainer
import com.example.ui.components.TactileButton
import com.example.ui.theme.ErrorContainerLight
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedShadow
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.SuccessGreen
import com.example.viewmodel.SpeakingAnalysisState
import com.example.viewmodel.UiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpeakingPracticeScreen(
    language: NativeLanguage,
    audioManager: SpeechAudioManager,
    speakingState: SpeakingAnalysisState,
    historyState: UiState<List<SpeakingAttempt>>,
    onEvaluateSpeech: (targetPhrase: String, wavBytes: ByteArray) -> Unit,
    onResetSpeaking: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = rememberHapticsManager()
    val cards = CurriculumData.speakingPracticeCards

    var selectedCard by remember { mutableStateOf(cards.first()) }
    var customPhrase by remember { mutableStateOf("") }
    var shortNotice by remember { mutableStateOf<String?>(null) }

    val activePhrase = customPhrase.trim().ifBlank { selectedCard.englishText }

    val isRecording by audioManager.isRecording.collectAsStateWithLifecycle()
    val isSpeakingAudio by audioManager.isSpeaking.collectAsStateWithLifecycle()
    val amplitude by audioManager.amplitude.collectAsStateWithLifecycle()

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

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Coach Header Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_tutor_owl_1797109840009),
                            contentDescription = "AI Speaking Coach",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = Translations.uiText("speaking_title", language),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = Translations.uiText("speaking_subtitle", language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Phrase selector chips
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(cards, key = { it.id }) { card ->
                        val isSelected = card.id == selectedCard.id && customPhrase.isBlank()
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .border(
                                    1.5.dp,
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline,
                                    RoundedCornerShape(16.dp)
                                )
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    haptics.choicePick()
                                    selectedCard = card
                                    customPhrase = ""
                                    shortNotice = null
                                    onResetSpeaking()
                                }
                                .testTag("speaking_card_${card.id}")
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                EnglishText(
                                    text = card.level.code,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White.copy(alpha = 0.85f)
                                    else MaterialTheme.colorScheme.primary
                                )
                                EnglishText(
                                    text = card.englishText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Active Practice Card + Audio Controls
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LtrContainer(modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                EnglishText(
                                    text = activePhrase,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (customPhrase.isBlank()) {
                                    EnglishText(
                                        text = selectedCard.phoneticGuide,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        if (customPhrase.isBlank()) {
                            Text(
                                text = Translations.contentText(selectedCard.meaningKey, language),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        AudioPlayRow(
                            onPlayNormal = { audioManager.speak(activePhrase, slow = false) },
                            onPlaySlow = { audioManager.speak(activePhrase, slow = true) },
                            normalLabel = Translations.uiText("tap_listen", language),
                            slowLabel = Translations.uiText("tap_slow", language),
                            isSpeaking = isSpeakingAudio
                        )

                        Text(
                            text = Translations.uiText("custom_phrase_label", language),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            OutlinedTextField(
                                value = customPhrase,
                                onValueChange = {
                                    customPhrase = it.take(160)
                                    shortNotice = null
                                },
                                placeholder = {
                                    Text(Translations.uiText("custom_phrase_placeholder", language))
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("speaking_custom_input")
                            )
                        }
                    }
                }
            }

            // Mic Permission or Record Button
            item {
                if (!hasMicPermission) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = Translations.uiText("mic_permission_needed", language),
                                style = MaterialTheme.typography.bodyLarge
                            )
                            TactileButton(
                                text = Translations.uiText("grant_mic_btn", language),
                                onClick = { micLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                                testTag = "speaking_grant_mic_button"
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (isRecording) {
                            LinearProgressIndicator(
                                progress = { amplitude.coerceIn(0.08f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(6.dp)),
                                color = ErrorRed
                            )
                        }

                        TactileButton(
                            text = if (isRecording) {
                                Translations.uiText("stop_record_btn", language)
                            } else {
                                Translations.uiText("record_btn", language)
                            },
                            containerColor = if (isRecording) ErrorRed else MaterialTheme.colorScheme.primary,
                            shadowColor = if (isRecording) ErrorRedShadow else Color(0xFF0E4EC2),
                            leadingIcon = {
                                Icon(
                                    imageVector = if (isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                            },
                            onClick = {
                                shortNotice = null
                                if (isRecording) {
                                    val wavBytes = audioManager.stopRecordingAndGetWav()
                                    if (wavBytes.isEmpty()) {
                                        shortNotice = Translations.uiText("recording_too_short", language)
                                    } else {
                                        onEvaluateSpeech(activePhrase, wavBytes)
                                    }
                                } else {
                                    audioManager.stopSpeaking()
                                    onResetSpeaking()
                                    val started = audioManager.startRecording(scope)
                                    if (!started) {
                                        haptics.error()
                                        shortNotice = Translations.uiText("mic_init_failed", language)
                                    }
                                }
                            },
                            testTag = "speaking_record_button"
                        )
                    }
                }

                if (!shortNotice.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = shortNotice.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            // Gemini Audio Feedback Result
            item {
                when (speakingState) {
                    SpeakingAnalysisState.Idle -> Unit
                    SpeakingAnalysisState.Analyzing -> {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(26.dp))
                                Text(
                                    text = Translations.uiText("analyzing_audio", language),
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }

                    is SpeakingAnalysisState.Error -> {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = speakingState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }

                    is SpeakingAnalysisState.Success -> {
                        val fb = speakingState.feedback
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 3.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(22.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = Translations.uiText("pronunciation_score", language),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    EnglishText(
                                        text = "${fb.score}/100",
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (fb.score >= 75) SuccessGreen else GoldAccent
                                    )
                                }

                                if (fb.phoneticTip.isNotBlank()) {
                                    LtrContainer {
                                        EnglishText(
                                            text = fb.phoneticTip,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Text(
                                    text = Translations.uiText("mispronounced_sounds", language),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                if (fb.mispronouncedSounds.isEmpty()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = SuccessGreen,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = Translations.uiText("no_mispronounced", language),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = SuccessGreen
                                        )
                                    }
                                } else {
                                    LtrContainer(modifier = Modifier.fillMaxWidth()) {
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            fb.mispronouncedSounds.forEach { sound ->
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(ErrorRed.copy(alpha = 0.12f))
                                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                                ) {
                                                    EnglishText(
                                                        text = sound,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = ErrorRed
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Text(
                                    text = Translations.uiText("coach_advice", language),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = fb.advice,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    }
                }
            }

            // Recent Speaking Attempts History
            if (historyState is UiState.Success && historyState.data.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = Translations.uiText("recent_speaking_history", language),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                items(historyState.data, key = { it.id.ifBlank { it.promptText + it.score } }) { attempt ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                EnglishText(
                                    text = attempt.promptText,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                EnglishText(
                                    text = "${attempt.score}/100",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (attempt.score >= 75) SuccessGreen else GoldAccent
                                )
                            }
                            Text(
                                text = attempt.advice,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
