package com.example.ui.auth

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import android.util.Patterns
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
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
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.BluePrimaryDark
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBackgroundBottom
import com.example.ui.theme.LightBackground
import com.example.ui.theme.LightBackgroundBottom
import com.example.ui.theme.SkySecondary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenShadow
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.security.MessageDigest

private tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun getAppSigningSha1(context: Context): String? {
    return try {
        val pm = context.packageManager
        val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val pkgInfo = pm.getPackageInfo(
                context.packageName,
                PackageManager.GET_SIGNING_CERTIFICATES
            )
            val signingInfo = pkgInfo.signingInfo
            if (signingInfo == null) null
            else if (signingInfo.hasMultipleSigners()) signingInfo.apkContentsSigners
            else signingInfo.signingCertificateHistory
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES).signatures
        }
        val certBytes = signatures?.firstOrNull()?.toByteArray() ?: return null
        val digest = MessageDigest.getInstance("SHA-1").digest(certBytes)
        digest.joinToString(":") { "%02X".format(it) }
    } catch (e: Exception) {
        Log.w("Auth", "Could not read app SHA-1", e)
        null
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
}

private fun mapFirebaseAuthError(error: Exception, language: NativeLanguage): String {
    if (error is FirebaseNetworkException) {
        return Translations.uiText("auth_network_error", language)
    }
    val code = (error as? FirebaseAuthException)?.errorCode.orEmpty()
    val rawMsg = error.message.orEmpty()
    return when {
        code == "ERROR_OPERATION_NOT_ALLOWED" ||
            rawMsg.contains("OPERATION_NOT_ALLOWED", ignoreCase = true) ||
            rawMsg.contains("CONFIGURATION_NOT_FOUND", ignoreCase = true) ->
            Translations.uiText("auth_email_not_enabled", language)

        code in setOf(
            "ERROR_INVALID_CREDENTIAL",
            "ERROR_WRONG_PASSWORD",
            "ERROR_USER_NOT_FOUND",
            "ERROR_INVALID_LOGIN_CREDENTIALS"
        ) || rawMsg.contains("INVALID_LOGIN_CREDENTIALS", ignoreCase = true) ->
            Translations.uiText("auth_wrong_credentials", language)

        code == "ERROR_EMAIL_ALREADY_IN_USE" ->
            Translations.uiText("auth_email_exists", language)

        code == "ERROR_WEAK_PASSWORD" ->
            Translations.uiText("auth_short_password", language)

        code == "ERROR_INVALID_EMAIL" ->
            Translations.uiText("auth_invalid_email", language)

        rawMsg.contains("network", ignoreCase = true) ->
            Translations.uiText("auth_network_error", language)

        else -> error.localizedMessage ?: Translations.uiText("auth_wrong_credentials", language)
    }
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
    language: NativeLanguage = NativeLanguage.BADINI,
    onAuthSuccess: () -> Unit,
    onAuthError: (message: String, showSha1Hint: Boolean) -> Unit,
    scope: CoroutineScope
) {
    val activity = context.findActivity() ?: run {
        onAuthError("Unable to launch Google Sign-In without an Activity context", false)
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Google Sign-In configuration missing: default_web_client_id not found", true)
        return
    }

    scope.launch {
        try {
            val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
            val primaryRequest = GetCredentialRequest.Builder()
                .addCredentialOption(signInOption)
                .build()

            val result = try {
                credentialManager.getCredential(activity, primaryRequest)
            } catch (primaryEx: GetCredentialException) {
                if (primaryEx is GetCredentialCancellationException) {
                    throw primaryEx
                }
                // Fallback to GetGoogleIdOption(filterByAuthorizedAccounts = false) if GetSignInWithGoogleOption
                // has no matching credentials or provider issues on this OEM build.
                val fallbackOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(clientId)
                    .setAutoSelectEnabled(false)
                    .build()
                val fallbackRequest = GetCredentialRequest.Builder()
                    .addCredentialOption(fallbackOption)
                    .build()
                credentialManager.getCredential(activity, fallbackRequest)
            }

            val cred = result.credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("Unexpected credential type: ${cred.type}", false)
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In cancelled/aborted: ${e.message}", e)
            // On Samsung/CredentialManager, selecting a Google account often surfaces as cancellation
            // when the APK's SHA-1 does not match the Firebase Console OAuth client.
            val msg = e.message.orEmpty()
            val looksLikeConfig = msg.contains("10") ||
                msg.contains("16") ||
                msg.contains("developer", ignoreCase = true) ||
                msg.contains("reauth", ignoreCase = true) ||
                msg.contains("caller", ignoreCase = true)
            onAuthError(
                if (looksLikeConfig) {
                    Translations.uiText("auth_google_sha1_error", language)
                } else {
                    Translations.uiText("auth_google_cancelled", language)
                },
                true
            )
        } catch (e: NoCredentialException) {
            Log.e("Auth", "No Google credentials found / SHA-1 mismatch", e)
            onAuthError(Translations.uiText("auth_google_sha1_error", language), true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            val raw = e.message.orEmpty()
            val isConfigIssue = raw.contains("10") ||
                raw.contains("12500") ||
                raw.contains("DEVELOPER_ERROR", ignoreCase = true) ||
                raw.contains("SHA", ignoreCase = true) ||
                raw.contains("28444") ||
                raw.contains("credential", ignoreCase = true)
            onAuthError(
                if (isConfigIssue) Translations.uiText("auth_google_sha1_error", language)
                else e.localizedMessage ?: Translations.uiText("auth_google_cancelled", language),
                isConfigIssue
            )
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
    SIGN_IN,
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
    onAuthBusyChanged: (Boolean) -> Unit = {},
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = rememberHapticsManager()
    val credentialManager = remember { CredentialManager.create(context) }
    val appSha1 = remember(context) { getAppSigningSha1(context) }

    var mode by remember { mutableStateOf(OnboardingMode.WELCOME) }
    var wizardStep by remember { mutableIntStateOf(0) } // 0: Lang, 1: Level, 2: Pace, 3: StartPoint, 4: SignUp/In
    var chosenFamiliarity by remember { mutableIntStateOf(1) } // 1..5
    var chosenPlacement by remember { mutableStateOf(true) }

    var fullNameInput by remember { mutableStateOf("") }
    var emailInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var statusNotice by remember { mutableStateOf<String?>(null) }
    var showSha1Hint by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope
        )
    }

    when (mode) {
        OnboardingMode.WIZARD -> {
            BackHandler {
                haptics.tap()
                errorMessage = null
                statusNotice = null
                if (wizardStep > 0) wizardStep-- else mode = OnboardingMode.WELCOME
            }
        }
        OnboardingMode.SIGN_IN -> {
            BackHandler {
                haptics.tap()
                errorMessage = null
                statusNotice = null
                mode = OnboardingMode.WELCOME
            }
        }
        OnboardingMode.WELCOME -> Unit
    }

    fun launchGoogleSignIn() {
        errorMessage = null
        statusNotice = null
        showSha1Hint = false
        isLoading = true
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            language = selectedLanguage,
            onAuthSuccess = {
                isLoading = false
                haptics.success()
                onAuthSuccess()
            },
            onAuthError = { msg, suggestSha1 ->
                isLoading = false
                haptics.error()
                errorMessage = msg
                showSha1Hint = suggestSha1
            },
            scope = scope
        )
    }

    fun signInWithEmail() {
        val cleanEmail = emailInput.trim()
        errorMessage = null
        statusNotice = null
        showSha1Hint = false
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            haptics.error()
            errorMessage = Translations.uiText("auth_invalid_email", selectedLanguage)
            return
        }
        if (passwordInput.length < 6) {
            haptics.error()
            errorMessage = Translations.uiText("auth_short_password", selectedLanguage)
            return
        }
        isLoading = true
        scope.launch {
            try {
                onAuthBusyChanged(true)
                Firebase.auth.signInWithEmailAndPassword(cleanEmail, passwordInput).await()
                Firebase.auth.currentUser?.reload()?.await()
                isLoading = false
                onAuthBusyChanged(false)
                haptics.success()
                onAuthSuccess()
            } catch (e: CancellationException) {
                onAuthBusyChanged(false)
                throw e
            } catch (e: Exception) {
                onAuthBusyChanged(false)
                isLoading = false
                haptics.error()
                errorMessage = mapFirebaseAuthError(e, selectedLanguage)
            }
        }
    }

    fun signUpWithEmail() {
        val cleanName = fullNameInput.trim()
        val cleanEmail = emailInput.trim()
        errorMessage = null
        statusNotice = null
        showSha1Hint = false
        if (cleanName.isBlank()) {
            haptics.error()
            errorMessage = Translations.uiText("auth_missing_name", selectedLanguage)
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            haptics.error()
            errorMessage = Translations.uiText("auth_invalid_email", selectedLanguage)
            return
        }
        if (passwordInput.length < 6) {
            haptics.error()
            errorMessage = Translations.uiText("auth_short_password", selectedLanguage)
            return
        }
        onSelectPlacementIntent(chosenPlacement)
        isLoading = true
        scope.launch {
            try {
                onAuthBusyChanged(true)
                val result = Firebase.auth.createUserWithEmailAndPassword(cleanEmail, passwordInput).await()
                withContext(NonCancellable) {
                    result.user?.let { createdUser ->
                        runCatching {
                            createdUser.updateProfile(
                                userProfileChangeRequest { displayName = cleanName }
                            ).await()
                            createdUser.reload().await()
                        }
                    }
                }
                isLoading = false
                onAuthBusyChanged(false)
                haptics.success()
                onAuthSuccess()
            } catch (e: CancellationException) {
                onAuthBusyChanged(false)
                throw e
            } catch (e: Exception) {
                onAuthBusyChanged(false)
                isLoading = false
                haptics.error()
                errorMessage = mapFirebaseAuthError(e, selectedLanguage)
            }
        }
    }

    fun sendPasswordReset() {
        val cleanEmail = emailInput.trim()
        errorMessage = null
        statusNotice = null
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            haptics.error()
            errorMessage = Translations.uiText("auth_invalid_email", selectedLanguage)
            return
        }
        isLoading = true
        scope.launch {
            try {
                Firebase.auth.sendPasswordResetEmail(cleanEmail).await()
                isLoading = false
                haptics.success()
                statusNotice = Translations.uiText("password_reset_sent", selectedLanguage)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                isLoading = false
                haptics.error()
                errorMessage = mapFirebaseAuthError(e, selectedLanguage)
            }
        }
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
            .imePadding()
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
                        appSha1 = if (showSha1Hint) appSha1 else null,
                        onSelectLanguage = {
                            haptics.choicePick()
                            onSelectLanguage(it)
                        },
                        onToggleTheme = {
                            haptics.tap()
                            onToggleTheme()
                        },
                        onGetStarted = {
                            errorMessage = null
                            statusNotice = null
                            showSha1Hint = false
                            mode = OnboardingMode.WIZARD
                            wizardStep = 0
                        },
                        onAlreadyHaveAccount = {
                            errorMessage = null
                            statusNotice = null
                            showSha1Hint = false
                            onSelectPlacementIntent(false)
                            mode = OnboardingMode.SIGN_IN
                        }
                    )
                }

                OnboardingMode.SIGN_IN -> {
                    EmailSignInScreen(
                        selectedLanguage = selectedLanguage,
                        email = emailInput,
                        password = passwordInput,
                        isLoading = isLoading,
                        errorMessage = errorMessage,
                        statusNotice = statusNotice,
                        appSha1 = if (showSha1Hint) appSha1 else null,
                        onEmailChange = { emailInput = it },
                        onPasswordChange = { passwordInput = it },
                        onBack = {
                            haptics.tap()
                            errorMessage = null
                            statusNotice = null
                            mode = OnboardingMode.WELCOME
                        },
                        onSignInEmail = { signInWithEmail() },
                        onForgotPassword = { sendPasswordReset() },
                        onGoogleSignIn = { launchGoogleSignIn() },
                        onSwitchToSignUp = {
                            haptics.tap()
                            errorMessage = null
                            statusNotice = null
                            showSha1Hint = false
                            mode = OnboardingMode.WIZARD
                            wizardStep = 4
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
                        fullName = fullNameInput,
                        email = emailInput,
                        password = passwordInput,
                        isLoading = isLoading,
                        errorMessage = errorMessage,
                        appSha1 = if (showSha1Hint) appSha1 else null,
                        onBack = {
                            haptics.tap()
                            errorMessage = null
                            statusNotice = null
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
                        onFullNameChange = { fullNameInput = it },
                        onEmailChange = { emailInput = it },
                        onPasswordChange = { passwordInput = it },
                        onSignUpEmail = { signUpWithEmail() },
                        onGoogleSignIn = {
                            onSelectPlacementIntent(chosenPlacement)
                            launchGoogleSignIn()
                        },
                        onSwitchToSignIn = {
                            haptics.tap()
                            errorMessage = null
                            statusNotice = null
                            showSha1Hint = false
                            onSelectPlacementIntent(false)
                            mode = OnboardingMode.SIGN_IN
                        },
                        onNextStep = {
                            if (wizardStep < 4) {
                                wizardStep++
                            } else {
                                signUpWithEmail()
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
    appSha1: String?,
    onSelectLanguage: (NativeLanguage) -> Unit,
    onToggleTheme: () -> Unit,
    onGetStarted: () -> Unit,
    onAlreadyHaveAccount: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "welcomeHeroAnim")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logoFloat"
    )
    val badgePulse by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "badgePulse"
    )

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

        // Center Hero Zimanek Z-Logo + Animated Mascot + Wordmark
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            Box(
                modifier = Modifier.size(188.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(176.dp)
                        .graphicsLayer {
                            scaleX = badgePulse
                            scaleY = badgePulse
                        }
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    SkySecondary.copy(alpha = 0.28f),
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.16f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                Image(
                    painter = painterResource(id = R.drawable.ic_zimanek_logo),
                    contentDescription = "Zimanek Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(124.dp)
                        .offset(y = floatOffset.dp)
                        .shadow(14.dp, RoundedCornerShape(32.dp))
                        .clip(RoundedCornerShape(32.dp))
                        .border(2.5.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(32.dp))
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-2).dp, y = (-2).dp)
                ) {
                    MascotNotebookBuddy(size = 76.dp)
                }
            }

            EnglishText(
                text = "Zimanek",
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

        // Bottom CTA buttons
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!errorMessage.isNullOrBlank()) {
                AuthErrorBanner(
                    message = errorMessage,
                    appSha1 = appSha1,
                    language = selectedLanguage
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
private fun EmailSignInScreen(
    selectedLanguage: NativeLanguage,
    email: String,
    password: String,
    isLoading: Boolean,
    errorMessage: String?,
    statusNotice: String?,
    appSha1: String?,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onBack: () -> Unit,
    onSignInEmail: () -> Unit,
    onForgotPassword: () -> Unit,
    onGoogleSignIn: () -> Unit,
    onSwitchToSignUp: () -> Unit
) {
    var passwordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 560.dp)
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("sign_in_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back"
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_zimanek_logo),
                    contentDescription = "Zimanek",
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                EnglishText(
                    text = "Zimanek",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.width(48.dp))
        }

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.5.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
                    RoundedCornerShape(24.dp)
                )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = Translations.uiText("auth_sign_in_title", selectedLanguage),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = Translations.uiText("sign_in_subtitle", selectedLanguage),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = onEmailChange,
                        label = { Text(Translations.uiText("email_label", selectedLanguage)) },
                        leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sign_in_email_input")
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = onPasswordChange,
                        label = { Text(Translations.uiText("password_label", selectedLanguage)) },
                        leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                        trailingIcon = {
                            IconButton(
                                onClick = { passwordVisible = !passwordVisible },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (passwordVisible) "Hide password" else "Show password"
                                )
                            }
                        },
                        singleLine = true,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { if (!isLoading) onSignInEmail() }),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sign_in_password_input")
                    )
                }

                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    TextButton(
                        onClick = onForgotPassword,
                        enabled = !isLoading,
                        modifier = Modifier.testTag("forgot_password_button")
                    ) {
                        Text(
                            text = Translations.uiText("forgot_password_btn", selectedLanguage),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                if (!statusNotice.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SuccessGreen.copy(alpha = 0.14f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, SuccessGreen.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    ) {
                        Text(
                            text = statusNotice,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SuccessGreen,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                if (!errorMessage.isNullOrBlank()) {
                    AuthErrorBanner(
                        message = errorMessage,
                        appSha1 = appSha1,
                        language = selectedLanguage
                    )
                }

                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.padding(10.dp),
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    TactileButton(
                        text = Translations.uiText("sign_in_email_btn", selectedLanguage),
                        onClick = onSignInEmail,
                        containerColor = MaterialTheme.colorScheme.primary,
                        shadowColor = BluePrimaryDark,
                        testTag = "sign_in_email_button"
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f))
                        Text(
                            text = Translations.uiText("or_divider", selectedLanguage),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        HorizontalDivider(modifier = Modifier.weight(1f))
                    }

                    TactileButton(
                        text = Translations.uiText("sign_in_google", selectedLanguage),
                        onClick = onGoogleSignIn,
                        containerColor = MaterialTheme.colorScheme.surface,
                        shadowColor = MaterialTheme.colorScheme.outline,
                        contentColor = MaterialTheme.colorScheme.primary,
                        borderColor = MaterialTheme.colorScheme.outline,
                        testTag = "google_sign_in_button"
                    )
                }
            }
        }

        TextButton(
            onClick = onSwitchToSignUp,
            enabled = !isLoading,
            modifier = Modifier.testTag("switch_to_sign_up_button")
        ) {
            Text(
                text = Translations.uiText("switch_to_sign_up", selectedLanguage),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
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
    fullName: String,
    email: String,
    password: String,
    isLoading: Boolean,
    errorMessage: String?,
    appSha1: String?,
    onBack: () -> Unit,
    onSelectLanguage: (NativeLanguage) -> Unit,
    onSelectFamiliarity: (Int) -> Unit,
    onSelectDailyGoal: (DailyGoalPace) -> Unit,
    onSelectPlacement: (Boolean) -> Unit,
    onFullNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSignUpEmail: () -> Unit,
    onGoogleSignIn: () -> Unit,
    onSwitchToSignIn: () -> Unit,
    onNextStep: () -> Unit
) {
    val progress by animateFloatAsState(
        targetValue = (step + 1) / 5f,
        animationSpec = tween(320),
        label = "onbProgress"
    )
    var passwordVisible by remember { mutableStateOf(false) }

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
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                                    RoundedCornerShape(22.dp)
                                )
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = Translations.uiText("auth_sign_up_title", selectedLanguage),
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

                                OutlinedTextField(
                                    value = fullName,
                                    onValueChange = { onFullNameChange(it.take(50)) },
                                    label = { Text(Translations.uiText("full_name_label", selectedLanguage)) },
                                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("sign_up_name_input")
                                )

                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    OutlinedTextField(
                                        value = email,
                                        onValueChange = onEmailChange,
                                        label = { Text(Translations.uiText("email_label", selectedLanguage)) },
                                        leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Email,
                                            imeAction = ImeAction.Next
                                        ),
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("sign_up_email_input")
                                    )

                                    OutlinedTextField(
                                        value = password,
                                        onValueChange = onPasswordChange,
                                        label = { Text(Translations.uiText("password_label", selectedLanguage)) },
                                        leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                                        trailingIcon = {
                                            IconButton(
                                                onClick = { passwordVisible = !passwordVisible },
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            ) {
                                                Icon(
                                                    imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                                    contentDescription = if (passwordVisible) "Hide password" else "Show password"
                                                )
                                            }
                                        },
                                        singleLine = true,
                                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Password,
                                            imeAction = ImeAction.Done
                                        ),
                                        keyboardActions = KeyboardActions(onDone = { if (!isLoading) onSignUpEmail() }),
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("sign_up_password_input")
                                    )
                                }

                                if (!errorMessage.isNullOrBlank()) {
                                    AuthErrorBanner(
                                        message = errorMessage,
                                        appSha1 = appSha1,
                                        language = selectedLanguage
                                    )
                                }

                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.padding(8.dp),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                } else {
                                    TactileButton(
                                        text = Translations.uiText("create_account_btn", selectedLanguage),
                                        onClick = onSignUpEmail,
                                        containerColor = SuccessGreen,
                                        shadowColor = SuccessGreenShadow,
                                        testTag = "create_account_button"
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        HorizontalDivider(modifier = Modifier.weight(1f))
                                        Text(
                                            text = Translations.uiText("or_divider", selectedLanguage),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        HorizontalDivider(modifier = Modifier.weight(1f))
                                    }

                                    TactileButton(
                                        text = Translations.uiText("sign_in_google", selectedLanguage),
                                        onClick = onGoogleSignIn,
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        shadowColor = MaterialTheme.colorScheme.outline,
                                        contentColor = MaterialTheme.colorScheme.primary,
                                        borderColor = MaterialTheme.colorScheme.outline,
                                        testTag = "google_sign_in_button"
                                    )

                                    TextButton(
                                        onClick = onSwitchToSignIn,
                                        modifier = Modifier.testTag("switch_to_sign_in_button")
                                    ) {
                                        Text(
                                            text = Translations.uiText("switch_to_sign_in", selectedLanguage),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (step < 4) {
            Spacer(modifier = Modifier.height(12.dp))
            TactileButton(
                text = Translations.uiText("continue_btn", selectedLanguage),
                onClick = onNextStep,
                testTag = "onboarding_continue_button"
            )
        }
    }
}

@Composable
private fun AuthErrorBanner(
    message: String,
    appSha1: String?,
    language: NativeLanguage
) {
    val context = LocalContext.current
    var copied by remember(appSha1) { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
                textAlign = TextAlign.Center
            )
            if (!appSha1.isNullOrBlank()) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    EnglishText(
                        text = appSha1,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        textAlign = TextAlign.Center
                    )
                }
                OutlinedButton(
                    onClick = {
                        copyToClipboard(context, "Zimanek SHA-1", appSha1)
                        copied = true
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("copy_sha1_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (copied) {
                            Translations.uiText("sha1_copied", language)
                        } else {
                            Translations.uiText("tap_to_copy_sha1", language)
                        }
                    )
                }
            }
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
