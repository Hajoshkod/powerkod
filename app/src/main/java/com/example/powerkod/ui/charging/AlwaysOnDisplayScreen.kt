package com.example.powerkod.ui.charging

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.powerkod.data.BatteryInfo
import com.example.powerkod.ui.theme.RobotoFontFamily
import java.util.Locale

@Composable
fun AlwaysOnDisplayScreen(
    batteryInfo: BatteryInfo,
    onDismissAod: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) { onDismissAod() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top AOD Badge
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0xFF16181E))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "AOD · BATTERY SAVER MODE",
                    fontSize = 10.sp,
                    fontFamily = RobotoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF8E8E93),
                    letterSpacing = 1.5.sp
                )
            }

            // Central Low-Power Ring & Percentage
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(200.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radius = (size.minDimension / 2f) - 10.dp.toPx()

                    // Low-Power Track Ring
                    drawCircle(
                        color = Color(0xFF1E2129),
                        center = center,
                        radius = radius,
                        style = Stroke(width = 4.dp.toPx())
                    )

                    // Minimal Monochrome Progress Arc
                    val sweep = (batteryInfo.level / 100f) * 360f
                    drawArc(
                        color = Color.White.copy(alpha = 0.9f),
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = Offset(center.x - radius, center.y - radius),
                        size = Size(radius * 2f, radius * 2f),
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${batteryInfo.level}%",
                        fontSize = 52.sp,
                        fontFamily = RobotoFontFamily,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        letterSpacing = (-1).sp
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = if (batteryInfo.isCharging) "CHARGING" else "DISCHARGING",
                        fontSize = 10.sp,
                        fontFamily = RobotoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF8E8E93),
                        letterSpacing = 2.sp
                    )
                }
            }

            // Bottom Essential Live Details
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (batteryInfo.isCharging) {
                    Text(
                        text = batteryInfo.chargerName,
                        fontSize = 13.sp,
                        fontFamily = RobotoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = String.format(Locale.US, "%.1f W", batteryInfo.powerWatts),
                            fontSize = 11.sp,
                            fontFamily = RobotoFontFamily,
                            color = Color(0xFF8E8E93)
                        )
                        Text(
                            text = "·",
                            fontSize = 11.sp,
                            color = Color(0xFF8E8E93)
                        )
                        Text(
                            text = "${kotlin.math.abs(batteryInfo.currentmA)} mA",
                            fontSize = 11.sp,
                            fontFamily = RobotoFontFamily,
                            color = Color(0xFF8E8E93)
                        )
                        Text(
                            text = "·",
                            fontSize = 11.sp,
                            color = Color(0xFF8E8E93)
                        )
                        Text(
                            text = String.format(Locale.US, "%.1f °C", batteryInfo.temperatureC),
                            fontSize = 11.sp,
                            fontFamily = RobotoFontFamily,
                            color = Color(0xFF8E8E93)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                }

                Text(
                    text = "Tap screen anywhere to exit AOD mode",
                    fontSize = 10.sp,
                    fontFamily = RobotoFontFamily,
                    color = Color(0xFF555A64)
                )
            }
        }
    }
}
