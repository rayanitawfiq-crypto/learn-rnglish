package com.example.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.HowToReg
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.rememberHapticsManager
import com.example.data.Translations
import com.example.model.ChatRoom
import com.example.model.Friendship
import com.example.model.LeaderboardEntry
import com.example.model.NativeLanguage
import com.example.model.friendPairId
import com.example.ui.components.EnglishText
import com.example.ui.components.PublicUserProfileSheet
import com.example.ui.components.UserAvatar
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.SuccessGreen
import com.example.viewmodel.UiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class CommunitySubTab {
    LEADERBOARD,
    FRIENDS,
    CHATS
}

@Composable
fun LeaderboardScreen(
    currentUserId: String,
    language: NativeLanguage,
    leaderboardState: UiState<List<LeaderboardEntry>>,
    friendshipsState: UiState<List<Friendship>>,
    chatRoomsState: UiState<List<ChatRoom>>,
    onSendFriendRequest: (String) -> Unit,
    onAcceptFriendRequest: (String) -> Unit,
    onRejectOrRemoveFriend: (String) -> Unit,
    onOpenChat: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = rememberHapticsManager()
    var activeSubTab by remember { mutableStateOf(CommunitySubTab.LEADERBOARD) }
    var selectedProfileUser by remember { mutableStateOf<LeaderboardEntry?>(null) }

    val entries = (leaderboardState as? UiState.Success)?.data.orEmpty()
    val entriesByUid = remember(entries) { entries.associateBy { it.userId } }

    val friendships = (friendshipsState as? UiState.Success)?.data.orEmpty()
    val friendshipsByPairId = remember(friendships) { friendships.associateBy { it.pairId } }

    val incomingRequests = remember(friendships, currentUserId) {
        friendships.filter { it.isPending() && it.recipientId == currentUserId }
    }
    val outgoingRequests = remember(friendships, currentUserId) {
        friendships.filter { it.isPending() && it.requesterId == currentUserId }
    }
    val acceptedFriends = remember(friendships) {
        friendships.filter { it.isAccepted() }
    }

    val chatRooms = (chatRoomsState as? UiState.Success)?.data.orEmpty()
    val totalUnreadChats = remember(chatRooms, currentUserId) {
        chatRooms.sumOf { room ->
            if (room.unreadForUid == currentUserId && room.unreadCount > 0L) room.unreadCount.toInt() else 0
        }
    }

    selectedProfileUser?.let { targetUser ->
        val pairId = friendPairId(currentUserId, targetUser.userId)
        PublicUserProfileSheet(
            user = targetUser,
            currentUserId = currentUserId,
            friendship = friendshipsByPairId[pairId],
            language = language,
            onDismiss = { selectedProfileUser = null },
            onAddFriend = { onSendFriendRequest(targetUser.userId) },
            onAcceptFriend = { id -> onAcceptFriendRequest(id) },
            onRejectOrRemove = { id -> onRejectOrRemoveFriend(id) },
            onOpenChat = { onOpenChat(targetUser.userId) }
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter)
        ) {
            // Segmented Social Hub Tabs (Leaderboard • Friends • Chats)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CommunitySubTab.entries.forEach { tab ->
                        val isSelected = activeSubTab == tab
                        val titleKey = when (tab) {
                            CommunitySubTab.LEADERBOARD -> "tab_leaderboard"
                            CommunitySubTab.FRIENDS -> "tab_friends"
                            CommunitySubTab.CHATS -> "tab_chats"
                        }
                        val badgeCount = when (tab) {
                            CommunitySubTab.LEADERBOARD -> 0
                            CommunitySubTab.FRIENDS -> incomingRequests.size
                            CommunitySubTab.CHATS -> totalUnreadChats
                        }
                        val icon = when (tab) {
                            CommunitySubTab.LEADERBOARD -> Icons.Rounded.EmojiEvents
                            CommunitySubTab.FRIENDS -> Icons.Rounded.Group
                            CommunitySubTab.CHATS -> Icons.AutoMirrored.Rounded.Chat
                        }

                        Surface(
                            onClick = {
                                haptics.tap()
                                activeSubTab = tab
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("community_${tab.name.lowercase()}_tab")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = " ${Translations.uiText(titleKey, language)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (badgeCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .padding(start = 5.dp)
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(if (tab == CommunitySubTab.FRIENDS) ErrorRed else SuccessGreen),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        EnglishText(
                                            text = badgeCount.coerceAtMost(99).toString(),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            when (activeSubTab) {
                CommunitySubTab.LEADERBOARD -> {
                    LeaderboardListTab(
                        currentUserId = currentUserId,
                        language = language,
                        leaderboardState = leaderboardState,
                        friendshipsByPairId = friendshipsByPairId,
                        onSelectEntry = { entry ->
                            haptics.tap()
                            selectedProfileUser = entry
                        },
                        onQuickAddFriend = { uid ->
                            haptics.success()
                            onSendFriendRequest(uid)
                        },
                        onQuickAcceptFriend = { pairId ->
                            haptics.success()
                            onAcceptFriendRequest(pairId)
                        },
                        onOpenChat = { peerUid ->
                            haptics.tap()
                            onOpenChat(peerUid)
                        }
                    )
                }

                CommunitySubTab.FRIENDS -> {
                    FriendsTabContent(
                        currentUserId = currentUserId,
                        language = language,
                        incomingRequests = incomingRequests,
                        outgoingRequests = outgoingRequests,
                        acceptedFriends = acceptedFriends,
                        entriesByUid = entriesByUid,
                        onAcceptFriendRequest = { id ->
                            haptics.heavyButton()
                            onAcceptFriendRequest(id)
                        },
                        onRejectOrRemoveFriend = { id ->
                            haptics.tap()
                            onRejectOrRemoveFriend(id)
                        },
                        onOpenChat = { peerId ->
                            haptics.tap()
                            onOpenChat(peerId)
                        },
                        onInspectUser = { entry ->
                            haptics.tap()
                            selectedProfileUser = entry
                        }
                    )
                }

                CommunitySubTab.CHATS -> {
                    ChatsListTabContent(
                        currentUserId = currentUserId,
                        language = language,
                        chatRoomsState = chatRoomsState,
                        entriesByUid = entriesByUid,
                        onOpenChat = { peerId ->
                            haptics.tap()
                            onOpenChat(peerId)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun LeaderboardListTab(
    currentUserId: String,
    language: NativeLanguage,
    leaderboardState: UiState<List<LeaderboardEntry>>,
    friendshipsByPairId: Map<String, Friendship>,
    onSelectEntry: (LeaderboardEntry) -> Unit,
    onQuickAddFriend: (String) -> Unit,
    onQuickAcceptFriend: (String) -> Unit,
    onOpenChat: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(GoldAccent.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Column {
                        Text(
                            text = Translations.uiText("leaderboard_title", language),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = Translations.uiText("leaderboard_subtitle", language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        when (leaderboardState) {
            UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }

            is UiState.Error -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = leaderboardState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }

            is UiState.Success -> {
                if (leaderboardState.data.isEmpty()) {
                    item {
                        Text(
                            text = Translations.uiText("leaderboard_empty", language),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp)
                        )
                    }
                } else {
                    itemsIndexed(
                        leaderboardState.data,
                        key = { _, entry -> entry.userId.ifBlank { entry.id } }
                    ) { index, entry ->
                        val rank = index + 1
                        val isCurrentUser = entry.userId == currentUserId
                        val rankColor = when (rank) {
                            1 -> GoldAccent
                            2 -> Color(0xFF94A3B8)
                            3 -> Color(0xFFD97706)
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                        val friendship = friendshipsByPairId[friendPairId(currentUserId, entry.userId)]

                        Surface(
                            onClick = { onSelectEntry(entry) },
                            shape = RoundedCornerShape(18.dp),
                            color = if (isCurrentUser) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            tonalElevation = if (isCurrentUser) 3.dp else 1.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (isCurrentUser) 2.dp else 1.dp,
                                    color = if (isCurrentUser) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .testTag("leaderboard_row_${entry.userId}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(rankColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    EnglishText(
                                        text = rank.toString(),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (rank <= 3) Color.White
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                UserAvatar(
                                    displayName = entry.displayName,
                                    photoBase64 = entry.photoBase64,
                                    online = entry.online,
                                    size = 46.dp
                                )

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = entry.displayName.ifBlank {
                                                Translations.uiText("default_learner_name", language)
                                            },
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (!isCurrentUser && friendship != null) {
                                            Icon(
                                                imageVector = if (friendship.isAccepted()) Icons.Rounded.HowToReg else Icons.Rounded.Schedule,
                                                contentDescription = null,
                                                tint = if (friendship.isAccepted()) SuccessGreen else GoldAccent,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        EnglishText(
                                            text = entry.levelEnum().code,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = entry.languageEnum().shortLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Bolt,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        EnglishText(
                                            text = "${entry.xp} ${Translations.uiText("xp_label", language)}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocalFireDepartment,
                                            contentDescription = null,
                                            tint = GoldAccent,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        EnglishText(
                                            text = entry.streakDays.toString(),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = GoldAccent
                                        )
                                    }
                                }

                                if (!isCurrentUser) {
                                    when {
                                        friendship == null -> {
                                            IconButton(
                                                onClick = { onQuickAddFriend(entry.userId) },
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .clip(CircleShape)
                                                    .background(BluePrimary.copy(alpha = 0.14f))
                                                    .testTag("quick_add_friend_${entry.userId}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.PersonAdd,
                                                    contentDescription = Translations.uiText("add_friend_btn", language),
                                                    tint = BluePrimary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }

                                        friendship.isPending() && friendship.recipientId == currentUserId -> {
                                            IconButton(
                                                onClick = { onQuickAcceptFriend(friendship.pairId) },
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .clip(CircleShape)
                                                    .background(SuccessGreen)
                                                    .testTag("quick_accept_friend_${entry.userId}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = Translations.uiText("accept_friend_btn", language),
                                                    tint = Color.White,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }

                                        friendship.isPending() -> {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(CircleShape)
                                                    .background(GoldAccent.copy(alpha = 0.16f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Schedule,
                                                    contentDescription = Translations.uiText("request_sent_btn", language),
                                                    tint = GoldAccent,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }

                                        friendship.isAccepted() -> {
                                            IconButton(
                                                onClick = { onOpenChat(entry.userId) },
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .clip(CircleShape)
                                                    .background(SuccessGreen.copy(alpha = 0.16f))
                                                    .testTag("quick_chat_friend_${entry.userId}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Rounded.Chat,
                                                    contentDescription = Translations.uiText("send_message_btn", language),
                                                    tint = SuccessGreen,
                                                    modifier = Modifier.size(20.dp)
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

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun FriendsTabContent(
    currentUserId: String,
    language: NativeLanguage,
    incomingRequests: List<Friendship>,
    outgoingRequests: List<Friendship>,
    acceptedFriends: List<Friendship>,
    entriesByUid: Map<String, LeaderboardEntry>,
    onAcceptFriendRequest: (String) -> Unit,
    onRejectOrRemoveFriend: (String) -> Unit,
    onOpenChat: (String) -> Unit,
    onInspectUser: (LeaderboardEntry) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (incomingRequests.isNotEmpty() || outgoingRequests.isNotEmpty()) {
            item {
                Text(
                    text = Translations.uiText("friend_requests_section", language),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            items(incomingRequests, key = { it.pairId }) { req ->
                val peerUid = req.peerUid(currentUserId)
                val peer = entriesByUid[peerUid] ?: LeaderboardEntry(userId = peerUid)
                val peerName = peer.displayName.ifBlank { Translations.uiText("default_learner_name", language) }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, BluePrimary.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        UserAvatar(
                            displayName = peerName,
                            photoBase64 = peer.photoBase64,
                            online = peer.online,
                            size = 46.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = peerName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${peer.levelEnum().code} • ${peer.languageEnum().shortLabel}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { onAcceptFriendRequest(req.pairId) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .background(SuccessGreen)
                                .testTag("accept_friend_${req.pairId}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = Translations.uiText("accept_friend_btn", language),
                                tint = Color.White
                            )
                        }
                        IconButton(
                            onClick = { onRejectOrRemoveFriend(req.pairId) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .background(ErrorRed)
                                .testTag("reject_friend_${req.pairId}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = Translations.uiText("reject_friend_btn", language),
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            items(outgoingRequests, key = { it.pairId }) { req ->
                val peerUid = req.peerUid(currentUserId)
                val peer = entriesByUid[peerUid] ?: LeaderboardEntry(userId = peerUid)
                val peerName = peer.displayName.ifBlank { Translations.uiText("default_learner_name", language) }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        UserAvatar(
                            displayName = peerName,
                            photoBase64 = peer.photoBase64,
                            online = peer.online,
                            size = 44.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = peerName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = Translations.uiText("request_sent_btn", language),
                                style = MaterialTheme.typography.labelMedium,
                                color = GoldAccent,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Surface(
                            onClick = { onRejectOrRemoveFriend(req.pairId) },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = Translations.uiText("cancel_request_btn", language),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = Translations.uiText("accepted_friends_section", language),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (acceptedFriends.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = Translations.uiText("no_friends_yet", language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        } else {
            items(acceptedFriends, key = { it.pairId }) { friendship ->
                val peerUid = friendship.peerUid(currentUserId)
                val peer = entriesByUid[peerUid] ?: LeaderboardEntry(userId = peerUid)
                val peerName = peer.displayName.ifBlank { Translations.uiText("default_learner_name", language) }

                Surface(
                    onClick = { onInspectUser(peer) },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        UserAvatar(
                            displayName = peerName,
                            photoBase64 = peer.photoBase64,
                            online = peer.online,
                            size = 48.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = peerName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (peer.online) {
                                    Translations.uiText("status_online", language)
                                } else {
                                    Translations.uiText("status_offline", language)
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (peer.online) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Surface(
                            onClick = { onOpenChat(peerUid) },
                            shape = RoundedCornerShape(14.dp),
                            color = BluePrimary,
                            modifier = Modifier.testTag("friend_message_btn_$peerUid")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Chat,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = Translations.uiText("send_message_btn", language),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun ChatsListTabContent(
    currentUserId: String,
    language: NativeLanguage,
    chatRoomsState: UiState<List<ChatRoom>>,
    entriesByUid: Map<String, LeaderboardEntry>,
    onOpenChat: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        when (chatRoomsState) {
            UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }

            is UiState.Error -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = chatRoomsState.message,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }

            is UiState.Success -> {
                if (chatRoomsState.data.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = Translations.uiText("no_chats_yet", language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                } else {
                    items(chatRoomsState.data, key = { it.pairId }) { room ->
                        val peerUid = room.peerUid(currentUserId)
                        val peer = entriesByUid[peerUid] ?: LeaderboardEntry(userId = peerUid)
                        val peerName = peer.displayName.ifBlank { Translations.uiText("default_learner_name", language) }
                        val isMyLastMsg = room.lastSenderId == currentUserId
                        val unreadForMe = if (room.unreadForUid == currentUserId) room.unreadCount.toInt() else 0
                        val timeText = remember(room.lastMessageAt) {
                            val date = room.lastMessageAt?.toDate() ?: Date()
                            SimpleDateFormat("HH:mm", Locale.US).format(date)
                        }

                        Surface(
                            onClick = { onOpenChat(peerUid) },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                                .testTag("chat_room_row_${room.pairId}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                UserAvatar(
                                    displayName = peerName,
                                    photoBase64 = peer.photoBase64,
                                    online = peer.online,
                                    size = 50.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = peerName,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        EnglishText(
                                            text = timeText,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (unreadForMe > 0) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        if (isMyLastMsg) {
                                            WhatsAppStatusTicks(
                                                status = room.statusEnum(),
                                                mutedTint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            text = room.lastMessageText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (unreadForMe > 0) {
                                            Box(
                                                modifier = Modifier
                                                    .size(22.dp)
                                                    .clip(CircleShape)
                                                    .background(SuccessGreen),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                EnglishText(
                                                    text = unreadForMe.coerceAtMost(99).toString(),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color.White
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

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
