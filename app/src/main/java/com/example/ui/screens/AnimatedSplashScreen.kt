package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Translations
import com.example.model.NativeLanguage
import com.example.ui.components.EnglishText
import com.example.ui.theme.GoldAccent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AnimatedSplashScreen(
    language: NativeLanguage,
    onFinished: () -> Unit
) {
    val logoScale = remember { Animatable(0.55f) }
    val logoAlpha = remember { Animatable(0f) }
    val wordmarkAlpha = remember { Animatable(0f) }
    val wordmarkOffset = remember { Animatable(28f) }

    val pulseTransition = rememberInfiniteTransition(label = "zimanekSplashPulse")
    val ringScale by pulseTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.16f,
        animationSpec = infiniteRepeatable(
            animation = tween(1150, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ringScale"
    )
    val orbitAngle by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(5400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbitAngle"
    )

    LaunchedEffect(Unit) {
        launch {
            logoAlpha.animateTo(1f, animationSpec = tween(260))
        }
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch {
            delay(160L)
            wordmarkAlpha.animateTo(1f, animationSpec = tween(420))
        }
        launch {
            delay(160L)
            wordmarkOffset.animateTo(0f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
        }
        delay(1650L)
        onFinished()
    }

    // True full-screen edge-to-edge backdrop (no inset padding on root Box)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0D47C5),
                        Color(0xFF1161F8),
                        Color(0xFF1E78FF),
                        Color(0xFF0EA5E9)
                    )
                )
            )
            .testTag("animated_splash_screen")
    ) {
        // Soft decorative background glow orbs & orbiting learning sparkles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.44f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.18f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = size.minDimension * 0.55f
                ),
                radius = size.minDimension * 0.55f,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.06f),
                radius = size.minDimension * 0.36f,
                center = Offset(size.width * 0.14f, size.height * 0.16f)
            )
            drawCircle(
                color = GoldAccent.copy(alpha = 0.10f),
                radius = size.minDimension * 0.24f,
                center = Offset(size.width * 0.88f, size.height * 0.80f)
            )

            val orbitR = 132.dp.toPx()
            val rad1 = orbitAngle * (PI.toFloat() / 180f)
            val rad2 = (orbitAngle + 180f) * (PI.toFloat() / 180f)
            drawCircle(
                color = Color(0xFFFDE047).copy(alpha = 0.85f),
                radius = 5.dp.toPx(),
                center = Offset(cx + cos(rad1) * orbitR, cy + sin(rad1) * orbitR)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.78f),
                radius = 4.dp.toPx(),
                center = Offset(cx + cos(rad2) * orbitR, cy + sin(rad2) * orbitR)
            )
        }

        // Centered Hero Zimanek Logo + Wordmark
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp)
                .offset(y = (-16).dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .alpha(logoAlpha.value)
                    .scale(logoScale.value)
            ) {
                Box(
                    modifier = Modifier
                        .size(214.dp)
                        .scale(ringScale)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f))
                )
                Box(
                    modifier = Modifier
                        .size(176.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f))
                )
                Surface(
                    shape = RoundedCornerShape(38.dp),
                    color = Color(0xFF1161F8),
                    modifier = Modifier
                        .size(144.dp)
                        .shadow(22.dp, RoundedCornerShape(38.dp), ambientColor = Color(0xFF071E54))
                        .border(2.5.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(38.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_zimanek_logo),
                        contentDescription = "Zimanek Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Column(
                modifier = Modifier
                    .alpha(wordmarkAlpha.value)
                    .offset(y = wordmarkOffset.value.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EnglishText(
                    text = "Zimanek",
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontSize = 44.sp,
                        letterSpacing = 0.5.sp
                    ),
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Text(
                    text = Translations.uiText("splash_subtitle", language),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.92f),
                    textAlign = TextAlign.Center
                )
            }
        }

        // Subtle Bottom Progress Dots
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 42.dp)
                .alpha(wordmarkAlpha.value),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(3) { idx ->
                val dotAlpha = if (idx == 1) 0.95f else 0.50f
                Box(
                    modifier = Modifier
                        .size(if (idx == 1) 24.dp else 8.dp, 8.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = dotAlpha))
                )
            }
            Spacer(modifier = Modifier.height(1.dp))
        }
    }
}
