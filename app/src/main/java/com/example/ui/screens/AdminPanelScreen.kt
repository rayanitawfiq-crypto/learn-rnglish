package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.rememberHapticsManager
import com.example.data.Translations
import com.example.model.NativeLanguage
import com.example.model.SubscriptionPlan
import com.example.model.SupportRequest
import com.example.model.UserProfile
import com.example.model.VipAccessPolicy
import com.example.ui.components.EnglishText
import com.example.ui.components.UserAvatar
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.BluePrimaryDark
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.SuccessGreen
import com.example.viewmodel.UiState

private enum class AdminSubTab {
    USERS,
    REQUESTS
}

private enum class AdminUserFilter(val key: String) {
    ALL("admin_filter_all"),
    PRO("admin_filter_pro"),
    BASIC("admin_filter_basic"),
    BANNED("admin_filter_banned")
}

@Composable
fun AdminPanelScreen(
    currentAdminUid: String,
    language: NativeLanguage,
    usersState: UiState<List<UserProfile>>,
    supportRequestsState: UiState<List<SupportRequest>>,
    onSetUserPlan: (targetUid: String, plan: SubscriptionPlan) -> Unit,
    onSetUserBanned: (targetUid: String, banned: Boolean) -> Unit,
    onResolveSupportRequest: (requestId: String, targetUid: String, approvePro: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = rememberHapticsManager()
    var activeSubTab by remember { mutableStateOf(AdminSubTab.USERS) }
    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(AdminUserFilter.ALL) }

    val users = (usersState as? UiState.Success)?.data.orEmpty()
    val requests = (supportRequestsState as? UiState.Success)?.data.orEmpty()
    val pendingCount = remember(requests) { requests.count { it.status == "pending" } }

    val totalCount = users.size
    val proCount = remember(users) { users.count { it.planEnum() == SubscriptionPlan.PRO } }
    val bannedCount = remember(users) { users.count { it.banned } }

    val filteredUsers = remember(users, searchQuery, activeFilter) {
        val q = searchQuery.trim().lowercase()
        users.filter { user ->
            val matchesFilter = when (activeFilter) {
                AdminUserFilter.ALL -> true
                AdminUserFilter.PRO -> user.planEnum() == SubscriptionPlan.PRO
                AdminUserFilter.BASIC -> user.planEnum() == SubscriptionPlan.BASIC
                AdminUserFilter.BANNED -> user.banned
            }
            val matchesQuery = q.isBlank() ||
                user.displayName.lowercase().contains(q) ||
                user.email.lowercase().contains(q)
            matchesFilter && matchesQuery
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Admin Header Card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.linearGradient(listOf(BluePrimary, BluePrimaryDark)))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(30.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = Translations.uiText("admin_title", language),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                EnglishText(
                                    text = VipAccessPolicy.ADMIN_EMAIL,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }

                        Text(
                            text = Translations.uiText("admin_subtitle", language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AdminStatPill(
                                label = Translations.uiText("admin_filter_all", language),
                                value = "$totalCount",
                                modifier = Modifier.weight(1f)
                            )
                            AdminStatPill(
                                label = "Pro",
                                value = "$proCount",
                                modifier = Modifier.weight(1f)
                            )
                            AdminStatPill(
                                label = Translations.uiText("admin_filter_banned", language),
                                value = "$bannedCount",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Sub-tab switcher: Users vs Support Requests
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = {
                            haptics.choicePick()
                            activeSubTab = AdminSubTab.USERS
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = if (activeSubTab == AdminSubTab.USERS) BluePrimary else MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                        modifier = Modifier
                            .weight(1f)
                            .border(
                                1.5.dp,
                                if (activeSubTab == AdminSubTab.USERS) BluePrimaryDark
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                RoundedCornerShape(16.dp)
                            )
                            .testTag("admin_users_tab")
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${Translations.uiText("admin_users_tab", language)} ($totalCount)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (activeSubTab == AdminSubTab.USERS) Color.White
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            haptics.choicePick()
                            activeSubTab = AdminSubTab.REQUESTS
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = if (activeSubTab == AdminSubTab.REQUESTS) BluePrimary else MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                        modifier = Modifier
                            .weight(1f)
                            .border(
                                1.5.dp,
                                if (activeSubTab == AdminSubTab.REQUESTS) BluePrimaryDark
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                RoundedCornerShape(16.dp)
                            )
                            .testTag("admin_requests_tab")
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${Translations.uiText("admin_requests_tab", language)} ($pendingCount)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (activeSubTab == AdminSubTab.REQUESTS) Color.White
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (activeSubTab == AdminSubTab.USERS) {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null
                            )
                        },
                        placeholder = {
                            Text(Translations.uiText("admin_search_hint", language))
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_search_input")
                    )
                }

                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(AdminUserFilter.entries, key = { it.name }) { filter ->
                            FilterChip(
                                selected = activeFilter == filter,
                                onClick = {
                                    haptics.choicePick()
                                    activeFilter = filter
                                },
                                label = { Text(Translations.uiText(filter.key, language)) }
                            )
                        }
                    }
                }

                when (usersState) {
                    is UiState.Loading -> {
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
                                    text = usersState.message,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }

                    is UiState.Success -> {
                        if (filteredUsers.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = Translations.uiText("admin_no_users", language),
                                        style = MaterialTheme.typography.bodyLarge,
                                        modifier = Modifier.padding(20.dp)
                                    )
                                }
                            }
                        } else {
                            items(filteredUsers, key = { it.userId.ifBlank { it.id } }) { user ->
                                val uid = user.userId.ifBlank { user.id }
                                val isPro = user.planEnum() == SubscriptionPlan.PRO
                                val isTargetAdmin = uid == currentAdminUid || VipAccessPolicy.isAdmin(user.email)

                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 2.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(
                                            width = 1.2.dp,
                                            color = when {
                                                user.banned -> ErrorRed.copy(alpha = 0.6f)
                                                isPro -> GoldAccent.copy(alpha = 0.65f)
                                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                            },
                                            shape = RoundedCornerShape(20.dp)
                                        )
                                        .testTag("admin_user_card_$uid")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            UserAvatar(
                                                displayName = user.displayName,
                                                photoBase64 = user.photoBase64,
                                                online = !user.banned,
                                                size = 48.dp
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = user.displayName.ifBlank {
                                                        Translations.uiText("default_learner_name", language)
                                                    },
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (user.email.isNotBlank()) {
                                                    EnglishText(
                                                        text = user.email,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                EnglishText(
                                                    text = "${user.currentLevel} • ${user.xp} XP • ${user.streakDays}d",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            Column(
                                                horizontalAlignment = Alignment.End,
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(50.dp),
                                                    color = if (isPro) GoldAccent.copy(alpha = 0.20f)
                                                    else MaterialTheme.colorScheme.surfaceVariant
                                                ) {
                                                    Text(
                                                        text = if (isPro) "PRO" else "BASIC",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = if (isPro) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                    )
                                                }
                                                if (user.banned) {
                                                    Surface(
                                                        shape = RoundedCornerShape(50.dp),
                                                        color = ErrorRed.copy(alpha = 0.16f)
                                                    ) {
                                                        Text(
                                                            text = Translations.uiText("banned_badge", language),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = ErrorRed,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        if (!isTargetAdmin) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Button(
                                                    onClick = {
                                                        haptics.choicePick()
                                                        onSetUserPlan(
                                                            uid,
                                                            if (isPro) SubscriptionPlan.BASIC else SubscriptionPlan.PRO
                                                        )
                                                    },
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = if (isPro) MaterialTheme.colorScheme.surfaceVariant else GoldAccent,
                                                        contentColor = if (isPro) MaterialTheme.colorScheme.onSurface else Color.White
                                                    ),
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .testTag("admin_plan_btn_$uid")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.WorkspacePremium,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.size(6.dp))
                                                    Text(
                                                        text = Translations.uiText(
                                                            if (isPro) "downgrade_to_basic_btn" else "upgrade_to_pro_btn",
                                                            language
                                                        ),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }

                                                OutlinedButton(
                                                    onClick = {
                                                        haptics.heavyButton()
                                                        onSetUserBanned(uid, !user.banned)
                                                    },
                                                    colors = ButtonDefaults.outlinedButtonColors(
                                                        contentColor = if (user.banned) SuccessGreen else ErrorRed
                                                    ),
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .testTag("admin_ban_btn_$uid")
                                                ) {
                                                    Icon(
                                                        imageVector = if (user.banned) Icons.Rounded.CheckCircle else Icons.Rounded.Block,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.size(6.dp))
                                                    Text(
                                                        text = Translations.uiText(
                                                            if (user.banned) "unban_user_btn" else "ban_user_btn",
                                                            language
                                                        ),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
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
            } else {
                when (supportRequestsState) {
                    is UiState.Loading -> {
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
                                    text = supportRequestsState.message,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }

                    is UiState.Success -> {
                        if (requests.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = Translations.uiText("admin_no_requests", language),
                                        style = MaterialTheme.typography.bodyLarge,
                                        modifier = Modifier.padding(20.dp)
                                    )
                                }
                            }
                        } else {
                            items(requests, key = { it.id.ifBlank { it.userId } }) { req ->
                                val reqId = req.id.ifBlank { req.userId }
                                val isPending = req.status == "pending"
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 2.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(
                                            1.dp,
                                            if (isPending) GoldAccent.copy(alpha = 0.65f)
                                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                                            RoundedCornerShape(20.dp)
                                        )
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
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = req.displayName.ifBlank { req.userEmail },
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                if (req.userEmail.isNotBlank()) {
                                                    EnglishText(
                                                        text = req.userEmail,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(50.dp),
                                                color = when (req.status) {
                                                    "approved" -> SuccessGreen.copy(alpha = 0.16f)
                                                    "rejected" -> ErrorRed.copy(alpha = 0.16f)
                                                    else -> GoldAccent.copy(alpha = 0.18f)
                                                }
                                            ) {
                                                Text(
                                                    text = req.status.uppercase(),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = when (req.status) {
                                                        "approved" -> SuccessGreen
                                                        "rejected" -> ErrorRed
                                                        else -> GoldAccent
                                                    },
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }

                                        if (req.note.isNotBlank()) {
                                            Text(
                                                text = req.note,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        if (isPending) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Button(
                                                    onClick = {
                                                        haptics.celebrate()
                                                        onResolveSupportRequest(reqId, req.userId, true)
                                                    },
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = SuccessGreen,
                                                        contentColor = Color.White
                                                    ),
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.CheckCircle,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.size(6.dp))
                                                    Text(
                                                        text = Translations.uiText("admin_approve_pro_btn", language),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }

                                                OutlinedButton(
                                                    onClick = {
                                                        haptics.tap()
                                                        onResolveSupportRequest(reqId, req.userId, false)
                                                    },
                                                    colors = ButtonDefaults.outlinedButtonColors(
                                                        contentColor = ErrorRed
                                                    ),
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Close,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.size(6.dp))
                                                    Text(
                                                        text = Translations.uiText("admin_reject_request_btn", language),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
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

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}

@Composable
private fun AdminStatPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.16f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            EnglishText(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
