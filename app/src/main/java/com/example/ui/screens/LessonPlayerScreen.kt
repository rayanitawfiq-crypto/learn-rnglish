package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.SpeechAudioManager
import com.example.audio.rememberHapticsManager
import com.example.data.CurriculumData
import com.example.data.Translations
import com.example.model.CefrLevel
import com.example.model.ListeningExercise
import com.example.model.MeaningExercise
import com.example.model.NativeLanguage
import com.example.model.PictureChoiceExercise
import com.example.model.SentenceBuildingExercise
import com.example.model.SpeakingExercise
import com.example.model.SpellingExercise
import com.example.ui.components.AnimatedAudioWaveform
import com.example.ui.components.AudioPlayRow
import com.example.ui.components.EnglishText
import com.example.ui.components.ExerciseCompanionIllustration
import com.example.ui.components.LtrContainer
import com.example.ui.components.PictureVocabArtwork
import com.example.ui.components.TactileButton
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.BluePrimaryDark
import com.example.ui.theme.ErrorContainerLight
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedShadow
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.SkySecondary
import com.example.ui.theme.SuccessContainerLight
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenShadow
import com.example.viewmodel.SpeakingAnalysisState

@Composable
fun LessonPlayerScreen(
    lessonId: String,
    language: NativeLanguage,
    audioManager: SpeechAudioManager,
    speakingState: SpeakingAnalysisState,
    onEvaluateSpeech: (targetPhrase: String, wavBytes: ByteArray) -> Unit,
    onResetSpeaking: () -> Unit,
    onLessonFinished: (unitId: String, level: CefrLevel, scorePercent: Int, xpEarned: Int) -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    val haptics = rememberHapticsManager()
    val lesson = remember(lessonId) { CurriculumData.findLesson(lessonId) }
    if (lesson == null) {
        onClose()
        return
    }

    val startTimeMs by remember(lessonId) { mutableLongStateOf(System.currentTimeMillis()) }
    var elapsedSeconds by remember { mutableIntStateOf(45) }

    var currentIndex by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var checked by remember { mutableStateOf(false) }
    var isCurrentCorrect by remember { mutableStateOf(false) }
    var lessonCompleted by remember { mutableStateOf(false) }

    var selectedChoice by remember(currentIndex) { mutableStateOf<String?>(null) }
    val selectedLetters = remember(currentIndex) { mutableStateListOf<Pair<Int, Char>>() }
    val selectedWords = remember(currentIndex) { mutableStateListOf<Pair<Int, String>>() }

    val exercise = lesson.exercises.getOrNull(currentIndex)
    val isSpeakingAudio by audioManager.isSpeaking.collectAsStateWithLifecycle()

    LaunchedEffect(currentIndex) {
        onResetSpeaking()
        if (
            exercise is ListeningExercise ||
            exercise is SpeakingExercise ||
            exercise is PictureChoiceExercise ||
            (exercise is MeaningExercise && exercise.askEnglishToNative)
        ) {
            audioManager.speak(exercise.englishTarget, slow = false)
        }
    }

    LaunchedEffect(checked, currentIndex) {
        if (checked && (exercise is SpellingExercise || exercise is SentenceBuildingExercise)) {
            kotlinx.coroutines.delay(340L)
            audioManager.speak(exercise.englishTarget, slow = false)
        }
    }

    if (lessonCompleted || exercise == null) {
        val accuracy = ((correctCount.toFloat() / lesson.exercises.size.coerceAtLeast(1)) * 100).toInt()
            .coerceIn(0, 100)
        val stars = when {
            accuracy >= 90 -> 3
            accuracy >= 65 -> 2
            else -> 1
        }
        LessonCompleteCelebration(
            language = language,
            elapsedSeconds = elapsedSeconds,
            accuracyPercent = accuracy,
            xpEarned = lesson.xpReward,
            stars = stars,
            onClaimXp = {
                onLessonFinished(lesson.unitId, lesson.level, accuracy, lesson.xpReward)
            }
        )
        return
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
        ) {
            // Top bar with Close + Progress bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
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
                        .testTag("lesson_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close lesson"
                    )
                }

                LinearProgressIndicator(
                    progress = {
                        (currentIndex + if (checked) 1 else 0).toFloat() / lesson.exercises.size.toFloat()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(14.dp)
                        .clip(RoundedCornerShape(10.dp)),
                    color = BluePrimary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                EnglishText(
                    text = "${currentIndex + 1}/${lesson.exercises.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Active Exercise Content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (exercise is PictureChoiceExercise && exercise.isNewWord) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFFA855F7),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = Translations.uiText("new_word_badge", language),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFA855F7)
                        )
                    }
                }

                Text(
                    text = Translations.uiText(exercise.promptKey, language),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold
                )

                when (exercise) {
                    is PictureChoiceExercise -> PictureChoiceExerciseView(
                        exercise = exercise,
                        language = language,
                        audioManager = audioManager,
                        selectedOptionId = selectedChoice,
                        checked = checked,
                        onSelect = {
                            if (!checked) {
                                haptics.choicePick()
                                selectedChoice = it
                            }
                        }
                    )

                    is MeaningExercise -> MeaningExerciseView(
                        exercise = exercise,
                        language = language,
                        audioManager = audioManager,
                        isSpeaking = isSpeakingAudio,
                        selectedOption = selectedChoice,
                        checked = checked,
                        onSelect = {
                            if (!checked) {
                                haptics.choicePick()
                                selectedChoice = it
                            }
                        }
                    )

                    is ListeningExercise -> ListeningExerciseView(
                        exercise = exercise,
                        language = language,
                        audioManager = audioManager,
                        isSpeaking = isSpeakingAudio,
                        selectedWord = selectedChoice,
                        checked = checked,
                        onSelect = {
                            if (!checked) {
                                haptics.choicePick()
                                selectedChoice = it
                            }
                        }
                    )

                    is SpellingExercise -> SpellingExerciseView(
                        exercise = exercise,
                        language = language,
                        audioManager = audioManager,
                        isSpeaking = isSpeakingAudio,
                        selectedLetters = selectedLetters,
                        checked = checked
                    )

                    is SentenceBuildingExercise -> SentenceBuildingExerciseView(
                        exercise = exercise,
                        language = language,
                        audioManager = audioManager,
                        isSpeaking = isSpeakingAudio,
                        selectedWords = selectedWords,
                        checked = checked
                    )

                    is SpeakingExercise -> SpeakingExerciseView(
                        exercise = exercise,
                        language = language,
                        audioManager = audioManager,
                        isSpeaking = isSpeakingAudio,
                        speakingState = speakingState,
                        onEvaluateSpeech = onEvaluateSpeech
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
            }

            // Bottom Action & Duolingo Feedback Sheet
            if (exercise is SpeakingExercise) {
                val canAdvance = speakingState is SpeakingAnalysisState.Success
                if (speakingState is SpeakingAnalysisState.Success) {
                    val score = speakingState.feedback.score
                    LaunchedEffect(score) {
                        if (!checked) {
                            checked = true
                            isCurrentCorrect = score >= 55
                            if (isCurrentCorrect) {
                                correctCount++
                                haptics.success()
                            } else {
                                haptics.error()
                            }
                        }
                    }
                }
                Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                    TactileButton(
                        text = Translations.uiText("continue_btn", language),
                        enabled = canAdvance,
                        onClick = {
                            if (currentIndex + 1 < lesson.exercises.size) {
                                checked = false
                                isCurrentCorrect = false
                                currentIndex++
                            } else {
                                elapsedSeconds = ((System.currentTimeMillis() - startTimeMs) / 1000L).toInt()
                                lessonCompleted = true
                            }
                        },
                        testTag = "lesson_speaking_continue"
                    )
                }
            } else {
                val hasAnswer = when (exercise) {
                    is PictureChoiceExercise, is MeaningExercise, is ListeningExercise -> selectedChoice != null
                    is SpellingExercise -> selectedLetters.isNotEmpty()
                    is SentenceBuildingExercise -> selectedWords.isNotEmpty()
                    is SpeakingExercise -> true
                }

                if (checked) {
                    val answerDisplay = when (exercise) {
                        is PictureChoiceExercise -> {
                            val opt = exercise.options.firstOrNull { it.id == exercise.correctOptionId }
                            if (opt != null) Translations.contentText(opt.labelKey, language) else exercise.englishTarget
                        }
                        is MeaningExercise -> if (exercise.askEnglishToNative) {
                            Translations.contentText(exercise.correctOptionKey, language)
                        } else {
                            exercise.correctEnglishOption
                        }
                        is ListeningExercise -> exercise.correctWord
                        is SpellingExercise -> exercise.englishTarget
                        is SentenceBuildingExercise -> exercise.englishTarget
                        is SpeakingExercise -> exercise.englishTarget
                    }

                    AnimatedVisibility(
                        visible = true,
                        enter = slideInVertically { it / 2 } + fadeIn()
                    ) {
                        Surface(
                            color = if (isCurrentCorrect) {
                                SuccessGreen.copy(alpha = 0.16f)
                            } else {
                                ErrorRed.copy(alpha = 0.16f)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isCurrentCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                        contentDescription = null,
                                        tint = if (isCurrentCorrect) SuccessGreen else ErrorRed,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Column {
                                        Text(
                                            text = if (isCurrentCorrect) {
                                                Translations.uiText("correct_title", language)
                                            } else {
                                                Translations.uiText("incorrect_title", language)
                                            },
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isCurrentCorrect) SuccessGreen else ErrorRed
                                        )
                                        if (!isCurrentCorrect) {
                                            Text(
                                                text = answerDisplay,
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = ErrorRed
                                            )
                                        }
                                    }
                                }

                                TactileButton(
                                    text = Translations.uiText("continue_btn", language),
                                    onClick = {
                                        if (currentIndex + 1 < lesson.exercises.size) {
                                            checked = false
                                            isCurrentCorrect = false
                                            currentIndex++
                                        } else {
                                            elapsedSeconds = ((System.currentTimeMillis() - startTimeMs) / 1000L).toInt()
                                            lessonCompleted = true
                                        }
                                    },
                                    containerColor = if (isCurrentCorrect) SuccessGreen else ErrorRed,
                                    shadowColor = if (isCurrentCorrect) SuccessGreenShadow else ErrorRedShadow,
                                    testTag = "lesson_continue_button"
                                )
                            }
                        }
                    }
                } else {
                    Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                        TactileButton(
                            text = Translations.uiText("check_answer", language),
                            enabled = hasAnswer,
                            onClick = {
                                val correct = when (exercise) {
                                    is PictureChoiceExercise -> selectedChoice == exercise.correctOptionId
                                    is MeaningExercise -> if (exercise.askEnglishToNative) {
                                        selectedChoice == exercise.correctOptionKey
                                    } else {
                                        selectedChoice == exercise.correctEnglishOption
                                    }
                                    is ListeningExercise -> selectedChoice == exercise.correctWord
                                    is SpellingExercise ->
                                        selectedLetters.joinToString("") { it.second.toString() }
                                            .equals(exercise.englishTarget, ignoreCase = true)
                                    is SentenceBuildingExercise ->
                                        selectedWords.joinToString(" ") { it.second }
                                            .equals(exercise.englishTarget, ignoreCase = true)
                                    is SpeakingExercise -> true
                                }
                                isCurrentCorrect = correct
                                if (correct) {
                                    correctCount++
                                    haptics.success()
                                } else {
                                    haptics.error()
                                }
                                checked = true
                            },
                            testTag = "lesson_check_button"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PictureChoiceExerciseView(
    exercise: PictureChoiceExercise,
    language: NativeLanguage,
    audioManager: SpeechAudioManager,
    selectedOptionId: String?,
    checked: Boolean,
    onSelect: (String) -> Unit
) {
    val haptics = rememberHapticsManager()

    // Speaker tile + English word matching IMG_0219
    LtrContainer(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                onClick = {
                    haptics.tap()
                    audioManager.speak(exercise.englishTarget, slow = false)
                },
                shape = RoundedCornerShape(14.dp),
                color = SkySecondary,
                shadowElevation = 4.dp,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.VolumeUp,
                        contentDescription = "Listen",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            EnglishText(
                text = exercise.englishTarget,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }

    // 2x2 Picture Choice Grid matching IMG_0219/0220
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        exercise.options.chunked(2).forEach { rowOptions ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowOptions.forEach { option ->
                    val isSelected = selectedOptionId == option.id
                    val borderColor = when {
                        checked && option.id == exercise.correctOptionId -> SuccessGreen
                        checked && isSelected -> ErrorRed
                        isSelected -> SkySecondary
                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        else MaterialTheme.colorScheme.surface,
                        tonalElevation = if (isSelected) 3.dp else 1.dp,
                        modifier = Modifier
                            .weight(1f)
                            .border(
                                width = if (isSelected || checked) 2.5.dp else 1.5.dp,
                                color = borderColor,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(enabled = !checked) { onSelect(option.id) }
                            .testTag("picture_option_${option.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 18.dp, horizontal = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PictureVocabArtwork(kind = option.visual, size = 88.dp)
                            Text(
                                text = Translations.contentText(option.labelKey, language),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MeaningExerciseView(
    exercise: MeaningExercise,
    language: NativeLanguage,
    audioManager: SpeechAudioManager,
    isSpeaking: Boolean,
    selectedOption: String?,
    checked: Boolean,
    onSelect: (String) -> Unit
) {
    if (!exercise.askEnglishToNative && exercise.englishOptions.isNotEmpty()) {
        // Character + speech bubble matching IMG_0222!
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ExerciseCompanionIllustration(size = 86.dp, variant = 1)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .weight(1f)
                    .border(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
            ) {
                Text(
                    text = Translations.contentText(exercise.englishTarget, language),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
                )
            }
        }

        exercise.englishOptions.forEach { optionEng ->
            val isSelected = selectedOption == optionEng
            val borderColor = when {
                checked && optionEng == exercise.correctEnglishOption -> SuccessGreen
                checked && isSelected -> ErrorRed
                isSelected -> SkySecondary
                else -> MaterialTheme.colorScheme.outline
            }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(if (isSelected || checked) 2.5.dp else 1.5.dp, borderColor, RoundedCornerShape(18.dp))
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(enabled = !checked) {
                        audioManager.speak(optionEng, slow = false)
                        onSelect(optionEng)
                    }
                    .testTag("meaning_option_$optionEng")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    EnglishText(
                        text = optionEng,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        return
    }

    // Standard English -> Native Meaning
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
    ) {
        LtrContainer(modifier = Modifier.padding(18.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                EnglishText(
                    text = exercise.englishTarget,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                AudioPlayRow(
                    onPlayNormal = { audioManager.speak(exercise.englishTarget, slow = false) },
                    onPlaySlow = { audioManager.speak(exercise.englishTarget, slow = true) },
                    normalLabel = Translations.uiText("tap_listen", language),
                    slowLabel = Translations.uiText("tap_slow", language),
                    isSpeaking = isSpeaking
                )
            }
        }
    }

    exercise.optionsKeys.forEach { optionKey ->
        val isSelected = selectedOption == optionKey
        val borderColor = when {
            checked && optionKey == exercise.correctOptionKey -> SuccessGreen
            checked && isSelected -> ErrorRed
            isSelected -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.outline
        }
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .border(if (isSelected || checked) 2.5.dp else 1.5.dp, borderColor, RoundedCornerShape(18.dp))
                .clip(RoundedCornerShape(18.dp))
                .clickable(enabled = !checked) { onSelect(optionKey) }
                .testTag("meaning_option_$optionKey")
        ) {
            Text(
                text = Translations.contentText(optionKey, language),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(18.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ListeningExerciseView(
    exercise: ListeningExercise,
    language: NativeLanguage,
    audioManager: SpeechAudioManager,
    isSpeaking: Boolean,
    selectedWord: String?,
    checked: Boolean,
    onSelect: (String) -> Unit
) {
    val haptics = rememberHapticsManager()

    // Character + animated audio waveform bubble matching IMG_0224
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ExerciseCompanionIllustration(size = 86.dp, variant = 0)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                onClick = {
                    haptics.tap()
                    audioManager.speak(exercise.englishTarget, slow = false)
                },
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.5.dp,
                        if (isSpeaking) SkySecondary else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                        RoundedCornerShape(18.dp)
                    )
            ) {
                LtrContainer(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VolumeUp,
                            contentDescription = "Listen",
                            tint = SkySecondary,
                            modifier = Modifier.size(28.dp)
                        )
                        AnimatedAudioWaveform(
                            isPlaying = isSpeaking,
                            barColor = SkySecondary
                        )
                    }
                }
            }

            Surface(
                onClick = {
                    haptics.tap()
                    audioManager.speak(exercise.englishTarget, slow = true)
                },
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                modifier = Modifier.testTag("audio_play_slow_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(text = "🐢")
                    Text(
                        text = Translations.uiText("tap_slow", language),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }

    // Sentence blank preview
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        LtrContainer(modifier = Modifier.padding(16.dp)) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (exercise.sentencePrefix.isNotBlank()) {
                    EnglishText(
                        text = exercise.sentencePrefix,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                }
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 96.dp, minHeight = 42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    EnglishText(
                        text = selectedWord ?: "_____",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (exercise.sentenceSuffix.isNotBlank()) {
                    EnglishText(
                        text = exercise.sentenceSuffix,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                }
            }
        }
    }

    LtrContainer(modifier = Modifier.fillMaxWidth()) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            exercise.wordChoices.forEach { word ->
                val isSelected = selectedWord == word
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .border(
                            1.5.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            RoundedCornerShape(16.dp)
                        )
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(enabled = !checked) { onSelect(word) }
                        .testTag("listen_word_$word")
                ) {
                    EnglishText(
                        text = word,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SpellingExerciseView(
    exercise: SpellingExercise,
    language: NativeLanguage,
    audioManager: SpeechAudioManager,
    isSpeaking: Boolean,
    selectedLetters: MutableList<Pair<Int, Char>>,
    checked: Boolean
) {
    val haptics = rememberHapticsManager()
    val scrambledBank = remember(exercise.id) {
        val letters = exercise.englishTarget.uppercase().toList()
        val extra = listOf('A', 'E', 'I', 'O', 'R', 'S', 'T').filterNot { it in letters }.take(2)
        (letters + extra).shuffled()
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = Translations.contentText(exercise.meaningKey, language),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            AudioPlayRow(
                onPlayNormal = { audioManager.speak(exercise.englishTarget, slow = false) },
                onPlaySlow = { audioManager.speak(exercise.englishTarget, slow = true) },
                normalLabel = Translations.uiText("tap_listen", language),
                slowLabel = Translations.uiText("tap_slow", language),
                isSpeaking = isSpeaking
            )
            EnglishText(
                text = exercise.hint,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = Translations.uiText("type_or_tap_letters", language),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        TextButton(
            onClick = {
                haptics.tap()
                if (!checked) selectedLetters.clear()
            },
            enabled = !checked && selectedLetters.isNotEmpty()
        ) {
            Text(Translations.uiText("clear_btn", language))
        }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 64.dp)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                selectedLetters.forEachIndexed { idx, pair ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 44.dp, minHeight = 48.dp)
                            .clickable(enabled = !checked) {
                                haptics.choicePick()
                                selectedLetters.removeAt(idx)
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                            EnglishText(
                                text = pair.second.toString(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            scrambledBank.forEachIndexed { index, ch ->
                val used = selectedLetters.any { it.first == index }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (used) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 50.dp)
                        .border(
                            1.5.dp,
                            if (used) Color.Transparent else MaterialTheme.colorScheme.outline,
                            RoundedCornerShape(14.dp)
                        )
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = !checked && !used) {
                            haptics.choicePick()
                            selectedLetters.add(index to ch)
                        }
                        .testTag("spell_letter_$index")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                        EnglishText(
                            text = ch.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (used) Color.Transparent else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SentenceBuildingExerciseView(
    exercise: SentenceBuildingExercise,
    language: NativeLanguage,
    audioManager: SpeechAudioManager,
    isSpeaking: Boolean,
    selectedWords: MutableList<Pair<Int, String>>,
    checked: Boolean
) {
    val haptics = rememberHapticsManager()
    val wordBank = remember(exercise.id) {
        val targetTokens = exercise.englishTarget.split(" ").filter { it.isNotBlank() }
        (targetTokens + exercise.distractorWords).shuffled()
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ExerciseCompanionIllustration(size = 82.dp, variant = 1)
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .weight(1f)
                .border(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = Translations.contentText(exercise.meaningKey, language),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                AudioPlayRow(
                    onPlayNormal = { audioManager.speak(exercise.englishTarget, slow = false) },
                    onPlaySlow = { audioManager.speak(exercise.englishTarget, slow = true) },
                    normalLabel = Translations.uiText("tap_listen", language),
                    slowLabel = Translations.uiText("tap_slow", language),
                    isSpeaking = isSpeaking
                )
            }
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = Translations.uiText("tap_words_sentence", language),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        TextButton(
            onClick = {
                haptics.tap()
                if (!checked) selectedWords.clear()
            },
            enabled = !checked && selectedWords.isNotEmpty()
        ) {
            Text(Translations.uiText("clear_btn", language))
        }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 72.dp)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                selectedWords.forEachIndexed { idx, pair ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .clickable(enabled = !checked) {
                                haptics.choicePick()
                                selectedWords.removeAt(idx)
                            }
                    ) {
                        EnglishText(
                            text = pair.second,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            wordBank.forEachIndexed { idx, word ->
                val used = selectedWords.any { it.first == idx }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (used) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .border(
                            1.5.dp,
                            if (used) Color.Transparent else MaterialTheme.colorScheme.outline,
                            RoundedCornerShape(14.dp)
                        )
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = !checked && !used) {
                            haptics.choicePick()
                            selectedWords.add(idx to word)
                        }
                        .testTag("sentence_word_$idx")
                ) {
                    EnglishText(
                        text = word,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (used) Color.Transparent else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SpeakingExerciseView(
    exercise: SpeakingExercise,
    language: NativeLanguage,
    audioManager: SpeechAudioManager,
    isSpeaking: Boolean,
    speakingState: SpeakingAnalysisState,
    onEvaluateSpeech: (targetPhrase: String, wavBytes: ByteArray) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = rememberHapticsManager()
    val isRecording by audioManager.isRecording.collectAsStateWithLifecycle()
    val amplitude by audioManager.amplitude.collectAsStateWithLifecycle()
    var shortNotice by remember(exercise.id) { mutableStateOf<String?>(null) }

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
                        text = exercise.englishTarget,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    EnglishText(
                        text = exercise.phoneticGuide,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = Translations.contentText(exercise.meaningKey, language),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            AudioPlayRow(
                onPlayNormal = { audioManager.speak(exercise.englishTarget, slow = false) },
                onPlaySlow = { audioManager.speak(exercise.englishTarget, slow = true) },
                normalLabel = Translations.uiText("tap_listen", language),
                slowLabel = Translations.uiText("tap_slow", language),
                isSpeaking = isSpeaking
            )
        }
    }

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
                    testTag = "lesson_grant_mic_button"
                )
            }
        }
    } else {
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
            shadowColor = if (isRecording) ErrorRedShadow else BluePrimaryDark,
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
                        haptics.error()
                        shortNotice = Translations.uiText("recording_too_short", language)
                    } else {
                        onEvaluateSpeech(exercise.englishTarget, wavBytes)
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
            testTag = "lesson_record_button"
        )
    }

    if (!shortNotice.isNullOrBlank()) {
        Text(
            text = shortNotice.orEmpty(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error
        )
    }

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
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(20.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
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
