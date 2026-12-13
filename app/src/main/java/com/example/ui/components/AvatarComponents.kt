package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PersonRemove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.audio.rememberHapticsManager
import com.example.data.Translations
import com.example.model.Friendship
import com.example.model.LeaderboardEntry
import com.example.model.NativeLanguage
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedShadow
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenShadow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.min

/**
 * Decodes an Android Photo Picker URI safely on IO dispatcher, center-crops to square,
 * downscales to max 192x192, and compresses to JPEG Base64 under 85 KB for Firestore.
 */
suspend fun encodePickedImageToBase64(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
    try {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) return@withContext null

        val maxDim = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
        var sampleSize = 1
        while (maxDim / sampleSize > 512) {
            sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: return@withContext null

        val side = min(decoded.width, decoded.height)
        val xOffset = (decoded.width - side) / 2
        val yOffset = (decoded.height - side) / 2
        val square = Bitmap.createBitmap(decoded, xOffset, yOffset, side, side)
        if (square !== decoded) decoded.recycle()

        val scaled = if (side > 192) {
            Bitmap.createScaledBitmap(square, 192, 192, true).also {
                if (it !== square) square.recycle()
            }
        } else {
            square
        }

        val baos = ByteArrayOutputStream()
        var quality = 80
        scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
        while (baos.size() > 62_000 && quality > 35) {
            baos.reset()
            quality -= 10
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
        }
        scaled.recycle()

        val encoded = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
        if (encoded.length <= 92_000) encoded else null
    } catch (_: Exception) {
        null
    }
}

private fun decodeBase64ImageBitmap(photoBase64: String?): ImageBitmap? {
    if (photoBase64.isNullOrBlank()) return null
    return try {
        val bytes = Base64.decode(photoBase64, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    } catch (_: Exception) {
        null
    }
}

@Composable
fun UserAvatar(
    displayName: String,
    photoBase64: String?,
    online: Boolean? = null,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    val imageBitmap = remember(photoBase64) { decodeBase64ImageBitmap(photoBase64) }
    val initial = displayName.trim().firstOrNull()?.uppercase() ?: "L"

    Box(modifier = modifier.size(size)) {
        if (imageBitmap != null) {
            Image(
                bitmap = imageBitmap,
                contentDescription = displayName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .border(
                        width = 1.5.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                        shape = CircleShape
                    )
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(BluePrimary, Color(0xFF6366F1))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                EnglishText(
                    text = initial,
                    style = if (size >= 64.dp) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
        }

        if (online == true) {
            val dotSize = (size * 0.27f).coerceIn(10.dp, 18.dp)
            Box(
                modifier = Modifier
                    .size(dotSize)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(Color(0xFF22C55E))
                    .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicUserProfileSheet(
    user: LeaderboardEntry,
    currentUserId: String,
    friendship: Friendship?,
    language: NativeLanguage,
    onDismiss: () -> Unit,
    onAddFriend: () -> Unit,
    onAcceptFriend: (String) -> Unit,
    onRejectOrRemove: (String) -> Unit,
    onOpenChat: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptics = rememberHapticsManager()
    val isSelf = user.userId == currentUserId

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            UserAvatar(
                displayName = user.displayName,
                photoBase64 = user.photoBase64,
                online = user.online,
                size = 86.dp
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = user.displayName.ifBlank {
                        Translations.uiText("default_learner_name", language)
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(if (user.online) Color(0xFF22C55E) else MaterialTheme.colorScheme.outline)
                    )
                    Text(
                        text = if (user.online) {
                            Translations.uiText("status_online", language)
                        } else {
                            Translations.uiText("status_offline", language)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (user.online) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "• ${user.languageEnum().nativeLabel}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Stats Row: Level, XP, Streak
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        EnglishText(
                            text = user.levelEnum().code,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = Translations.uiText("your_level", language),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = BluePrimary.copy(alpha = 0.14f),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = BluePrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            EnglishText(
                                text = "${user.xp}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = BluePrimary
                            )
                        }
                        Text(
                            text = Translations.uiText("xp_label", language),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = GoldAccent.copy(alpha = 0.16f),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            EnglishText(
                                text = "${user.streakDays}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = GoldAccent
                            )
                        }
                        Text(
                            text = Translations.uiText("streak_label", language),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }

            if (!isSelf) {
                when {
                    friendship == null -> {
                        TactileButton(
                            text = Translations.uiText("add_friend_btn", language),
                            onClick = {
                                haptics.success()
                                onAddFriend()
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.PersonAdd,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                            },
                            testTag = "sheet_add_friend_btn"
                        )
                    }

                    friendship.isAccepted() -> {
                        TactileButton(
                            text = Translations.uiText("send_message_btn", language),
                            onClick = {
                                onDismiss()
                                onOpenChat()
                            },
                            containerColor = SuccessGreen,
                            shadowColor = SuccessGreenShadow,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Chat,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                            },
                            testTag = "sheet_message_btn"
                        )
                        TactileButton(
                            text = Translations.uiText("unfriend_btn", language),
                            onClick = {
                                onRejectOrRemove(friendship.pairId)
                                onDismiss()
                            },
                            containerColor = ErrorRed,
                            shadowColor = ErrorRedShadow,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.PersonRemove,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                            },
                            testTag = "sheet_unfriend_btn"
                        )
                    }

                    friendship.isPending() && friendship.recipientId == currentUserId -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TactileButton(
                                text = Translations.uiText("accept_friend_btn", language),
                                onClick = {
                                    haptics.success()
                                    onAcceptFriend(friendship.pairId)
                                },
                                containerColor = SuccessGreen,
                                shadowColor = SuccessGreenShadow,
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = Color.White
                                    )
                                },
                                modifier = Modifier.weight(1f),
                                testTag = "sheet_accept_friend_btn"
                            )
                            TactileButton(
                                text = Translations.uiText("reject_friend_btn", language),
                                onClick = {
                                    onRejectOrRemove(friendship.pairId)
                                    onDismiss()
                                },
                                containerColor = ErrorRed,
                                shadowColor = ErrorRedShadow,
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = null,
                                        tint = Color.White
                                    )
                                },
                                modifier = Modifier.weight(1f),
                                testTag = "sheet_reject_friend_btn"
                            )
                        }
                    }

                    friendship.isPending() && friendship.requesterId == currentUserId -> {
                        TactileButton(
                            text = Translations.uiText("cancel_request_btn", language),
                            onClick = { onRejectOrRemove(friendship.pairId) },
                            containerColor = MaterialTheme.colorScheme.secondary,
                            shadowColor = BluePrimary,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                            },
                            testTag = "sheet_cancel_request_btn"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}
