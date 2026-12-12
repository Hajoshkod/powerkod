package com.example.powerkod.ui.charging

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class OrangeParticle(
    val initialX: Float,
    val speedY: Float,
    val radius: Float,
    val alpha: Float
)

@Composable
fun ChargingAnimationCanvas(
    batteryLevel: Int,
    isCharging: Boolean,
    isSlowCharging: Boolean,
    modifier: Modifier = Modifier
) {
    val animatedLevel = remember { Animatable(0f) }

    LaunchedEffect(batteryLevel) {
        animatedLevel.animateTo(
            targetValue = batteryLevel.coerceIn(0, 100) / 100f,
            animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "orange_glow_anim")

    // Ambient orange pulse scale
    val pulseScale = infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orange_pulse"
    )

    // Liquid wave phase 1
    val wavePhase1 = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase1"
    )

    // Liquid wave phase 2
    val wavePhase2 = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase2"
    )

    // Outer glow rotation
    val glowRotation = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "glow_rotation"
    )

    // Floating particles
    val particleOffset = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orange_particles"
    )

    // Color Palette inspired by uploaded Figma switch design:
    // Warm vibrant Tangerine / Amber Orange glow on matte dark background
    val primaryOrange = if (isSlowCharging) Color(0xFFFF4500) else Color(0xFFFF6600)
    val secondaryEmber = Color(0xFFFF3D00)
    val softWarmOrange = Color(0xFFFF8833)

    val particles = remember {
        List(20) {
            OrangeParticle(
                initialX = Random.nextFloat(),
                speedY = 0.4f + Random.nextFloat() * 0.6f,
                radius = 2.5f + Random.nextFloat() * 5.5f,
                alpha = 0.3f + Random.nextFloat() * 0.7f
            )
        }
    }

    Box(
        modifier = modifier.size(280.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val capsuleWidth = 240.dp.toPx()
            val capsuleHeight = 240.dp.toPx()
            val cornerRadius = 120.dp.toPx() // Smooth rounded capsule / circle

            val left = center.x - capsuleWidth / 2f
            val top = center.y - capsuleHeight / 2f
            val rect = Rect(left, top, left + capsuleWidth, top + capsuleHeight)

            // 1. Warm Ambient Orange Soft Glow behind capsule (Inspired by Figma ON switch glow)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryOrange.copy(alpha = 0.45f),
                        secondaryEmber.copy(alpha = 0.20f),
                        primaryOrange.copy(alpha = 0.05f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = (capsuleWidth / 2f) * 1.40f * pulseScale.value
                ),
                center = center,
                radius = (capsuleWidth / 2f) * 1.35f * pulseScale.value
            )

            // 2. Base Dark Matte Container with Frosted Glass Surface Fill
            val roundRect = RoundRect(rect, CornerRadius(cornerRadius, cornerRadius))
            val glassPath = Path().apply { addRoundRect(roundRect) }

            drawPath(
                path = glassPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1E212A),
                        Color(0xFF0F1015)
                    )
                )
            )

            // 3. Liquid Orange Wave Fill inside Frosted Glass
            val fillHeight = capsuleHeight * animatedLevel.value
            val liquidBaseY = top + capsuleHeight - fillHeight

            val wavePath1 = Path()
            val waveAmp1 = if (isCharging) 12f else 6f
            val waveLen1 = capsuleWidth * 0.95f

            wavePath1.moveTo(left, top + capsuleHeight)
            var x = left
            while (x <= left + capsuleWidth) {
                val relX = x - left
                val y = liquidBaseY + sin(relX / waveLen1 * (2 * Math.PI) + wavePhase1.value).toFloat() * waveAmp1
                wavePath1.lineTo(x, y)
                x += 4f
            }
            wavePath1.lineTo(left + capsuleWidth, top + capsuleHeight)
            wavePath1.close()

            val wavePath2 = Path()
            val waveAmp2 = if (isCharging) 9f else 4f
            val waveLen2 = capsuleWidth * 0.8f

            wavePath2.moveTo(left, top + capsuleHeight)
            x = left
            while (x <= left + capsuleWidth) {
                val relX = x - left
                val y = liquidBaseY + cos(relX / waveLen2 * (2 * Math.PI) + wavePhase2.value).toFloat() * waveAmp2
                wavePath2.lineTo(x, y)
                x += 4f
            }
            wavePath2.lineTo(left + capsuleWidth, top + capsuleHeight)
            wavePath2.close()

            drawContext.canvas.save()
            drawContext.canvas.clipPath(glassPath)

            // Draw Back Wave Layer (Deep Ember)
            drawPath(
                path = wavePath2,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        secondaryEmber.copy(alpha = 0.8f),
                        primaryOrange.copy(alpha = 0.5f)
                    ),
                    startY = liquidBaseY - waveAmp2,
                    endY = top + capsuleHeight
                )
            )

            // Draw Front Wave Layer (Vibrant Orange Glow)
            drawPath(
                path = wavePath1,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        softWarmOrange,
                        primaryOrange,
                        secondaryEmber,
                        Color(0xFF0F1015)
                    ),
                    startY = liquidBaseY - waveAmp1,
                    endY = top + capsuleHeight
                )
            )

            // 4. Dot Matrix Grid Pattern Overlay (Inspired by 3x4 dot array on Figma switch)
            val dotCols = 5
            val dotRows = 4
            val dotSpacingX = 22.dp.toPx()
            val dotSpacingY = 16.dp.toPx()
            val startDotX = center.x - ((dotCols - 1) * dotSpacingX) / 2f
            val startDotY = center.y - 40.dp.toPx()

            for (r in 0 until dotRows) {
                for (c in 0 until dotCols) {
                    val dx = startDotX + c * dotSpacingX
                    val dy = startDotY + r * dotSpacingY
                    // Draw subtle tactile glass dots
                    drawCircle(
                        color = Color.White.copy(alpha = 0.18f),
                        radius = 3.2f,
                        center = Offset(dx, dy)
                    )
                    drawCircle(
                        color = Color.Black.copy(alpha = 0.35f),
                        radius = 3.2f,
                        center = Offset(dx + 0.8f, dy + 0.8f),
                        style = Stroke(width = 1f)
                    )
                }
            }

            // 5. Rising Orange Plasma Particles
            if (isCharging) {
                particles.forEach { p ->
                    val progress = (particleOffset.value * p.speedY) % 1f
                    val px = left + (p.initialX * capsuleWidth)
                    val startY = top + capsuleHeight
                    val endY = liquidBaseY.coerceAtLeast(top)
                    val py = startY - (startY - endY) * progress

                    if (py in top..(top + capsuleHeight)) {
                        drawCircle(
                            color = Color.White.copy(alpha = p.alpha * (1f - progress)),
                            radius = p.radius,
                            center = Offset(px, py)
                        )
                        drawCircle(
                            color = primaryOrange.copy(alpha = 0.3f * (1f - progress)),
                            radius = p.radius * 2.2f,
                            center = Offset(px, py)
                        )
                    }
                }
            }

            drawContext.canvas.restore()

            // 6. Frosted Glass Rim / Stroke Highlight (Top bright white highlight + bottom dark shadow)
            drawPath(
                path = glassPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.45f), // Top crisp glass reflection
                        Color.White.copy(alpha = 0.12f),
                        Color.Black.copy(alpha = 0.50f)  // Bottom depth shadow
                    ),
                    startY = top,
                    endY = top + capsuleHeight
                ),
                style = Stroke(width = 2.dp.toPx())
            )

            // 7. Rotating Outer Orange Glow Ring Indicator
            rotate(degrees = glowRotation.value, pivot = center) {
                val ringRadius = (capsuleWidth / 2f) + 6.dp.toPx()
                val sweepAngle = animatedLevel.value * 360f
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            secondaryEmber.copy(alpha = 0.2f),
                            primaryOrange,
                            Color.White,
                            primaryOrange,
                            secondaryEmber.copy(alpha = 0.2f)
                        ),
                        center = center
                    ),
                    startAngle = -90f,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = Offset(center.x - ringRadius, center.y - ringRadius),
                    size = Size(ringRadius * 2f, ringRadius * 2f),
                    style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                )

                // Glowing tip on the ring
                val headAngleRad = Math.toRadians((sweepAngle - 90).toDouble())
                val tipX = center.x + ringRadius * cos(headAngleRad).toFloat()
                val tipY = center.y + ringRadius * sin(headAngleRad).toFloat()

                drawCircle(
                    color = Color.White,
                    radius = 5.5f,
                    center = Offset(tipX, tipY)
                )
                drawCircle(
                    color = primaryOrange,
                    radius = 11f,
                    center = Offset(tipX, tipY)
                )
            }
        }
    }
}
