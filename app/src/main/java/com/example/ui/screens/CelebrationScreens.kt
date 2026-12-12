package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.rememberHapticsManager
import com.example.data.Translations
import com.example.model.NativeLanguage
import com.example.ui.components.EnglishText
import com.example.ui.components.StarRatingRow
import com.example.ui.components.TactileButton
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.BluePrimaryDark
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.SkySecondary
import com.example.ui.theme.SuccessGreen
import java.util.Locale

@Composable
fun LessonCompleteCelebration(
    language: NativeLanguage,
    elapsedSeconds: Int,
    accuracyPercent: Int,
    xpEarned: Int,
    stars: Int,
    onClaimXp: () -> Unit
) {
    val haptics = rememberHapticsManager()
    val mascotScale = remember { Animatable(0.6f) }

    LaunchedEffect(Unit) {
        haptics.celebrate()
        mascotScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    val mins = (elapsedSeconds / 60).coerceAtLeast(0)
    val secs = (elapsedSeconds % 60).coerceAtLeast(1)
    val timeFormatted = String.format(Locale.US, "%d:%02d", mins, secs)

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
                .widthIn(max = 580.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(204.dp)
                        .scale(mascotScale.value)
                        .clip(CircleShape)
                        .background(Color(0xFF091122))
                        .border(4.dp, GoldAccent.copy(alpha = 0.85f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_owl_celebrate_1797111676612),
                        contentDescription = "Celebration mascot",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                StarRatingRow(stars = stars, starSize = 38.dp)

                Text(
                    text = Translations.uiText("lesson_complete_title", language),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = GoldAccent,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = Translations.uiText("lesson_complete_sub", language),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )
            }

            // 3 Stat Cards matching Duolingo completion layout
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CelebrationStatCard(
                    title = Translations.uiText("time_label", language),
                    value = timeFormatted,
                    accentColor = SkySecondary,
                    icon = Icons.Rounded.Schedule,
                    modifier = Modifier.weight(1f)
                )
                CelebrationStatCard(
                    title = Translations.uiText("accuracy_label", language),
                    value = "$accuracyPercent%",
                    accentColor = SuccessGreen,
                    icon = Icons.Rounded.GpsFixed,
                    modifier = Modifier.weight(1f)
                )
                CelebrationStatCard(
                    title = Translations.uiText("earned_xp_label", language),
                    value = "+$xpEarned",
                    accentColor = GoldAccent,
                    icon = Icons.Rounded.Bolt,
                    modifier = Modifier.weight(1f)
                )
            }

            TactileButton(
                text = Translations.uiText("claim_xp_btn", language),
                onClick = onClaimXp,
                containerColor = MaterialTheme.colorScheme.primary,
                shadowColor = BluePrimaryDark,
                testTag = "lesson_finish_button"
            )
        }
    }
}

@Composable
private fun CelebrationStatCard(
    title: String,
    value: String,
    accentColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = modifier.border(2.dp, accentColor, RoundedCornerShape(18.dp))
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(accentColor)
                    .padding(vertical = 7.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
            Row(
                modifier = Modifier.padding(vertical = 14.dp, horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
                EnglishText(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor
                )
            }
        }
    }
}

@Composable
fun StreakCelebrationScreen(
    language: NativeLanguage,
    streakDays: Long,
    weeklyMask: Int,
    onContinue: () -> Unit
) {
    val haptics = rememberHapticsManager()
    val scale = remember { Animatable(0.75f) }

    LaunchedEffect(Unit) {
        haptics.success()
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    val dayLabels = when (language) {
        NativeLanguage.BADINI -> listOf("د", "س", "چ", "پ", "ئ", "ش", "ئێ")
        NativeLanguage.SORANI -> listOf("د", "س", "چ", "پ", "هـ", "ش", "ی")
        NativeLanguage.ARABIC -> listOf("ن", "ث", "ر", "خ", "ج", "س", "ح")
    }
    val displayStreak = streakDays.coerceAtLeast(1L)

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
                .widthIn(max = 580.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
            ) {
                Text(
                    text = Translations.uiText("streak_banner_title", language) +
                        "\n" + Translations.uiText("streak_banner_desc", language),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(16.dp)
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(196.dp)
                        .scale(scale.value)
                        .clip(CircleShape)
                        .background(Color(0xFF091122))
                        .border(4.dp, GoldAccent.copy(alpha = 0.85f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_streak_flame_mascot_1797111675685),
                        contentDescription = "Streak flame mascot",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                EnglishText(
                    text = displayStreak.toString(),
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 62.sp),
                    fontWeight = FontWeight.ExtraBold,
                    color = GoldAccent
                )

                Text(
                    text = Translations.uiText("streak_day_celebration", language),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = GoldAccent
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    dayLabels.forEachIndexed { idx, label ->
                        val practiced = (weeklyMask and (1 shl idx)) != 0 || (idx == 0 && streakDays >= 1)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (practiced) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (practiced) GoldAccent
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (practiced) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            TactileButton(
                text = Translations.uiText("continue_btn", language),
                onClick = onContinue,
                containerColor = BluePrimary,
                shadowColor = BluePrimaryDark,
                testTag = "streak_celebration_continue"
            )
        }
    }
}
