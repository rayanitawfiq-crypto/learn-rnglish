package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.audio.SpeechAudioManager
import com.example.audio.rememberHapticsManager
import com.example.data.CurriculumData
import com.example.data.Translations
import com.example.model.CefrLevel
import com.example.model.NativeLanguage
import com.example.ui.components.AudioPlayRow
import com.example.ui.components.EnglishText
import com.example.ui.components.LtrContainer
import com.example.ui.components.TactileButton
import com.example.ui.theme.GoldAccent

@Composable
fun PlacementTestScreen(
    language: NativeLanguage,
    audioManager: SpeechAudioManager,
    onCompletePlacement: (level: CefrLevel, bonusXp: Int) -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    val haptics = rememberHapticsManager()
    val questions = CurriculumData.placementQuestions
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOptionId by remember { mutableStateOf<String?>(null) }
    var correctCount by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(currentIndex, finished) {
        if (!finished) {
            val currentPrompt = questions.getOrNull(currentIndex)?.englishPrompt.orEmpty()
            if (currentPrompt.isNotBlank() && !currentPrompt.contains("___")) {
                audioManager.speak(currentPrompt, slow = false)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.Center)
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconButton(
                    onClick = {
                        haptics.tap()
                        onClose()
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("placement_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close"
                    )
                }

                LinearProgressIndicator(
                    progress = {
                        if (finished) 1f else (currentIndex + 1).toFloat() / questions.size.toFloat()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(12.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                TextButton(
                    onClick = {
                        haptics.tap()
                        onCompletePlacement(CefrLevel.A1, 10)
                    },
                    modifier = Modifier.testTag("placement_skip_button")
                ) {
                    Text(
                        text = Translations.uiText("skip_placement", language),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            if (finished) {
                val placedLevel = CurriculumData.evaluatePlacementLevel(correctCount)
                val bonusXp = 20 + correctCount * 10
                val levelKey = "level_${placedLevel.code.lowercase()}"

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(GoldAccent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(56.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = Translations.uiText("placement_result_title", language),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = Translations.uiText(levelKey, language),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = Translations.uiText("placement_result_desc", language),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    EnglishText(
                        text = "$correctCount / ${questions.size} • +$bonusXp ${Translations.uiText("xp_label", language)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    TactileButton(
                        text = Translations.uiText("continue_btn", language),
                        onClick = { onCompletePlacement(placedLevel, bonusXp) },
                        testTag = "placement_finish_button"
                    )
                }
            } else {
                val q = questions[currentIndex]

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        EnglishText(
                            text = "${q.targetLevel.code} • ${currentIndex + 1}/${questions.size}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Text(
                        text = Translations.contentText(q.questionKey, language),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    if (q.englishPrompt.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            LtrContainer(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    EnglishText(
                                        text = q.englishPrompt,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    AudioPlayRow(
                                        onPlayNormal = { audioManager.speak(q.englishPrompt, slow = false) },
                                        onPlaySlow = { audioManager.speak(q.englishPrompt, slow = true) },
                                        normalLabel = Translations.uiText("tap_listen", language),
                                        slowLabel = Translations.uiText("tap_slow", language)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    q.options.forEach { option ->
                        val isSelected = selectedOptionId == option.id
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            tonalElevation = if (isSelected) 3.dp else 1.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline,
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .clip(RoundedCornerShape(18.dp))
                                .clickable {
                                    haptics.choicePick()
                                    if (!option.englishText.isNullOrBlank()) {
                                        audioManager.speak(option.englishText, slow = false)
                                    }
                                    selectedOptionId = option.id
                                }
                                .testTag("placement_option_${option.id}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp)
                            ) {
                                if (option.englishText != null) {
                                    EnglishText(
                                        text = option.englishText,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                } else if (option.translationKey != null) {
                                    Text(
                                        text = Translations.contentText(option.translationKey, language),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                TactileButton(
                    text = Translations.uiText("continue_btn", language),
                    enabled = selectedOptionId != null,
                    onClick = {
                        if (selectedOptionId == q.correctOptionId) {
                            correctCount++
                            haptics.success()
                        } else {
                            haptics.tap()
                        }
                        selectedOptionId = null
                        if (currentIndex + 1 < questions.size) {
                            currentIndex++
                        } else {
                            haptics.celebrate()
                            finished = true
                        }
                    },
                    testTag = "placement_next_button"
                )
            }
        }
    }
}
