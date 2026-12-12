package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R

/**
 * Full Apple-style studio aurora backdrop adapting smoothly to Dark and Light themes.
 */
@Composable
fun AppleVipAuroraBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val bgLuminance = MaterialTheme.colorScheme.background
    val isDark = (bgLuminance.red * 0.299f + bgLuminance.green * 0.587f + bgLuminance.blue * 0.114f) < 0.45f ||
        (isSystemInDarkTheme() && bgLuminance.red < 0.2f)

    val transition = rememberInfiniteTransition(label = "appleAurora")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(7500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "auroraDrift"
    )

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            if (isDark) {
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(
                            Color(0xFF050814),
                            Color(0xFF0B1226),
                            Color(0xFF080D1C)
                        )
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF2563EB).copy(alpha = 0.28f), Color.Transparent),
                        center = Offset(w * (0.22f + 0.08f * drift), h * 0.16f),
                        radius = w * 0.72f
                    ),
                    center = Offset(w * (0.22f + 0.08f * drift), h * 0.16f),
                    radius = w * 0.72f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF8B5CF6).copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(w * (0.82f - 0.08f * drift), h * 0.26f),
                        radius = w * 0.65f
                    ),
                    center = Offset(w * (0.82f - 0.08f * drift), h * 0.26f),
                    radius = w * 0.65f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFEC4899).copy(alpha = 0.12f), Color.Transparent),
                        center = Offset(w * 0.50f, h * 0.78f),
                        radius = w * 0.70f
                    ),
                    center = Offset(w * 0.50f, h * 0.78f),
                    radius = w * 0.70f
                )
            } else {
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(
                            Color(0xFFF5F7FC),
                            Color(0xFFEAF0FB),
                            Color(0xFFF8FAFF)
                        )
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF60A5FA).copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(w * (0.24f + 0.08f * drift), h * 0.14f),
                        radius = w * 0.70f
                    ),
                    center = Offset(w * (0.24f + 0.08f * drift), h * 0.14f),
                    radius = w * 0.70f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFA78BFA).copy(alpha = 0.18f), Color.Transparent),
                        center = Offset(w * (0.80f - 0.08f * drift), h * 0.28f),
                        radius = w * 0.64f
                    ),
                    center = Offset(w * (0.80f - 0.08f * drift), h * 0.28f),
                    radius = w * 0.64f
                )
            }
        }
        content()
    }
}

/**
 * Apple-inspired frosted glassmorphic container with subtle specular highlight rim.
 */
@Composable
fun AppleGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    tintColor: Color? = null,
    borderColor: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val bg = MaterialTheme.colorScheme.background
    val isDark = (bg.red * 0.299f + bg.green * 0.587f + bg.blue * 0.114f) < 0.45f

    val shape = RoundedCornerShape(cornerRadius)
    val fillBrush = if (tintColor != null) {
        Brush.verticalGradient(
            listOf(
                tintColor.copy(alpha = if (isDark) 0.24f else 0.16f),
                tintColor.copy(alpha = if (isDark) 0.14f else 0.09f)
            )
        )
    } else if (isDark) {
        Brush.verticalGradient(
            listOf(
                Color(0xFF1E2942).copy(alpha = 0.74f),
                Color(0xFF10192D).copy(alpha = 0.68f)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.88f),
                Color(0xFFF1F5FD).copy(alpha = 0.80f)
            )
        )
    }

    val strokeColor = borderColor ?: if (isDark) {
        Color.White.copy(alpha = 0.18f)
    } else {
        Color.White.copy(alpha = 0.92f)
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(fillBrush)
            .border(1.2.dp, strokeColor, shape),
        content = content
    )
}

/**
 * Photorealistic studio portrait of Aria ("img_aria_tutor_1797115286385") with
 * live AI reactive aura ring for listening, thinking, and speaking states.
 */
@Composable
fun AnimatedWomanTutorPortrait(
    isRecording: Boolean,
    isThinking: Boolean,
    isSpeaking: Boolean,
    amplitude: Float,
    modifier: Modifier = Modifier,
    size: Dp = 152.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "ariaAuraAnim")
    val speakPulse by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.035f,
        animationSpec = infiniteRepeatable(
            animation = tween(520, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "speakPulse"
    )
    val haloScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "haloScale"
    )

    val portraitScale by animateFloatAsState(
        targetValue = when {
            isSpeaking -> speakPulse
            isRecording -> 1.0f + (amplitude * 0.045f)
            else -> 1.0f
        },
        animationSpec = spring(stiffness = 280f),
        label = "portraitScale"
    )

    val ringColors = when {
        isRecording -> listOf(Color(0xFFEF4444), Color(0xFFF97316), Color(0xFFEC4899))
        isThinking -> listOf(Color(0xFF38BDF8), Color(0xFF8B5CF6), Color(0xFFF472B6))
        isSpeaking -> listOf(Color(0xFF10B981), Color(0xFF38BDF8), Color(0xFF6366F1))
        else -> listOf(Color(0xFF60A5FA), Color(0xFFA78BFA), Color(0xFF38BDF8))
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        // Reactive soft outer studio aura
        Canvas(modifier = Modifier.fillMaxSize()) {
            val activeGlow = if (isRecording) (1.0f + amplitude * 0.12f) else haloScale
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ringColors.first().copy(alpha = 0.36f), Color.Transparent),
                    center = center,
                    radius = (this.size.minDimension * 0.50f) * activeGlow
                ),
                radius = (this.size.minDimension * 0.50f) * activeGlow,
                center = center
            )
        }

        // Studio portrait frame with specular gradient ring
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
                .graphicsLayer {
                    scaleX = portraitScale
                    scaleY = portraitScale
                }
                .clip(CircleShape)
                .border(
                    width = 3.dp,
                    brush = Brush.linearGradient(ringColors),
                    shape = CircleShape
                )
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_aria_tutor_1797115286385),
                contentDescription = "Aria AI English Teacher",
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
