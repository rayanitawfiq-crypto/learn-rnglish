package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.PictureVocabKind
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.BluePrimaryDark
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.SkySecondary
import com.example.ui.theme.SuccessGreen
import kotlinx.coroutines.delay

/**
 * Animated FluentPath owl face used in the Splash Screen and side path hints.
 */
@Composable
fun AnimatedOwlFace(
    modifier: Modifier = Modifier,
    size: Dp = 120.dp,
    bodyColor: Color = Color(0xFF4BA3FF),
    highlightColor: Color = Color(0xFF8CC8FF),
    blinkEnabled: Boolean = true
) {
    var isBlinking by remember { mutableStateOf(false) }
    LaunchedEffect(blinkEnabled) {
        if (!blinkEnabled) return@LaunchedEffect
        while (true) {
            delay(2800L)
            isBlinking = true
            delay(140L)
            isBlinking = false
            delay(200L)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "owlFloat")
    val bobOffset by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "owlBob"
    )

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cy = h * 0.52f + bobOffset

        // Ear tufts
        val leftTuft = Path().apply {
            moveTo(w * 0.16f, cy - h * 0.22f)
            lineTo(w * 0.24f, cy - h * 0.42f)
            lineTo(w * 0.36f, cy - h * 0.26f)
            close()
        }
        val rightTuft = Path().apply {
            moveTo(w * 0.84f, cy - h * 0.22f)
            lineTo(w * 0.76f, cy - h * 0.42f)
            lineTo(w * 0.64f, cy - h * 0.26f)
            close()
        }
        drawPath(leftTuft, bodyColor)
        drawPath(rightTuft, bodyColor)

        // Head rounded mask
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(highlightColor, bodyColor)),
            topLeft = Offset(w * 0.10f, cy - h * 0.30f),
            size = Size(w * 0.80f, h * 0.56f),
            cornerRadius = CornerRadius(w * 0.28f, w * 0.28f)
        )

        // Cheek circles (lighter blue)
        drawCircle(
            color = highlightColor.copy(alpha = 0.65f),
            radius = w * 0.22f,
            center = Offset(w * 0.31f, cy)
        )
        drawCircle(
            color = highlightColor.copy(alpha = 0.65f),
            radius = w * 0.22f,
            center = Offset(w * 0.69f, cy)
        )

        // Eyes
        val eyeRadius = w * 0.16f
        val leftEyeCenter = Offset(w * 0.32f, cy - h * 0.02f)
        val rightEyeCenter = Offset(w * 0.68f, cy - h * 0.02f)

        if (isBlinking) {
            drawArc(
                color = Color(0xFF0F172A),
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(leftEyeCenter.x - eyeRadius * 0.7f, leftEyeCenter.y - eyeRadius * 0.3f),
                size = Size(eyeRadius * 1.4f, eyeRadius * 0.7f),
                style = Stroke(width = w * 0.04f, cap = StrokeCap.Round)
            )
            drawArc(
                color = Color(0xFF0F172A),
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(rightEyeCenter.x - eyeRadius * 0.7f, rightEyeCenter.y - eyeRadius * 0.3f),
                size = Size(eyeRadius * 1.4f, eyeRadius * 0.7f),
                style = Stroke(width = w * 0.04f, cap = StrokeCap.Round)
            )
        } else {
            drawCircle(Color.White, radius = eyeRadius, center = leftEyeCenter)
            drawCircle(Color.White, radius = eyeRadius, center = rightEyeCenter)
            // Pupils
            drawCircle(Color(0xFF0F172A), radius = eyeRadius * 0.56f, center = leftEyeCenter.copy(x = leftEyeCenter.x + w * 0.015f))
            drawCircle(Color(0xFF0F172A), radius = eyeRadius * 0.56f, center = rightEyeCenter.copy(x = rightEyeCenter.x - w * 0.015f))
            // Eye sparkles
            drawCircle(Color.White, radius = eyeRadius * 0.20f, center = Offset(leftEyeCenter.x - w * 0.03f, leftEyeCenter.y - h * 0.04f))
            drawCircle(Color.White, radius = eyeRadius * 0.20f, center = Offset(rightEyeCenter.x - w * 0.03f, rightEyeCenter.y - h * 0.04f))
        }

        // Golden beak
        val beak = Path().apply {
            moveTo(w * 0.43f, cy + h * 0.05f)
            lineTo(w * 0.57f, cy + h * 0.05f)
            lineTo(w * 0.50f, cy + h * 0.19f)
            close()
        }
        drawPath(beak, Color(0xFFF59E0B))
        drawCircle(
            color = Color(0xFFFBBF24),
            radius = w * 0.055f,
            center = Offset(w * 0.50f, cy + h * 0.07f)
        )
    }
}

