package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.audio.SpeechAudioManager
import com.example.audio.rememberHapticsManager
import com.example.data.CurriculumData
import com.example.data.Translations
import com.example.model.NativeLanguage
import com.example.model.PhonicsSound
import com.example.ui.components.EnglishText
import com.example.ui.components.LtrContainer
import com.example.ui.components.TactileButton
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.BluePrimaryDark
import com.example.ui.theme.SkySecondary

@Composable
fun PhonicsScreen(
    language: NativeLanguage,
    audioManager: SpeechAudioManager,
    practicedSoundIds: Set<String>,
    onMarkSoundPracticed: (String) -> Unit,
    onStartPhonicsDrill: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = rememberHapticsManager()
    var activeSoundId by remember { mutableStateOf<String?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Header matching Duolingo Sounds screen
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = Translations.uiText("sounds_title", language),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = Translations.uiText("sounds_subtitle", language),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    TactileButton(
                        text = Translations.uiText("start_sounds_drill", language),
                        onClick = onStartPhonicsDrill,
                        containerColor = SkySecondary,
                        shadowColor = BluePrimaryDark,
                        testTag = "start_phonics_drill_button"
                    )
                }
            }

            // Vowels Grid
            item {
                Text(
                    text = Translations.uiText("vowels_section", language),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                PhonicsGrid(
                    sounds = CurriculumData.phonicsVowels,
                    practicedIds = practicedSoundIds,
                    activeSoundId = activeSoundId,
                    onTapSound = { sound ->
                        haptics.choicePick()
                        activeSoundId = sound.id
                        audioManager.speakPhonicsWord(sound.exampleWord)
                        onMarkSoundPracticed(sound.id)
                    }
                )
            }

            // Consonants Grid
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = Translations.uiText("consonants_section", language),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                PhonicsGrid(
                    sounds = CurriculumData.phonicsConsonants,
                    practicedIds = practicedSoundIds,
                    activeSoundId = activeSoundId,
                    onTapSound = { sound ->
                        haptics.choicePick()
                        activeSoundId = sound.id
                        audioManager.speakPhonicsWord(sound.exampleWord)
                        onMarkSoundPracticed(sound.id)
                    }
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun PhonicsGrid(
    sounds: List<PhonicsSound>,
    practicedIds: Set<String>,
    activeSoundId: String?,
    onTapSound: (PhonicsSound) -> Unit
) {
    LtrContainer(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            sounds.chunked(3).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { sound ->
                        PhonicsTile(
                            sound = sound,
                            practiced = sound.id in practicedIds,
                            isActive = sound.id == activeSoundId,
                            onClick = { onTapSound(sound) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(3 - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun PhonicsTile(
    sound: PhonicsSound,
    practiced: Boolean,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (isActive) 0.95f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "phonicsScale"
    )
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isActive) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surface,
        tonalElevation = if (practiced || isActive) 3.dp else 1.dp,
        modifier = modifier
            .scale(scale)
            .border(
                width = if (isActive || practiced) 2.dp else 1.5.dp,
                color = when {
                    isActive -> BluePrimary
                    practiced -> SkySecondary
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                },
                shape = RoundedCornerShape(18.dp)
            )
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("phonics_tile_${sound.id}")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            EnglishText(
                text = sound.ipa,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = if (isActive) BluePrimary else MaterialTheme.colorScheme.onSurface
            )
            EnglishText(
                text = sound.exampleWord,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            // Bottom progress capsule matching Duolingo phonics grid
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                if (practiced) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(BluePrimary)
                    )
                }
            }
        }
    }
}
