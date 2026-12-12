package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.audio.SpeechAudioManager
import com.example.audio.rememberHapticsManager
import com.example.data.CurriculumData
import com.example.data.Translations
import com.example.model.CefrLevel
import com.example.model.ExerciseType
import com.example.model.LessonDefinition
import com.example.model.LessonProgress
import com.example.model.NativeLanguage
import com.example.model.UnitDefinition
import com.example.model.UserProfile
import com.example.ui.components.AnimatedOwlFace
import com.example.ui.components.EnglishText
import com.example.ui.components.StarRatingRow
import com.example.ui.components.TactileButton
import com.example.ui.components.TreasureChestIllustration
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.BluePrimaryDark
import com.example.ui.theme.SkySecondary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenShadow
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearningPathScreen(
    profile: UserProfile,
    lessonProgressMap: Map<String, LessonProgress>,
    audioManager: SpeechAudioManager,
    onStartPlacementTest: () -> Unit,
    onStartLesson: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val language = profile.languageEnum()
    val currentLevel = profile.levelEnum()
    val haptics = rememberHapticsManager()
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    var selectedLevel by remember(currentLevel) { mutableStateOf(currentLevel) }
    var showGuidebook by remember { mutableStateOf(false) }
    var showChestDialog by remember { mutableStateOf(false) }

    val activeUnit = remember(selectedLevel) {
        CurriculumData.units.firstOrNull { it.level == selectedLevel }
            ?: CurriculumData.units.firstOrNull { it.isPlayableNow }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 0. Level Selector Bar (A0 -> C1 all playable)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = Translations.uiText("select_level_hint", language),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(CefrLevel.entries, key = { it.code }) { level ->
                            val unit = CurriculumData.units.firstOrNull { it.level == level }
                            val completedLessons = unit?.lessons?.count {
                                (lessonProgressMap[it.id]?.stars ?: 0L) > 0L
                            } ?: 0
                            val totalLessons = unit?.lessons?.size ?: 0
                            val allDone = totalLessons > 0 && completedLessons == totalLessons
                            val isSelected = level == selectedLevel
                            val isUserCurrent = level == currentLevel

                            Surface(
                                onClick = {
                                    haptics.choicePick()
                                    selectedLevel = level
                                },
                                shape = RoundedCornerShape(16.dp),
                                color = when {
                                    isSelected -> BluePrimary
                                    allDone -> SuccessGreen.copy(alpha = 0.14f)
                                    else -> MaterialTheme.colorScheme.surface
                                },
                                tonalElevation = if (isSelected) 4.dp else 1.dp,
                                modifier = Modifier
                                    .border(
                                        width = if (isSelected || isUserCurrent) 2.dp else 1.dp,
                                        color = when {
                                            isSelected -> BluePrimaryDark
                                            isUserCurrent -> BluePrimary.copy(alpha = 0.7f)
                                            allDone -> SuccessGreen.copy(alpha = 0.6f)
                                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                                        },
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .testTag("level_chip_${level.code.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    EnglishText(
                                        text = level.code,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (allDone) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = if (isSelected) Color.White else SuccessGreen,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    } else if (totalLessons > 0 && completedLessons > 0) {
                                        EnglishText(
                                            text = "$completedLessons/$totalLessons",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.White.copy(alpha = 0.9f)
                                            else MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 1. Duolingo-style Unit Colored Header Banner + Guidebook icon
            if (activeUnit != null) {
                item {
                    DuolingoUnitBanner(
                        unit = activeUnit,
                        language = language,
                        onOpenGuidebook = {
                            haptics.heavyButton()
                            showGuidebook = true
                        }
                    )
                }

                // 2. Winding Duolingo Stepping Stone Path for selected CEFR Unit
                item {
                    WindingPathBody(
                        unit = activeUnit,
                        language = language,
                        lessonProgressMap = lessonProgressMap,
                        onStartLesson = onStartLesson,
                        onChestClick = {
                            haptics.celebrate()
                            showChestDialog = true
                        }
                    )
                }
            }

            // 3. Placement Test Banner Card
            item {
                PlacementTestBannerCard(
                    currentLevel = currentLevel,
                    placementCompleted = profile.placementCompleted,
                    language = language,
                    onClick = onStartPlacementTest
                )
            }

            // 4. All CEFR Levels Roadmap (tap any level to jump straight to its lessons)
            items(
                CurriculumData.units.filter { it.level != selectedLevel },
                key = { it.id }
            ) { unit ->
                val doneCount = unit.lessons.count { (lessonProgressMap[it.id]?.stars ?: 0L) > 0L }
                LevelUnitOverviewCard(
                    unit = unit,
                    isUserLevel = unit.level == currentLevel,
                    completedLessons = doneCount,
                    totalLessons = unit.lessons.size,
                    language = language,
                    onClick = {
                        haptics.choicePick()
                        selectedLevel = unit.level
                        scope.launch { listState.animateScrollToItem(0) }
                    }
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showGuidebook) {
        val guidebookPhrases = remember {
            listOf(
                "Tea or coffee?" to "w_tea_or_coffee",
                "Good morning" to "w_good_morning",
                "Thank you" to "w_thank_you",
                "Please" to "w_please",
                "My name is Azad." to "w_my_name_is",
                "Nice to meet you." to "w_nice_to_meet_you",
                "How are you?" to "w_how_are_you",
                "I am from Kurdistan." to "w_i_am_from_kurdistan"
            )
        }
        ModalBottomSheet(onDismissRequest = { showGuidebook = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = Translations.uiText("guidebook_title", language),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = Translations.uiText("guidebook_desc", language),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                guidebookPhrases.forEach { (eng, key) ->
                    Surface(
                        onClick = {
                            haptics.tap()
                            audioManager.speak(eng, slow = false)
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                EnglishText(
                                    text = eng,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = Translations.contentText(key, language),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.VolumeUp,
                                contentDescription = "Listen",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }

    if (showChestDialog) {
        AlertDialog(
            onDismissRequest = { showChestDialog = false },
            icon = { TreasureChestIllustration(unlocked = true, claimed = false, size = 68.dp) },
            title = {
                Text(
                    text = Translations.uiText("chest_title", language),
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    text = Translations.uiText("chest_desc", language),
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        haptics.tap()
                        showChestDialog = false
                    }
                ) {
                    Text(Translations.uiText("continue_btn", language))
                }
            }
        )
    }
}

@Composable
private fun DuolingoUnitBanner(
    unit: UnitDefinition,
    language: NativeLanguage,
    onOpenGuidebook: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(BluePrimary, BluePrimaryDark)))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "${unit.level.code} • ${Translations.uiText("unit_active_badge", language)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.86f),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = Translations.contentText(unit.titleKey, language),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Text(
                    text = Translations.contentText(unit.descriptionKey, language),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }

            Box(
                modifier = Modifier
                    .width(1.5.dp)
                    .height(68.dp)
                    .background(Color.White.copy(alpha = 0.25f))
            )

            Box(
                modifier = Modifier
                    .clickable(onClick = onOpenGuidebook)
                    .padding(horizontal = 18.dp, vertical = 22.dp)
                    .testTag("unit_guidebook_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                    contentDescription = Translations.uiText("guidebook_title", language),
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
    }
}

@Composable
private fun WindingPathBody(
    unit: UnitDefinition,
    language: NativeLanguage,
    lessonProgressMap: Map<String, LessonProgress>,
    onStartLesson: (String) -> Unit,
    onChestClick: () -> Unit
) {
    val firstUncompletedId = unit.lessons.firstOrNull { lesson ->
        (lessonProgressMap[lesson.id]?.stars ?: 0L) <= 0L
    }?.id ?: unit.lessons.firstOrNull()?.id

    val completedCount = unit.lessons.count { (lessonProgressMap[it.id]?.stars ?: 0L) > 0L }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        unit.lessons.forEachIndexed { index, lesson ->
            val progress = lessonProgressMap[lesson.id]
            val isCurrent = lesson.id == firstUncompletedId
            val offsetDp = when (index % 4) {
                0 -> 0.dp
                1 -> 44.dp
                2 -> 0.dp
                else -> (-44).dp
            }

            if (index == 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AnimatedOwlFace(size = 86.dp)
                        StarRatingRow(stars = completedCount.coerceIn(0, 3), starSize = 20.dp)
                    }
                    SteppingStoneLessonNode(
                        lesson = lesson,
                        progress = progress,
                        isCurrentActive = isCurrent,
                        language = language,
                        horizontalOffset = 0.dp,
                        onClick = { onStartLesson(lesson.id) }
                    )
                }
            } else {
                SteppingStoneLessonNode(
                    lesson = lesson,
                    progress = progress,
                    isCurrentActive = isCurrent,
                    language = language,
                    horizontalOffset = offsetDp,
                    onClick = { onStartLesson(lesson.id) }
                )
            }

            if (index == 1 && unit.lessons.size >= 2) {
                Box(
                    modifier = Modifier
                        .offset(x = (-32).dp)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(onClick = onChestClick)
                        .padding(6.dp)
                        .testTag("path_treasure_chest"),
                    contentAlignment = Alignment.Center
                ) {
                    TreasureChestIllustration(
                        unlocked = completedCount >= 2,
                        claimed = false,
                        size = 76.dp
                    )
                }
            }
        }
    }
}

@Composable
private fun SteppingStoneLessonNode(
    lesson: LessonDefinition,
    progress: LessonProgress?,
    isCurrentActive: Boolean,
    language: NativeLanguage,
    horizontalOffset: Dp,
    onClick: () -> Unit
) {
    val haptics = rememberHapticsManager()
    val completed = progress != null && progress.stars > 0
    val stars = (progress?.stars ?: 0L).toInt().coerceIn(0, 3)
    val isSpeakingLesson = lesson.exercises.any { it.type == ExerciseType.SPEAKING }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed) 5.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "nodePress"
    )

    val pulseTransition = rememberInfiniteTransition(label = "activeRing")
    val ringScale by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ringScale"
    )
    val tooltipBob by pulseTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tooltipBob"
    )

    val faceColor = when {
        completed -> SuccessGreen
        isCurrentActive -> BluePrimary
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val lipColor = when {
        completed -> SuccessGreenShadow
        isCurrentActive -> BluePrimaryDark
        else -> MaterialTheme.colorScheme.outline
    }
    val iconTint = when {
        completed || isCurrentActive -> Color.White
        else -> MaterialTheme.colorScheme.primary
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.offset(x = horizontalOffset)
    ) {
        if (isCurrentActive) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                modifier = Modifier
                    .offset(y = tooltipBob.dp)
                    .border(2.dp, BluePrimary, RoundedCornerShape(12.dp))
            ) {
                Text(
                    text = Translations.uiText("start_node_tooltip", language),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = BluePrimary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(102.dp)
        ) {
            if (isCurrentActive) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .scale(ringScale)
                        .clip(CircleShape)
                        .border(5.dp, SkySecondary.copy(alpha = 0.55f), CircleShape)
                )
            }

            Box(
                modifier = Modifier
                    .size(width = 80.dp, height = 82.dp)
                    .testTag("lesson_node_${lesson.id}")
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .align(Alignment.BottomCenter)
                        .clip(CircleShape)
                        .background(lipColor)
                )
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .align(Alignment.TopCenter)
                        .offset(y = pressOffset)
                        .clip(CircleShape)
                        .background(faceColor)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = androidx.compose.material3.ripple(),
                            onClick = {
                                haptics.heavyButton()
                                onClick()
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when {
                            isSpeakingLesson -> Icons.Rounded.Mic
                            completed -> Icons.Rounded.Check
                            isCurrentActive -> Icons.Rounded.Star
                            lesson.orderIndex == 2 -> Icons.Rounded.School
                            lesson.orderIndex == 3 -> Icons.Rounded.Headphones
                            else -> Icons.Rounded.PlayArrow
                        },
                        contentDescription = Translations.contentText(lesson.titleKey, language),
                        tint = iconTint,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        if (stars > 0) {
            StarRatingRow(stars = stars, starSize = 18.dp)
            Spacer(modifier = Modifier.height(4.dp))
        }

        Surface(
            onClick = {
                haptics.heavyButton()
                onClick()
            },
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier
                .widthIn(min = 180.dp, max = 270.dp)
                .border(
                    1.dp,
                    if (isCurrentActive) BluePrimary.copy(alpha = 0.5f)
                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                    RoundedCornerShape(14.dp)
                )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = Translations.contentText(lesson.titleKey, language),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = Translations.contentText(lesson.subtitleKey, language),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (isSpeakingLesson) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = BluePrimary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    EnglishText(
                        text = "+${lesson.xpReward}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = BluePrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun PlacementTestBannerCard(
    currentLevel: CefrLevel,
    placementCompleted: Boolean,
    language: NativeLanguage,
    onClick: () -> Unit
) {
    val levelKey = "level_${currentLevel.code.lowercase()}"
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AnimatedOwlFace(size = 56.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (placementCompleted) {
                            "${Translations.uiText("your_level", language)}: ${Translations.uiText(levelKey, language)}"
                        } else {
                            Translations.uiText("placement_card_title", language)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = Translations.uiText("placement_card_desc", language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            TactileButton(
                text = if (placementCompleted) {
                    Translations.uiText("retake_placement", language)
                } else {
                    Translations.uiText("start_placement", language)
                },
                onClick = onClick,
                minHeight = 48.dp,
                testTag = "placement_test_button",
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Quiz,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            )
        }
    }
}

@Composable
private fun LevelUnitOverviewCard(
    unit: UnitDefinition,
    isUserLevel: Boolean,
    completedLessons: Int,
    totalLessons: Int,
    language: NativeLanguage,
    onClick: () -> Unit
) {
    val levelTitle = Translations.uiText("level_${unit.level.code.lowercase()}", language)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isUserLevel) 2.dp else 1.dp,
                color = if (isUserLevel) BluePrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
                shape = RoundedCornerShape(22.dp)
            )
            .testTag("overview_unit_${unit.level.code.lowercase()}")
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(BluePrimary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                EnglishText(
                    text = unit.level.code,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = BluePrimary
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = Translations.contentText(unit.titleKey, language),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$levelTitle • ${Translations.contentText(unit.descriptionKey, language)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (totalLessons > 0 && completedLessons == totalLessons) SuccessGreen.copy(alpha = 0.16f)
                        else BluePrimary.copy(alpha = 0.14f)
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (totalLessons > 0 && completedLessons == totalLessons) {
                            Icons.Rounded.Check
                        } else {
                            Icons.Rounded.PlayArrow
                        },
                        contentDescription = Translations.uiText("start_lesson", language),
                        tint = if (totalLessons > 0 && completedLessons == totalLessons) SuccessGreen else BluePrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    if (totalLessons > 0) {
                        EnglishText(
                            text = "$completedLessons/$totalLessons",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (totalLessons > 0 && completedLessons == totalLessons) SuccessGreen else BluePrimary
                        )
                    }
                }
            }
        }
    }
}