/**
 * Full-body animated FluentPath mascot holding a study notebook (matching onboarding screenshots).
 */
@Composable
fun MascotNotebookBuddy(
    modifier: Modifier = Modifier,
    size: Dp = 104.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "buddyBob")
    val bob by infiniteTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob"
    )

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val dy = bob

        // Ground shadow
        drawOval(
            color = Color(0xFF0F172A).copy(alpha = 0.22f),
            topLeft = Offset(w * 0.20f, h * 0.85f),
            size = Size(w * 0.60f, h * 0.11f)
        )

        // Feet
        drawRoundRect(
            color = Color(0xFFF59E0B),
            topLeft = Offset(w * 0.34f, h * 0.81f + dy * 0.3f),
            size = Size(w * 0.11f, h * 0.07f),
            cornerRadius = CornerRadius(12f, 12f)
        )
        drawRoundRect(
            color = Color(0xFFF59E0B),
            topLeft = Offset(w * 0.55f, h * 0.81f + dy * 0.3f),
            size = Size(w * 0.11f, h * 0.07f),
            cornerRadius = CornerRadius(12f, 12f)
        )

        // Body
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(SkySecondary, BluePrimary, BluePrimaryDark)),
            topLeft = Offset(w * 0.18f, h * 0.16f + dy),
            size = Size(w * 0.64f, h * 0.68f),
            cornerRadius = CornerRadius(w * 0.30f, w * 0.30f)
        )

        // Ear tufts
        drawCircle(SkySecondary, radius = w * 0.09f, center = Offset(w * 0.25f, h * 0.18f + dy))
        drawCircle(SkySecondary, radius = w * 0.09f, center = Offset(w * 0.75f, h * 0.18f + dy))

        // Belly patch
        drawOval(
            color = Color(0xFFDCE9FF),
            topLeft = Offset(w * 0.30f, h * 0.48f + dy),
            size = Size(w * 0.40f, h * 0.30f)
        )

        // Eyes
        drawCircle(Color.White, radius = w * 0.13f, center = Offset(w * 0.36f, h * 0.34f + dy))
        drawCircle(Color.White, radius = w * 0.13f, center = Offset(w * 0.64f, h * 0.34f + dy))
        drawCircle(Color(0xFF0F172A), radius = w * 0.07f, center = Offset(w * 0.37f, h * 0.34f + dy))
        drawCircle(Color(0xFF0F172A), radius = w * 0.07f, center = Offset(w * 0.63f, h * 0.34f + dy))
        drawCircle(Color.White, radius = w * 0.026f, center = Offset(w * 0.34f, h * 0.31f + dy))
        drawCircle(Color.White, radius = w * 0.026f, center = Offset(w * 0.60f, h * 0.31f + dy))

        // Beak
        val beak = Path().apply {
            moveTo(w * 0.45f, h * 0.40f + dy)
            lineTo(w * 0.55f, h * 0.40f + dy)
            lineTo(w * 0.50f, h * 0.49f + dy)
            close()
        }
        drawPath(beak, Color(0xFFF59E0B))

        // Little notebook + pencil in wing
        drawRoundRect(
            color = Color(0xFFF59E0B),
            topLeft = Offset(w * 0.16f, h * 0.54f + dy),
            size = Size(w * 0.22f, h * 0.20f),
            cornerRadius = CornerRadius(10f, 10f)
        )
        rotate(degrees = -28f, pivot = Offset(w * 0.74f, h * 0.62f + dy)) {
            drawRoundRect(
                color = Color(0xFFFDE047),
                topLeft = Offset(w * 0.64f, h * 0.58f + dy),
                size = Size(w * 0.20f, h * 0.07f),
                cornerRadius = CornerRadius(8f, 8f)
            )
        }
    }
}

