package com.example.powerkod.ui.charging

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.powerkod.data.AnimationStyle
import com.example.powerkod.data.BatteryInfo
import com.example.powerkod.data.ChargingSpeedCategory
import com.example.powerkod.data.ChargingTheme
import com.example.powerkod.data.GyroOrientation
import com.example.powerkod.data.MetricsStyle
import com.example.powerkod.data.PluggedType
import java.util.Locale

@Composable
fun ChargingScreen(
    batteryInfo: BatteryInfo,
    selectedTheme: ChargingTheme,
    selectedAnimation: AnimationStyle,
    selectedMetricsStyle: MetricsStyle,
    modifier: Modifier = Modifier,
    is3dFloatingEnabled: Boolean = true,
    gyroOrientation: GyroOrientation = GyroOrientation()
) {
    val primaryColor = selectedTheme.primaryColor
    val secondaryColor = selectedTheme.secondaryColor
    val backgroundColor = selectedTheme.backgroundColor
    val glassFill = selectedTheme.glassFill
    val glassBorder = Color(0x38FFFFFF)
    val overheatRed = Color(0xFFFF1744)

    val infiniteTransition = rememberInfiniteTransition(label = "3d_float_anim")

    val floatY = if (is3dFloatingEnabled) {
        infiniteTransition.animateFloat(
            initialValue = -6f,
            targetValue = 6f,
            animationSpec = infiniteRepeatable(
                animation = tween(2200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "float_y"
        ).value
    } else 0f

    val tiltAngle = if (is3dFloatingEnabled) {
        infiniteTransition.animateFloat(
            initialValue = -3.5f,
            targetValue = 3.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(3200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "tilt_angle"
        ).value
    } else 0f

    val combinedTiltX = if (is3dFloatingEnabled) tiltAngle + (gyroOrientation.pitchDegrees * 0.35f) else 0f
    val combinedTiltY = if (is3dFloatingEnabled) (tiltAngle * 0.35f) + (gyroOrientation.rollDegrees * 0.35f) else 0f

    Surface(
        modifier = modifier.fillMaxSize(),
        color = backgroundColor
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Ambient Atmosphere Orbs
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(primaryColor.copy(alpha = 0.16f), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.20f),
                        radius = size.width * 0.65f
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(secondaryColor.copy(alpha = 0.10f), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.85f),
                        radius = size.width * 0.55f
                    )
                )
            }

            // Single Window Non-Scroll Layout Column
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // 1. Connection Status Header Pill
                ConnectionStatusPill(batteryInfo, primaryColor, glassFill, glassBorder)

                // 2. Malicious Cable Threat Security Red Alert (Highest Priority)
                AnimatedVisibility(
                    visible = batteryInfo.isMaliciousCableDetected,
                    enter = fadeIn() + slideInVertically(),
                    exit = fadeOut() + slideOutVertically()
                ) {
                    MaliciousCableRedAlertPillPod(
                        title = batteryInfo.maliciousCableTitle,
                        details = batteryInfo.maliciousCableDetails,
                        warningColor = overheatRed
                    )
                }

                // 3. Public USB / PC Data Risk Security Advisory
                AnimatedVisibility(
                    visible = batteryInfo.isPublicUsbRisk && !batteryInfo.isMaliciousCableDetected,
                    enter = fadeIn() + slideInVertically(),
                    exit = fadeOut() + slideOutVertically()
                ) {
                    PublicUsbSecurityPillPod(
                        title = batteryInfo.publicUsbRiskTitle,
                        details = batteryInfo.publicUsbRiskDetails,
                        primaryColor = primaryColor
                    )
                }

                // 4. Main 3D Levitation Hero Core Section
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .graphicsLayer {
                            translationY = floatY.dp.toPx()
                            rotationX = combinedTiltX
                            rotationY = combinedTiltY
                            cameraDistance = 14f * density
                        }
                ) {
                    ChargingAnimationSelector(
                        animationStyle = selectedAnimation,
                        theme = selectedTheme,
                        batteryLevel = batteryInfo.level,
                        isCharging = batteryInfo.isCharging,
                        isSlowCharging = batteryInfo.isSlowCharging
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${batteryInfo.level}%",
                            fontSize = if (selectedAnimation == AnimationStyle.FROSTED_CAPSULE) 30.sp else 36.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            letterSpacing = (-1).sp
                        )

                        Text(
                            text = when {
                                batteryInfo.isMaliciousCableDetected -> "OMG CABLE DETECTED"
                                batteryInfo.isPublicUsbRisk -> "PC / PUBLIC USB RISK"
                                batteryInfo.isOverheated -> "OVERHEAT WARN"
                                !batteryInfo.isCharging -> "DISCHARGING"
                                batteryInfo.isSlowCharging -> "SLOW CHARGING"
                                batteryInfo.chargingSpeedCategory == ChargingSpeedCategory.SUPER_FAST -> "SUPER FAST"
                                batteryInfo.chargingSpeedCategory == ChargingSpeedCategory.FAST -> "FAST CHARGING"
                                else -> "CHARGING"
                            },
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (batteryInfo.isMaliciousCableDetected || batteryInfo.isOverheated) overheatRed else if (batteryInfo.isSlowCharging || batteryInfo.isPublicUsbRisk) secondaryColor else primaryColor,
                            letterSpacing = 1.5.sp
                        )
                    }
                }

                // 5. Thermal Overheat Safeguard Alert
                AnimatedVisibility(
                    visible = batteryInfo.isOverheated,
                    enter = fadeIn() + slideInVertically(),
                    exit = fadeOut() + slideOutVertically()
                ) {
                    OverheatSafeguardPillPod(
                        warningColor = overheatRed
                    )
                }

                // 6. Single Unified Charger & Session Info Capsule
                if (batteryInfo.isCharging) {
                    UnifiedChargerInfoPillPod(
                        batteryInfo = batteryInfo,
                        glassFill = glassFill,
                        glassBorder = glassBorder,
                        primaryColor = primaryColor
                    )
                }

                // 7. Slow Charging Warning Banner
                AnimatedVisibility(
                    visible = batteryInfo.isCharging && batteryInfo.isSlowCharging && !batteryInfo.isPublicUsbRisk,
                    enter = fadeIn() + slideInVertically(),
                    exit = fadeOut() + slideOutVertically()
                ) {
                    SlowChargingPillPod(
                        warningColor = secondaryColor
                    )
                }

                // 8. Metrics Display Section (Compact Viewport)
                ChargingMetricsSelector(
                    metricsStyle = selectedMetricsStyle,
                    batteryInfo = batteryInfo,
                    theme = selectedTheme
                )

                // 9. Bottom Unified Battery Health & Source Bar
                UnifiedHealthAndSourcePill(
                    batteryInfo = batteryInfo,
                    glassFill = glassFill,
                    glassBorder = glassBorder,
                    primaryColor = primaryColor
                )
            }
        }
    }
}

