package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.audio.rememberHapticsManager
import com.example.data.Translations
import com.example.model.ChatMessage
import com.example.model.LeaderboardEntry
import com.example.model.MessageDeliveryStatus
import com.example.model.NativeLanguage
import com.example.model.TranslationTarget
import com.example.ui.components.EnglishText
import com.example.ui.components.UserAvatar
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.BluePrimaryDark
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.SuccessGreen
import com.example.viewmodel.MessageTranslationState
import com.example.viewmodel.UiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WhatsAppStatusTicks(
    status: MessageDeliveryStatus,
    mutedTint: Color,
    modifier: Modifier = Modifier
) {
    val seenBlue = Color(0xFF38BDF8)
    when (status) {
        MessageDeliveryStatus.SENT -> Icon(
            imageVector = Icons.Rounded.Done,
            contentDescription = "Sent",
            tint = mutedTint,
            modifier = modifier.size(16.dp)
        )
        MessageDeliveryStatus.DELIVERED -> Icon(
            imageVector = Icons.Rounded.DoneAll,
            contentDescription = "Delivered",
            tint = mutedTint,
            modifier = modifier.size(16.dp)
        )
        MessageDeliveryStatus.SEEN -> Icon(
            imageVector = Icons.Rounded.DoneAll,
            contentDescription = "Seen",
            tint = seenBlue,
            modifier = modifier.size(16.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChatRoomScreen(
    currentUserId: String,
    peerUserId: String,
    peerEntry: LeaderboardEntry?,
    isAcceptedFriend: Boolean,
    language: NativeLanguage,
    messagesState: UiState<List<ChatMessage>>,
    messageTranslations: Map<String, MessageTranslationState>,
    onMarkSeen: () -> Unit,
    onSendMessage: (String, onSent: () -> Unit) -> Unit,
    onTranslateMessage: (messageId: String, messageText: String, target: TranslationTarget) -> Unit,
    onClearTranslation: (messageId: String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onClose() }

    val haptics = rememberHapticsManager()
    val peerName = peerEntry?.displayName?.ifBlank { null }
        ?: Translations.uiText("default_learner_name", language)
    val peerOnline = peerEntry?.online == true

    var draftText by remember { mutableStateOf("") }
    var expandedPickerMessageId by remember { mutableStateOf<String?>(null) }

    val messages = (messagesState as? UiState.Success)?.data.orEmpty()
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, peerUserId) {
        val hasUnreadForMe = messages.any {
            it.recipientId == currentUserId && it.statusEnum() != MessageDeliveryStatus.SEEN
        }
        if (hasUnreadForMe) {
            onMarkSeen()
        }
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val bgColor = MaterialTheme.colorScheme.background
    val isDark = (bgColor.red * 0.299f + bgColor.green * 0.587f + bgColor.blue * 0.114f) < 0.45f

    val submitDraft = {
        val clean = draftText.trim()
        if (clean.isNotBlank() && isAcceptedFriend) {
            haptics.tap()
            onSendMessage(clean) {
                draftText = ""
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Surface(
                color = if (isDark) Color(0xFF101C32) else Color(0xFFF8FAFF),
                tonalElevation = 4.dp,
                shadowElevation = 3.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(
                        onClick = {
                            haptics.tap()
                            onClose()
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("chat_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    UserAvatar(
                        displayName = peerName,
                        photoBase64 = peerEntry?.photoBase64,
                        online = peerOnline,
                        size = 44.dp
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = peerName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (peerOnline) Color(0xFF22C55E) else MaterialTheme.colorScheme.outline)
                            )
                            Text(
                                text = if (peerOnline) {
                                    Translations.uiText("status_online", language)
                                } else {
                                    Translations.uiText("status_offline", language)
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (peerOnline) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = if (isDark) Color(0xFF101C32) else Color(0xFFF8FAFF),
                tonalElevation = 4.dp,
                shadowElevation = 6.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    if (!isAcceptedFriend) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(ErrorRed.copy(alpha = 0.14f))
                                .border(1.dp, ErrorRed.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                .testTag("chat_locked_banner"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = ErrorRed,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = Translations.uiText("chat_locked_not_friend", language),
                                style = MaterialTheme.typography.bodySmall,
                                color = ErrorRed,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = draftText,
                                onValueChange = { draftText = it.take(1000) },
                                placeholder = {
                                    Text(
                                        text = Translations.uiText("chat_type_hint", language),
                                        maxLines = 1
                                    )
                                },
                                singleLine = false,
                                minLines = 1,
                                maxLines = 5,
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Sentences
                                ),
                                shape = RoundedCornerShape(24.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BluePrimary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                                    focusedContainerColor = if (isDark) Color(0xFF192845) else Color.White,
                                    unfocusedContainerColor = if (isDark) Color(0xFF192845) else Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("chat_message_input")
                            )

                            IconButton(
                                onClick = submitDraft,
                                enabled = draftText.isNotBlank(),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (draftText.isNotBlank()) BluePrimary
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .testTag("chat_send_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = Translations.uiText("send_message_btn", language),
                                    tint = if (draftText.isNotBlank()) Color.White
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Aesthetic WhatsApp-inspired patterned chat wallpaper for Light and Dark modes
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (isDark) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            listOf(Color(0xFF0A1424), Color(0xFF0D1B2E), Color(0xFF091220))
                        )
                    )
                } else {
                    drawRect(
                        brush = Brush.verticalGradient(
                            listOf(Color(0xFFEBE5DC), Color(0xFFE5EDF8), Color(0xFFEAE4DC))
                        )
                    )
                }

                val patternTint = if (isDark) {
                    Color(0xFF38BDF8).copy(alpha = 0.055f)
                } else {
                    Color(0xFF1E3A8A).copy(alpha = 0.06f)
                }
                val cellW = 140f
                val cellH = 140f
                val cols = (size.width / cellW).toInt() + 2
                val rows = (size.height / cellH).toInt() + 2
                for (r in 0 until rows) {
                    for (c in 0 until cols) {
                        val cx = c * cellW + if (r % 2 == 1) cellW * 0.5f else 0f
                        val cy = r * cellH
                        when ((r + c) % 3) {
                            0 -> drawCircle(
                                color = patternTint,
                                radius = 16f,
                                center = Offset(cx, cy),
                                style = Stroke(width = 2.5f)
                            )
                            1 -> drawCircle(
                                color = patternTint,
                                radius = 5f,
                                center = Offset(cx + 12f, cy + 8f)
                            )
                            else -> drawArc(
                                color = patternTint,
                                startAngle = 20f,
                                sweepAngle = 220f,
                                useCenter = false,
                                topLeft = Offset(cx - 14f, cy - 14f),
                                size = androidx.compose.ui.geometry.Size(28f, 28f),
                                style = Stroke(width = 2.5f)
                            )
                        }
                    }
                }
            }

            when (messagesState) {
                UiState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                is UiState.Error -> {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(20.dp)
                    ) {
                        Text(
                            text = messagesState.message,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }

                is UiState.Success -> {
                    if (messages.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isDark) Color(0xFF15243E).copy(alpha = 0.9f)
                            else Color.White.copy(alpha = 0.92f),
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(24.dp)
                                .widthIn(max = 360.dp)
                        ) {
                            Text(
                                text = Translations.uiText("start_chat_hint", language),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(18.dp)
                            )
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(messages, key = { it.id }) { msg ->
                                val isMine = msg.senderId == currentUserId
                                val translationState = messageTranslations[msg.id]
                                val showPicker = expandedPickerMessageId == msg.id
                                val availableTargets = remember(msg.id, msg.text) {
                                    TranslationTarget.availableTargetsFor(msg.text)
                                }
                                val timeText = remember(msg.createdAt) {
                                    val date = msg.createdAt?.toDate() ?: Date()
                                    SimpleDateFormat("HH:mm", Locale.US).format(date)
                                }

                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(
                                            topStart = 18.dp,
                                            topEnd = 18.dp,
                                            bottomStart = if (isMine) 18.dp else 4.dp,
                                            bottomEnd = if (isMine) 4.dp else 18.dp
                                        ),
                                        color = if (isMine) {
                                            if (isDark) BluePrimaryDark else BluePrimary
                                        } else {
                                            if (isDark) Color(0xFF1B2B46) else Color.White
                                        },
                                        shadowElevation = 2.dp,
                                        modifier = Modifier.widthIn(min = 88.dp, max = 320.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(
                                                start = 13.dp,
                                                end = 13.dp,
                                                top = 9.dp,
                                                bottom = 7.dp
                                            ),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = msg.text,
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = if (isMine) Color.White
                                                else MaterialTheme.colorScheme.onSurface
                                            )

                                            Row(
                                                modifier = Modifier.align(Alignment.End),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                EnglishText(
                                                    text = timeText,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (isMine) Color.White.copy(alpha = 0.78f)
                                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                if (isMine) {
                                                    WhatsAppStatusTicks(
                                                        status = msg.statusEnum(),
                                                        mutedTint = Color.White.copy(alpha = 0.80f)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // Compact "Translate this message" trigger under every bubble
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            onClick = {
                                                haptics.tap()
                                                expandedPickerMessageId = if (showPicker) null else msg.id
                                            },
                                            shape = RoundedCornerShape(50.dp),
                                            color = if (isDark) Color(0xFF162540).copy(alpha = 0.90f)
                                            else Color.White.copy(alpha = 0.88f),
                                            shadowElevation = 1.dp,
                                            modifier = Modifier.testTag("translate_msg_btn_${msg.id}")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Translate,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = Translations.uiText("translate_msg_btn", language),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }

                                    // 4-Language Picker (excluding detected source language)
                                    AnimatedVisibility(visible = showPicker) {
                                        FlowRow(
                                            modifier = Modifier
                                                .padding(top = 6.dp)
                                                .widthIn(max = 320.dp),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            availableTargets.forEach { target ->
                                                Surface(
                                                    onClick = {
                                                        haptics.choicePick()
                                                        expandedPickerMessageId = null
                                                        onTranslateMessage(msg.id, msg.text, target)
                                                    },
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = MaterialTheme.colorScheme.primaryContainer,
                                                    modifier = Modifier
                                                        .border(
                                                            1.dp,
                                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                                                            RoundedCornerShape(12.dp)
                                                        )
                                                        .testTag("trans_target_${target.code}_${msg.id}")
                                                ) {
                                                    Text(
                                                        text = Translations.uiText(target.labelKey, language),
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // Translation Output Card
                                    if (translationState != null) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (isDark) Color(0xFF14243D) else Color(0xFFF3F8FF),
                                            tonalElevation = 2.dp,
                                            modifier = Modifier
                                                .widthIn(max = 320.dp)
                                                .border(
                                                    1.dp,
                                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                                                    RoundedCornerShape(14.dp)
                                                )
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                when (translationState) {
                                                    MessageTranslationState.Loading -> {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                        ) {
                                                            CircularProgressIndicator(
                                                                modifier = Modifier.size(14.dp),
                                                                strokeWidth = 2.dp
                                                            )
                                                            Text(
                                                                text = Translations.uiText("translating_msg", language),
                                                                style = MaterialTheme.typography.labelMedium,
                                                                color = MaterialTheme.colorScheme.primary
                                                            )
                                                        }
                                                    }

                                                    is MessageTranslationState.Success -> {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text(
                                                                text = "${Translations.uiText("translation_result_label", language)} ${
                                                                    Translations.uiText(translationState.target.labelKey, language)
                                                                }",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                fontWeight = FontWeight.Bold,
                                                                color = MaterialTheme.colorScheme.primary
                                                            )
                                                            Spacer(modifier = Modifier.width(8.dp))
                                                            Text(
                                                                text = Translations.uiText("hide_translation_btn", language),
                                                                style = MaterialTheme.typography.labelSmall,
                                                                fontWeight = FontWeight.Bold,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                modifier = Modifier
                                                                    .clickable { onClearTranslation(msg.id) }
                                                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                                                            )
                                                        }
                                                        val outputDirection = when (translationState.target) {
                                                            TranslationTarget.ENGLISH,
                                                            TranslationTarget.TURKISH -> LayoutDirection.Ltr
                                                            TranslationTarget.KURDISH,
                                                            TranslationTarget.ARABIC -> LayoutDirection.Rtl
                                                        }
                                                        CompositionLocalProvider(
                                                            LocalLayoutDirection provides outputDirection
                                                        ) {
                                                            Text(
                                                                text = translationState.text,
                                                                style = MaterialTheme.typography.bodyMedium,
                                                                fontWeight = FontWeight.SemiBold,
                                                                color = MaterialTheme.colorScheme.onSurface,
                                                                modifier = Modifier.fillMaxWidth()
                                                            )
                                                        }
                                                    }

                                                    is MessageTranslationState.Error -> {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text(
                                                                text = translationState.message,
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = ErrorRed,
                                                                modifier = Modifier.weight(1f)
                                                            )
                                                            Text(
                                                                text = Translations.uiText("hide_translation_btn", language),
                                                                style = MaterialTheme.typography.labelSmall,
                                                                fontWeight = FontWeight.Bold,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                modifier = Modifier
                                                                    .clickable { onClearTranslation(msg.id) }
                                                                    .padding(horizontal = 4.dp, vertical = 2.dp)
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
            }
        }
    }
}