/**
 * Friendly bear companion for exercise listening/translation bubbles (inspired by screenshots).
 */
@Composable
fun ExerciseCompanionIllustration(
    modifier: Modifier = Modifier,
    size: Dp = 84.dp,
    variant: Int = 0
) {
    val infiniteTransition = rememberInfiniteTransition(label = "helperBob")
    val dy by infiniteTransition.animateFloat(
        initialValue = -2f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "helperDy"
    )

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        drawOval(
            color = Color(0xFF0F172A).copy(alpha = 0.18f),
            topLeft = Offset(w * 0.18f, h * 0.86f),
            size = Size(w * 0.64f, h * 0.10f)
        )

        if (variant % 2 == 0) {
            // Cozy bear with sky-blue scarf
            val fur = Color(0xFF8B5A2B)
            val furDark = Color(0xFF6B421D)
            drawCircle(furDark, radius = w * 0.10f, center = Offset(w * 0.28f, h * 0.20f + dy))
            drawCircle(furDark, radius = w * 0.10f, center = Offset(w * 0.72f, h * 0.20f + dy))
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(fur, furDark)),
                topLeft = Offset(w * 0.20f, h * 0.16f + dy),
                size = Size(w * 0.60f, h * 0.72f),
                cornerRadius = CornerRadius(w * 0.28f, w * 0.28f)
            )
            // Snout
            drawOval(
                color = Color(0xFFE6C29F),
                topLeft = Offset(w * 0.40f, h * 0.28f + dy),
                size = Size(w * 0.20f, h * 0.22f)
            )
            drawOval(
                color = Color(0xFF2B1B10),
                topLeft = Offset(w * 0.46f, h * 0.29f + dy),
                size = Size(w * 0.08f, h * 0.05f)
            )
            // Eyes
            drawCircle(Color.White, radius = w * 0.045f, center = Offset(w * 0.37f, h * 0.28f + dy))
            drawCircle(Color.White, radius = w * 0.045f, center = Offset(w * 0.63f, h * 0.28f + dy))
            drawCircle(Color(0xFF0F172A), radius = w * 0.025f, center = Offset(w * 0.37f, h * 0.28f + dy))
            drawCircle(Color(0xFF0F172A), radius = w * 0.025f, center = Offset(w * 0.63f, h * 0.28f + dy))
            // Sky-blue scarf
            drawRoundRect(
                color = Color(0xFF38BDF8),
                topLeft = Offset(w * 0.22f, h * 0.50f + dy),
                size = Size(w * 0.56f, h * 0.11f),
                cornerRadius = CornerRadius(18f, 18f)
            )
        } else {
            // Cheerful student buddy with golden headband
            drawRoundRect(
                color = Color(0xFF1E293B),
                topLeft = Offset(w * 0.26f, h * 0.10f + dy),
                size = Size(w * 0.48f, h * 0.28f),
                cornerRadius = CornerRadius(w * 0.24f, w * 0.24f)
            )
            // Face
            drawCircle(
                color = Color(0xFF9C6644),
                radius = w * 0.18f,
                center = Offset(w * 0.50f, h * 0.33f + dy)
            )
            // Gold headband
            drawRoundRect(
                color = Color(0xFFFBBF24),
                topLeft = Offset(w * 0.33f, h * 0.21f + dy),
                size = Size(w * 0.34f, h * 0.06f),
                cornerRadius = CornerRadius(10f, 10f)
            )
            // Eyes & smile
            drawCircle(Color.White, radius = w * 0.042f, center = Offset(w * 0.43f, h * 0.33f + dy))
            drawCircle(Color.White, radius = w * 0.042f, center = Offset(w * 0.57f, h * 0.33f + dy))
            drawCircle(Color(0xFF0F172A), radius = w * 0.022f, center = Offset(w * 0.43f, h * 0.33f + dy))
            drawCircle(Color(0xFF0F172A), radius = w * 0.022f, center = Offset(w * 0.57f, h * 0.33f + dy))
            // Blue overalls & yellow shirt
            drawRoundRect(
                color = Color(0xFFF59E0B),
                topLeft = Offset(w * 0.34f, h * 0.50f + dy),
                size = Size(w * 0.32f, h * 0.20f),
                cornerRadius = CornerRadius(14f, 14f)
            )
            drawRoundRect(
                color = SkySecondary,
                topLeft = Offset(w * 0.35f, h * 0.58f + dy),
                size = Size(w * 0.30f, h * 0.28f),
                cornerRadius = CornerRadius(12f, 12f)
            )
        }
    }
}