@Composable
private fun ConnectionStatusPill(
    batteryInfo: BatteryInfo,
    primaryColor: Color,
    glassFill: Color,
    glassBorder: Color
) {
    val statusText = when {
        batteryInfo.isMaliciousCableDetected -> "🚨 MALICIOUS CABLE DETECTED"
        batteryInfo.isPublicUsbRisk -> "🛡️ PC / Public USB Connected"
        !batteryInfo.isCharging -> "Discharging"
        batteryInfo.pluggedType == PluggedType.AC -> "AC Fast Charger Connected"
        batteryInfo.pluggedType == PluggedType.USB -> "USB Port Connected"
        batteryInfo.pluggedType == PluggedType.WIRELESS -> "Wireless Charging Active"
        else -> "Power Connected"
    }

    val dotColor = if (batteryInfo.isMaliciousCableDetected) Color(0xFFFF1744) else if (batteryInfo.isCharging) primaryColor else Color.Gray

    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(glassFill)
            .border(1.dp, glassBorder, CircleShape)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = statusText,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )
    }
}

@Composable
private fun MaliciousCableRedAlertPillPod(
    title: String,
    details: String,
    warningColor: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(warningColor.copy(alpha = 0.28f))
            .border(2.dp, warningColor, RoundedCornerShape(20.dp))
            .padding(10.dp)
    ) {
        Text(
            text = title.ifEmpty { "🚨 OMG / USB NINJA CABLE DETECTED!" },
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Black,
            color = warningColor,
            letterSpacing = 0.8.sp
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = details.ifEmpty { "Malicious hardware payload detected inside this cable! DISCONNECT IMMEDIATELY!" },
            fontSize = 9.5.sp,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            lineHeight = 13.sp
        )
    }
}

