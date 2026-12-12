package com.example.ui.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.audio.rememberHapticsManager
import com.example.data.Translations
import com.example.model.DailyGoalPace
import com.example.model.NativeLanguage
import com.example.model.ThemeMode
import com.example.ui.components.BookIllustration
import com.example.ui.components.CompassIllustration
import com.example.ui.components.EnglishText
import com.example.ui.components.MascotNotebookBuddy
import com.example.ui.components.SignalStrengthIcon
import com.example.ui.components.TactileButton
import androidx.compose.foundation.isSystemInDarkTheme
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.BluePrimaryDark
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBackgroundBottom
import com.example.ui.theme.LightBackground
import com.example.ui.theme.LightBackgroundBottom
import com.example.ui.theme.SkySecondary
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val activity = context.findActivity() ?: run {
        onUnauthenticated()
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val activity = context.findActivity() ?: run {
        onAuthError("Unable to launch Google Sign-In without an Activity context")
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Google Sign-In configuration missing: default_web_client_id not found")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("Unexpected credential type")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Sign in failed")
        }
    }
}

fun signOutUser(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}

private enum class OnboardingMode {
    WELCOME,
    WIZARD
}

@Composable
fun AuthScreen(
    selectedLanguage: NativeLanguage,
    themeMode: ThemeMode,
    dailyGoalPace: DailyGoalPace = DailyGoalPace.REGULAR,
    onSelectLanguage: (NativeLanguage) -> Unit,
    onSelectDailyGoal: (DailyGoalPace) -> Unit = {},
    onSelectPlacementIntent: (Boolean) -> Unit = {},
    onToggleTheme: () -> Unit,
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = rememberHapticsManager()
    val credentialManager = remember { CredentialManager.create(context) }

    var mode by remember { mutableStateOf(OnboardingMode.WELCOME) }
    var wizardStep by remember { mutableIntStateOf(0) } // 0: Lang, 1: Level, 2: Pace, 3: StartPoint, 4: SignIn
    var chosenFamiliarity by remember { mutableIntStateOf(1) } // 1..5
    var chosenPlacement by remember { mutableStateOf(true) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope
        )
    }

    if (mode == OnboardingMode.WIZARD) {
        BackHandler {
            haptics.tap()
            if (wizardStep > 0) wizardStep-- else mode = OnboardingMode.WELCOME
        }
    }

    fun launchGoogleSignIn() {
        errorMessage = null
        isLoading = true
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                isLoading = false
                haptics.success()
                onAuthSuccess()
            },
            onAuthError = { msg ->
                isLoading = false
                haptics.error()
                errorMessage = msg
            },
            scope = scope,
            onAuthCancelled = { isLoading = false }
        )
    }

    val isDark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val bgTop = if (isDark) DarkBackground else Color(0xFFFFFFFF)
    val bgBottom = if (isDark) DarkBackgroundBottom else LightBackgroundBottom

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        bgTop,
                        if (isDark) DarkBackground else LightBackground,
                        bgBottom
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        AnimatedContent(
            targetState = mode,
            transitionSpec = {
                fadeIn(tween(260)) togetherWith fadeOut(tween(220))
            },
            label = "authMode"
        ) { currentMode ->
            when (currentMode) {
                OnboardingMode.WELCOME -> {
                    WelcomeScreen(
                        selectedLanguage = selectedLanguage,
                        themeMode = themeMode,
                        isLoading = isLoading,
                        errorMessage = errorMessage,
                        onSelectLanguage = {
                            haptics.choicePick()
                            onSelectLanguage(it)
                        },
                        onToggleTheme = {
                            haptics.tap()
                            onToggleTheme()
                        },
                        onGetStarted = {
                            mode = OnboardingMode.WIZARD
                            wizardStep = 0
                        },
                        onAlreadyHaveAccount = {
                            onSelectPlacementIntent(false)
                            launchGoogleSignIn()
                        }
                    )
                }

                OnboardingMode.WIZARD -> {
                    OnboardingWizard(
                        step = wizardStep,
                        selectedLanguage = selectedLanguage,
                        chosenFamiliarity = chosenFamiliarity,
                        dailyGoalPace = dailyGoalPace,
                        chosenPlacement = chosenPlacement,
                        isLoading = isLoading,
                        errorMessage = errorMessage,
                        onBack = {
                            haptics.tap()
                            if (wizardStep > 0) wizardStep-- else mode = OnboardingMode.WELCOME
                        },
                        onSelectLanguage = {
                            haptics.choicePick()
                            onSelectLanguage(it)
                        },
                        onSelectFamiliarity = {
                            haptics.choicePick()
                            chosenFamiliarity = it
                        },
                        onSelectDailyGoal = {
                            haptics.choicePick()
                            onSelectDailyGoal(it)
                        },
                        onSelectPlacement = { wantPlacement ->
                            haptics.choicePick()
                            chosenPlacement = wantPlacement
                            onSelectPlacementIntent(wantPlacement)
                        },
                        onNextStep = {
                            if (wizardStep < 4) {
                                wizardStep++
                            } else {
                                onSelectPlacementIntent(chosenPlacement)
                                launchGoogleSignIn()
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun WelcomeScreen(
    selectedLanguage: NativeLanguage,
    themeMode: ThemeMode,
    isLoading: Boolean,
    errorMessage: String?,
    onSelectLanguage: (NativeLanguage) -> Unit,
    onToggleTheme: () -> Unit,
    onGetStarted: () -> Unit,
    onAlreadyHaveAccount: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 560.dp)
            .padding(horizontal = 22.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top bar: quick language chips + theme toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NativeLanguage.entries.forEach { lang ->
                    val active = lang == selectedLanguage
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (active) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surface
                            )
                            .border(
                                width = 1.5.dp,
                                color = if (active) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outline,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { onSelectLanguage(lang) }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("welcome_lang_${lang.code}")
                    ) {
                        Text(
                            text = lang.shortLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape)
                    .testTag("auth_theme_toggle")
            ) {
                Icon(
                    imageVector = if (themeMode == ThemeMode.DARK) {
                        Icons.Rounded.LightMode
                    } else {
                        Icons.Rounded.DarkMode
                    },
                    contentDescription = "Toggle theme",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Center Hero Mascot + Wordmark
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(vertical = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(172.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                SkySecondary.copy(alpha = 0.24f),
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.14f),
                                Color.Transparent
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                MascotNotebookBuddy(size = 140.dp)
            }

            EnglishText(
                text = "FluentPath",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = Translations.uiText("app_tagline", selectedLanguage),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
        }

        // Bottom CTA buttons matching Duolingo Welcome Screen
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!errorMessage.isNullOrBlank()) {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }

            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.padding(18.dp),
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                TactileButton(
                    text = Translations.uiText("get_started_btn", selectedLanguage),
                    onClick = onGetStarted,
                    containerColor = MaterialTheme.colorScheme.primary,
                    shadowColor = BluePrimaryDark,
                    testTag = "get_started_button"
                )

                TactileButton(
                    text = Translations.uiText("already_have_account_btn", selectedLanguage),
                    onClick = onAlreadyHaveAccount,
                    containerColor = MaterialTheme.colorScheme.surface,
                    shadowColor = MaterialTheme.colorScheme.outline,
                    contentColor = MaterialTheme.colorScheme.primary,
                    borderColor = MaterialTheme.colorScheme.outline,
                    testTag = "already_account_button"
                )
            }
        }
    }
}

@Composable
private fun OnboardingWizard(
    step: Int,
    selectedLanguage: NativeLanguage,
    chosenFamiliarity: Int,
    dailyGoalPace: DailyGoalPace,
    chosenPlacement: Boolean,
    isLoading: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onSelectLanguage: (NativeLanguage) -> Unit,
    onSelectFamiliarity: (Int) -> Unit,
    onSelectDailyGoal: (DailyGoalPace) -> Unit,
    onSelectPlacement: (Boolean) -> Unit,
    onNextStep: () -> Unit
) {
    val progress by animateFloatAsState(
        targetValue = (step + 1) / 5f,
        animationSpec = tween(320),
        label = "onbProgress"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 580.dp)
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        // Top back + progress bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("onboarding_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back"
                )
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .weight(1f)
                    .height(14.dp)
                    .clip(RoundedCornerShape(10.dp)),
                color = BluePrimary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Mascot + Speech Bubble prompt
        val bubbleKey = when (step) {
            0 -> "onboarding_lang_bubble"
            1 -> "onboarding_level_bubble"
            2 -> "onboarding_pace_bubble"
            3 -> "onboarding_start_bubble"
            else -> "onboarding_signin_bubble"
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MascotNotebookBuddy(size = 86.dp)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .weight(1f)
                    .border(
                        1.5.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                        RoundedCornerShape(18.dp)
                    )
            ) {
                Text(
                    text = Translations.uiText(bubbleKey, selectedLanguage),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Step Content
        AnimatedContent(
            targetState = step,
            modifier = Modifier.weight(1f),
            transitionSpec = {
                (slideInHorizontally { it / 3 } + fadeIn(tween(220))) togetherWith
                    (slideOutHorizontally { -it / 3 } + fadeOut(tween(180)))
            },
            label = "wizardStep"
        ) { currentStep ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (currentStep) {
                    0 -> {
                        NativeLanguage.entries.forEach { lang ->
                            val isSelected = lang == selectedLanguage
                            val descKey = when (lang) {
                                NativeLanguage.BADINI -> "language_badini_desc"
                                NativeLanguage.SORANI -> "language_sorani_desc"
                                NativeLanguage.ARABIC -> "language_arabic_desc"
                            }
                            SelectableOptionCard(
                                selected = isSelected,
                                onClick = { onSelectLanguage(lang) },
                                testTag = "lang_option_${lang.code}"
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(
                                                    if (isSelected) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.surfaceVariant
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Translate,
                                                contentDescription = null,
                                                tint = if (isSelected) Color.White else MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = lang.nativeLabel,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = Translations.uiText(descKey, lang),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Selected",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        for (lvl in 1..5) {
                            val isSelected = chosenFamiliarity == lvl
                            SelectableOptionCard(
                                selected = isSelected,
                                onClick = { onSelectFamiliarity(lvl) },
                                testTag = "familiarity_$lvl"
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    SignalStrengthIcon(
                                        activeBars = lvl,
                                        activeColor = if (isSelected) BluePrimary else SkySecondary
                                    )
                                    Text(
                                        text = Translations.uiText("eng_lvl_$lvl", selectedLanguage),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    2 -> {
                        DailyGoalPace.entries.forEach { pace ->
                            val isSelected = dailyGoalPace == pace
                            SelectableOptionCard(
                                selected = isSelected,
                                onClick = { onSelectDailyGoal(pace) },
                                testTag = "pace_${pace.minutesPerDay}"
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = Translations.uiText(pace.key, selectedLanguage),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = Translations.uiText("${pace.key}_tag", selectedLanguage),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    3 -> {
                        SelectableOptionCard(
                            selected = !chosenPlacement,
                            onClick = { onSelectPlacement(false) },
                            testTag = "start_scratch_card"
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                BookIllustration(size = 58.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = Translations.uiText("start_scratch_title", selectedLanguage),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = Translations.uiText("start_scratch_desc", selectedLanguage),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        SelectableOptionCard(
                            selected = chosenPlacement,
                            onClick = { onSelectPlacement(true) },
                            testTag = "start_placement_card"
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(SkySecondary)
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = Translations.uiText("recommended_badge", selectedLanguage),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    CompassIllustration(size = 58.dp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = Translations.uiText("find_level_title", selectedLanguage),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = Translations.uiText("find_level_desc", selectedLanguage),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    1.5.dp,
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                                    RoundedCornerShape(22.dp)
                                )
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = Translations.uiText("sign_in_title", selectedLanguage),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = Translations.uiText("sign_in_subtitle", selectedLanguage),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                if (!errorMessage.isNullOrBlank()) {
                                    Text(
                                        text = errorMessage,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.error,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (isLoading && step == 4) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else {
            TactileButton(
                text = if (step == 4) {
                    Translations.uiText("sign_in_google", selectedLanguage)
                } else {
                    Translations.uiText("continue_btn", selectedLanguage)
                },
                onClick = onNextStep,
                testTag = if (step == 4) "google_sign_in_button" else "onboarding_continue_button"
            )
        }
    }
}

@Composable
private fun SelectableOptionCard(
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        tonalElevation = if (selected) 3.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (selected) 2.dp else 1.5.dp,
                color = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                shape = RoundedCornerShape(18.dp)
            )
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            content()
        }
    }
}