/**
 * Vivid, shaded picture vocabulary artwork matching Duolingo picture choice cards.
 */
@Composable
fun PictureVocabArtwork(
    kind: PictureVocabKind,
    modifier: Modifier = Modifier,
    size: Dp = 84.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        when (kind) {
            PictureVocabKind.TEA -> {
                // Saucer
                drawOval(
                    color = Color(0xFFF59E0B),
                    topLeft = Offset(w * 0.14f, h * 0.72f),
                    size = Size(w * 0.72f, h * 0.14f)
                )
                drawOval(
                    color = Color(0xFFFDE68A),
                    topLeft = Offset(w * 0.16f, h * 0.70f),
                    size = Size(w * 0.68f, h * 0.11f)
                )
                // Cup handle
                drawArc(
                    color = Color(0xFFF59E0B),
                    startAngle = -90f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.62f, h * 0.36f),
                    size = Size(w * 0.24f, h * 0.24f),
                    style = Stroke(width = w * 0.08f, cap = StrokeCap.Round)
                )
                // Cup body
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFDBEAFE))),
                    topLeft = Offset(w * 0.22f, h * 0.30f),
                    size = Size(w * 0.52f, h * 0.43f),
                    cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
                )
                // Gold rim
                drawRoundRect(
                    color = Color(0xFFFBBF24),
                    topLeft = Offset(w * 0.20f, h * 0.27f),
                    size = Size(w * 0.56f, h * 0.08f),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                // Tea bag string & tag
                drawLine(
                    color = Color(0xFF94A3B8),
                    start = Offset(w * 0.56f, h * 0.32f),
                    end = Offset(w * 0.56f, h * 0.46f),
                    strokeWidth = w * 0.025f
                )
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(w * 0.50f, h * 0.45f),
                    size = Size(w * 0.13f, h * 0.14f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
            }

            PictureVocabKind.COFFEE -> {
                // Carafe handle
                drawArc(
                    color = Color(0xFF334155),
                    startAngle = -90f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.64f, h * 0.32f),
                    size = Size(w * 0.22f, h * 0.30f),
                    style = Stroke(width = w * 0.08f, cap = StrokeCap.Round)
                )
                // Glass pot
                drawOval(
                    color = Color(0xFFBAE6FD),
                    topLeft = Offset(w * 0.18f, h * 0.30f),
                    size = Size(w * 0.56f, h * 0.52f)
                )
                // Rich brown coffee liquid inside
                drawOval(
                    brush = Brush.verticalGradient(listOf(Color(0xFF78350F), Color(0xFF451A03))),
                    topLeft = Offset(w * 0.23f, h * 0.48f),
                    size = Size(w * 0.46f, h * 0.30f)
                )
                // Lid
                drawRoundRect(
                    color = Color(0xFF334155),
                    topLeft = Offset(w * 0.26f, h * 0.18f),
                    size = Size(w * 0.40f, h * 0.16f),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                // Gloss highlight
                drawLine(
                    color = Color.White.copy(alpha = 0.65f),
                    start = Offset(w * 0.28f, h * 0.40f),
                    end = Offset(w * 0.28f, h * 0.62f),
                    strokeWidth = w * 0.04f,
                    cap = StrokeCap.Round
                )
            }

            PictureVocabKind.SUGAR -> {
                // Blue sugar packet
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(SkySecondary, BluePrimary)),
                    topLeft = Offset(w * 0.20f, h * 0.18f),
                    size = Size(w * 0.52f, h * 0.64f),
                    cornerRadius = CornerRadius(14f, 14f)
                )
                // Top folded band
                drawRoundRect(
                    color = Color(0xFF60A5FA),
                    topLeft = Offset(w * 0.20f, h * 0.18f),
                    size = Size(w * 0.52f, h * 0.14f),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                // White cup emblem on packet
                drawOval(
                    color = Color.White,
                    topLeft = Offset(w * 0.33f, h * 0.44f),
                    size = Size(w * 0.26f, h * 0.18f)
                )
                // White sugar cubes
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(w * 0.60f, h * 0.64f),
                    size = Size(w * 0.18f, h * 0.18f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawRoundRect(
                    color = Color(0xFFE2E8F0),
                    topLeft = Offset(w * 0.68f, h * 0.50f),
                    size = Size(w * 0.16f, h * 0.16f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
            }

            PictureVocabKind.MILK -> {
                // Milk carton
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(w * 0.18f, h * 0.22f),
                    size = Size(w * 0.44f, h * 0.60f),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                drawRoundRect(
                    color = SkySecondary,
                    topLeft = Offset(w * 0.18f, h * 0.16f),
                    size = Size(w * 0.44f, h * 0.16f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                drawRoundRect(
                    color = BluePrimary,
                    topLeft = Offset(w * 0.18f, h * 0.56f),
                    size = Size(w * 0.44f, h * 0.26f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                // Tall glass of milk beside carton
                drawRoundRect(
                    color = Color(0xFFBAE6FD),
                    topLeft = Offset(w * 0.56f, h * 0.42f),
                    size = Size(w * 0.26f, h * 0.40f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(w * 0.59f, h * 0.48f),
                    size = Size(w * 0.20f, h * 0.31f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
            }

            PictureVocabKind.WATER -> {
                // Clear glass
                drawRoundRect(
                    color = Color(0xFFBAE6FD),
                    topLeft = Offset(w * 0.28f, h * 0.22f),
                    size = Size(w * 0.44f, h * 0.60f),
                    cornerRadius = CornerRadius(14f, 14f)
                )
                // Water fill
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF38BDF8), BluePrimary)),
                    topLeft = Offset(w * 0.32f, h * 0.36f),
                    size = Size(w * 0.36f, h * 0.42f),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                // Water sparkle highlight
                drawCircle(Color.White.copy(alpha = 0.85f), radius = w * 0.05f, center = Offset(w * 0.42f, h * 0.48f))
            }

            PictureVocabKind.FRIEND -> {
                // Two smiling circles
                drawCircle(BluePrimary, radius = w * 0.18f, center = Offset(w * 0.36f, h * 0.48f))
                drawCircle(GoldAccent, radius = w * 0.18f, center = Offset(w * 0.64f, h * 0.48f))
                drawCircle(Color.White, radius = w * 0.06f, center = Offset(w * 0.32f, h * 0.45f))
                drawCircle(Color.White, radius = w * 0.06f, center = Offset(w * 0.68f, h * 0.45f))
                drawCircle(SuccessGreen, radius = w * 0.11f, center = Offset(w * 0.50f, h * 0.26f))
            }

            PictureVocabKind.TEACHER -> {
                // Blackboard
                drawRoundRect(
                    color = Color(0xFF15803D),
                    topLeft = Offset(w * 0.14f, h * 0.20f),
                    size = Size(w * 0.72f, h * 0.48f),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                drawRoundRect(
                    color = Color(0xFF92400E),
                    topLeft = Offset(w * 0.14f, h * 0.20f),
                    size = Size(w * 0.72f, h * 0.48f),
                    cornerRadius = CornerRadius(12f, 12f),
                    style = Stroke(width = w * 0.05f)
                )
                // Chalk lines
                drawLine(Color.White, Offset(w * 0.28f, h * 0.38f), Offset(w * 0.66f, h * 0.38f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
                drawLine(Color(0xFFFDE047), Offset(w * 0.28f, h * 0.50f), Offset(w * 0.54f, h * 0.50f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
            }

            PictureVocabKind.BOOK -> {
                BookIllustrationCanvas(w = w, h = h)
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.BookIllustrationCanvas(w: Float, h: Float) {
    drawRoundRect(
        color = Color(0xFFD97706),
        topLeft = Offset(w * 0.22f, h * 0.18f),
        size = Size(w * 0.58f, h * 0.66f),
        cornerRadius = CornerRadius(14f, 14f)
    )
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFBBF24), Color(0xFFF59E0B))),
        topLeft = Offset(w * 0.20f, h * 0.14f),
        size = Size(w * 0.56f, h * 0.66f),
        cornerRadius = CornerRadius(14f, 14f)
    )
    // Red bookmark ribbon
    drawRoundRect(
        color = Color(0xFFEF4444),
        topLeft = Offset(w * 0.28f, h * 0.10f),
        size = Size(w * 0.11f, h * 0.22f),
        cornerRadius = CornerRadius(4f, 4f)
    )
}

@Composable
fun BookIllustration(modifier: Modifier = Modifier, size: Dp = 62.dp) {
    Canvas(modifier = modifier.size(size)) {
        BookIllustrationCanvas(this.size.width, this.size.height)
    }
}

@Composable
fun CompassIllustration(modifier: Modifier = Modifier, size: Dp = 62.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val center = Offset(w / 2f, h / 2f)
        drawCircle(BluePrimary, radius = w * 0.44f, center = center)
        drawCircle(Color.White, radius = w * 0.34f, center = center)
        val redHalf = Path().apply {
            moveTo(w * 0.58f, h * 0.28f)
            lineTo(w * 0.42f, h * 0.48f)
            lineTo(w * 0.56f, h * 0.56f)
            close()
        }
        val grayHalf = Path().apply {
            moveTo(w * 0.40f, h * 0.72f)
            lineTo(w * 0.42f, h * 0.48f)
            lineTo(w * 0.56f, h * 0.56f)
            close()
        }
        drawPath(redHalf, Color(0xFFEF4444))
        drawPath(grayHalf, Color(0xFFCBD5E1))
    }
}

/**
 * 5-bar signal strength badge matching onboarding English level selector.
 */
@Composable
fun SignalStrengthIcon(
    activeBars: Int,
    totalBars: Int = 5,
    modifier: Modifier = Modifier,
    activeColor: Color = SkySecondary,
    inactiveColor: Color = Color(0xFF334155)
) {
    Canvas(modifier = modifier.size(width = 34.dp, height = 26.dp)) {
        val barWidth = size.width / (totalBars * 1.6f)
        val gap = barWidth * 0.6f
        for (i in 0 until totalBars) {
            val fraction = (i + 1).toFloat() / totalBars.toFloat()
            val barHeight = size.height * (0.28f + 0.72f * fraction)
            val x = i * (barWidth + gap)
            val y = size.height - barHeight
            drawRoundRect(
                color = if (i < activeBars) activeColor else inactiveColor,
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }
    }
}

/**
 * Treasure chest milestone illustration for the learning path.
 */
@Composable
fun TreasureChestIllustration(
    unlocked: Boolean,
    claimed: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 74.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val baseColor = when {
            claimed -> Color(0xFF64748B)
            unlocked -> Color(0xFFD97706)
            else -> Color(0xFF334155)
        }
        val trimColor = when {
            claimed -> Color(0xFF94A3B8)
            unlocked -> Color(0xFFFDE047)
            else -> Color(0xFF475569)
        }
        val shadow = when {
            unlocked && !claimed -> Color(0xFF92400E)
            else -> Color(0xFF1E293B)
        }

        // Chest bottom shadow
        drawRoundRect(
            color = shadow,
            topLeft = Offset(w * 0.14f, h * 0.36f),
            size = Size(w * 0.72f, h * 0.50f),
            cornerRadius = CornerRadius(16f, 16f)
        )
        // Chest body
        drawRoundRect(
            color = baseColor,
            topLeft = Offset(w * 0.14f, h * 0.32f),
            size = Size(w * 0.72f, h * 0.48f),
            cornerRadius = CornerRadius(16f, 16f)
        )
        // Lid seam + straps
        drawRoundRect(
            color = trimColor,
            topLeft = Offset(w * 0.12f, h * 0.44f),
            size = Size(w * 0.76f, h * 0.10f),
            cornerRadius = CornerRadius(8f, 8f)
        )
        drawCircle(
            color = trimColor,
            radius = w * 0.09f,
            center = Offset(w * 0.50f, h * 0.50f)
        )
        drawCircle(
            color = shadow,
            radius = w * 0.038f,
            center = Offset(w * 0.50f, h * 0.50f)
        )
    }
}

/**
 * Animated speech waveform bars shown inside audio prompt bubbles.
 */
@Composable
fun AnimatedAudioWaveform(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    barColor: Color = SkySecondary
) {
    val heights = listOf(0.30f, 0.55f, 0.90f, 0.45f, 0.78f, 0.95f, 0.40f, 0.72f, 0.50f, 0.85f, 0.35f)
    val transition = rememberInfiniteTransition(label = "waveform")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )

    Row(
        modifier = modifier.height(28.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        heights.forEachIndexed { idx, base ->
            val factor = if (isPlaying) {
                (0.45f + 0.55f * kotlin.math.abs(kotlin.math.sin(phase + idx * 0.7f))).coerceIn(0.25f, 1f)
            } else {
                base
            }
            Canvas(
                modifier = Modifier
                    .width(4.dp)
                    .height((26f * factor).dp)
            ) {
                drawRoundRect(
                    color = barColor,
                    cornerRadius = CornerRadius(6f, 6f)
                )
            }
        }
    }
}

/**
 * Vibrant multi-color Duolingo-inspired bottom navigation icons.
 */
@Composable
fun VividBottomNavIcon(
    tabIndex: Int,
    selected: Boolean,
    modifier: Modifier = Modifier,
    isVipLocked: Boolean = false
) {
    Canvas(modifier = modifier.size(if (selected) 30.dp else 26.dp)) {
        val w = size.width
        val h = size.height
        val alpha = if (selected) 1f else 0.78f

        when (tabIndex) {
            0 -> {
                // Home Path (warm gold house with red roof + blue door)
                val roof = Path().apply {
                    moveTo(w * 0.50f, h * 0.08f)
                    lineTo(w * 0.92f, h * 0.44f)
                    lineTo(w * 0.08f, h * 0.44f)
                    close()
                }
                drawRoundRect(
                    color = Color(0xFFFACC15).copy(alpha = alpha),
                    topLeft = Offset(w * 0.16f, h * 0.40f),
                    size = Size(w * 0.68f, h * 0.50f),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                drawPath(roof, Color(0xFFEF4444).copy(alpha = alpha))
                drawRoundRect(
                    color = Color(0xFF0F172A).copy(alpha = alpha),
                    topLeft = Offset(w * 0.41f, h * 0.58f),
                    size = Size(w * 0.18f, h * 0.28f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
            }

            1 -> {
                // Sounds / Phonics (vivid rounded mouth badge)
                drawOval(
                    color = Color(0xFFE11D48).copy(alpha = alpha),
                    topLeft = Offset(w * 0.08f, h * 0.22f),
                    size = Size(w * 0.84f, h * 0.56f)
                )
                drawOval(
                    color = Color(0xFF450A0A).copy(alpha = alpha),
                    topLeft = Offset(w * 0.22f, h * 0.34f),
                    size = Size(w * 0.56f, h * 0.32f)
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = alpha),
                    topLeft = Offset(w * 0.28f, h * 0.34f),
                    size = Size(w * 0.44f, h * 0.10f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawOval(
                    color = Color(0xFFFB7185).copy(alpha = alpha),
                    topLeft = Offset(w * 0.34f, h * 0.52f),
                    size = Size(w * 0.32f, h * 0.14f)
                )
            }

            2 -> {
                // AI Speaking Mic badge (cobalt + sky glow)
                drawRoundRect(
                    color = BluePrimary.copy(alpha = alpha),
                    topLeft = Offset(w * 0.30f, h * 0.10f),
                    size = Size(w * 0.40f, h * 0.52f),
                    cornerRadius = CornerRadius(w * 0.20f, w * 0.20f)
                )
                drawArc(
                    color = SkySecondary.copy(alpha = alpha),
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.18f, h * 0.26f),
                    size = Size(w * 0.64f, h * 0.48f),
                    style = Stroke(width = w * 0.09f, cap = StrokeCap.Round)
                )
                drawLine(
                    color = SkySecondary.copy(alpha = alpha),
                    start = Offset(w * 0.50f, h * 0.74f),
                    end = Offset(w * 0.50f, h * 0.90f),
                    strokeWidth = w * 0.09f,
                    cap = StrokeCap.Round
                )
            }

            3 -> {
                // VIP AI Woman Teacher emblem (sapphire-violet studio orb + silhouette + gold crown dot)
                drawCircle(
                    brush = Brush.linearGradient(
                        listOf(
                            Color(0xFF6366F1).copy(alpha = alpha),
                            Color(0xFFEC4899).copy(alpha = alpha)
                        )
                    ),
                    radius = w * 0.43f,
                    center = Offset(w * 0.50f, h * 0.52f)
                )
                // Hair frame
                drawCircle(
                    color = Color(0xFF1E1B2E).copy(alpha = alpha),
                    radius = w * 0.24f,
                    center = Offset(w * 0.50f, h * 0.45f)
                )
                // Face
                drawCircle(
                    color = Color(0xFFF6D2B8).copy(alpha = alpha),
                    radius = w * 0.17f,
                    center = Offset(w * 0.50f, h * 0.45f)
                )
                // Shoulders
                drawArc(
                    color = Color.White.copy(alpha = alpha),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(w * 0.25f, h * 0.62f),
                    size = Size(w * 0.50f, h * 0.28f)
                )
                // VIP Gold dot or lock indicator at top-right
                drawCircle(
                    color = if (isVipLocked) Color(0xFFF59E0B) else Color(0xFF34D399),
                    radius = w * 0.14f,
                    center = Offset(w * 0.84f, h * 0.20f)
                )
            }

            4 -> {
                // Leaderboard Golden Trophy
                drawRoundRect(
                    color = GoldAccent.copy(alpha = alpha),
                    topLeft = Offset(w * 0.22f, h * 0.14f),
                    size = Size(w * 0.56f, h * 0.44f),
                    cornerRadius = CornerRadius(14f, 14f)
                )
                drawRoundRect(
                    color = Color(0xFFD97706).copy(alpha = alpha),
                    topLeft = Offset(w * 0.42f, h * 0.56f),
                    size = Size(w * 0.16f, h * 0.20f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                drawRoundRect(
                    color = GoldAccent.copy(alpha = alpha),
                    topLeft = Offset(w * 0.26f, h * 0.74f),
                    size = Size(w * 0.48f, h * 0.14f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
            }

            5 -> {
                // Profile Badge (sky-blue rounded emblem)
                drawCircle(
                    color = SkySecondary.copy(alpha = alpha),
                    radius = w * 0.42f,
                    center = Offset(w * 0.50f, h * 0.50f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = alpha),
                    radius = w * 0.15f,
                    center = Offset(w * 0.50f, h * 0.39f)
                )
                drawArc(
                    color = Color.White.copy(alpha = alpha),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(w * 0.26f, h * 0.56f),
                    size = Size(w * 0.48f, h * 0.34f)
                )
            }

            else -> {
                // Admin Shield + Golden Crown Badge
                val shield = Path().apply {
                    moveTo(w * 0.50f, h * 0.08f)
                    lineTo(w * 0.86f, h * 0.24f)
                    lineTo(w * 0.82f, h * 0.62f)
                    lineTo(w * 0.50f, h * 0.92f)
                    lineTo(w * 0.18f, h * 0.62f)
                    lineTo(w * 0.14f, h * 0.24f)
                    close()
                }
                drawPath(
                    path = shield,
                    brush = Brush.verticalGradient(
                        listOf(
                            Color(0xFFF59E0B).copy(alpha = alpha),
                            Color(0xFFD97706).copy(alpha = alpha)
                        )
                    )
                )
                drawCircle(
                    color = Color.White.copy(alpha = alpha),
                    radius = w * 0.14f,
                    center = Offset(w * 0.50f, h * 0.48f)
                )
            }
        }
    }
}