@Composable
private fun PublicUsbSecurityPillPod(
    title: String,
    details: String,
    primaryColor: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF1E2638))
            .border(1.dp, primaryColor.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
            .padding(8.dp)
    ) {
        Text(
            text = title.ifEmpty { "🛡️ PUBLIC USB / PC DATA RISK" },
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            color = primaryColor,
            letterSpacing = 0.8.sp
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = details.ifEmpty { "Connected to PC/Public USB. Ensure USB is set to 'Charge Only'." },
            fontSize = 9.sp,
            color = Color.White.copy(alpha = 0.9f),
            lineHeight = 12.sp
        )
    }
}

@Composable
private fun UnifiedChargerInfoPillPod(
    batteryInfo: BatteryInfo,
    glassFill: Color,
    glassBorder: Color,
    primaryColor: Color
) {
    val mins = batteryInfo.sessionDurationSeconds / 60
    val secs = batteryInfo.sessionDurationSeconds % 60
    val timeStr = if (mins > 0) "${mins}m" else "${secs}s"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50.dp))
            .background(glassFill)
            .border(1.dp, glassBorder, RoundedCornerShape(50.dp))
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = batteryInfo.chargerName,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "+${batteryInfo.sessionmAhAdded} mAh (${timeStr}) · Peak ${String.format(Locale.US, "%.1f W", batteryInfo.sessionPeakWatts)}",
                fontSize = 9.sp,
                color = Color(0xFF8E8E93)
            )
        }

        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(primaryColor.copy(alpha = 0.2f))
                .border(1.dp, primaryColor.copy(alpha = 0.5f), CircleShape)
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = if (batteryInfo.level >= 100) "FULL" else "${100 - batteryInfo.level}% LEFT",
                color = primaryColor,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp
            )
        }
    }
}

@Composable
private fun OverheatSafeguardPillPod(
    warningColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(warningColor.copy(alpha = 0.22f))
            .border(1.dp, warningColor, RoundedCornerShape(20.dp))
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "🔥 HIGH TEMP WARNING (>45°C)",
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Black,
            color = warningColor
        )
    }
}

@Composable
private fun SlowChargingPillPod(
    warningColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(warningColor.copy(alpha = 0.15f))
            .border(1.dp, warningColor.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
            .padding(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "⚠️ SLOW CHARGE DETECTED",
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            color = warningColor
        )
    }
}

@Composable
private fun UnifiedHealthAndSourcePill(
    batteryInfo: BatteryInfo,
    glassFill: Color,
    glassBorder: Color,
    primaryColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(glassFill)
            .border(1.dp, glassBorder, CircleShape)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "HEALTH:",
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF8E8E93)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "${batteryInfo.healthCapacitymAh} mAh (${batteryInfo.healthPercentage}%)",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "SOURCE:",
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF8E8E93)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = batteryInfo.pluggedType.name,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = primaryColor
            )
        }
    }
}
