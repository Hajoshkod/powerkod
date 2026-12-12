package com.example.powerkod.ui.charging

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.powerkod.data.BatteryInfo
import com.example.powerkod.data.ChargingTheme
import com.example.powerkod.data.MetricsStyle
import com.example.powerkod.ui.theme.RobotoFontFamily
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ChargingMetricsSelector(
    metricsStyle: MetricsStyle,
    batteryInfo: BatteryInfo,
    theme: ChargingTheme,
    modifier: Modifier = Modifier
) {
    val primaryColor = theme.primaryColor
    val secondaryColor = theme.secondaryColor
    val glassFill = theme.glassFill
    val glassBorder = Color(0x38FFFFFF)
    val textMuted = theme.textMuted
    val overheatRed = Color(0xFFFF1744)

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "CHARGING METRICS [ ${metricsStyle.title.uppercase()} ]",
            fontSize = 8.sp,
            fontFamily = RobotoFontFamily,
            fontWeight = FontWeight.Bold,
            color = textMuted,
            letterSpacing = 1.4.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp),
            textAlign = TextAlign.Center
        )

        when (metricsStyle) {
            MetricsStyle.CIRCULAR_ORBITAL -> CircularOrbitalMetrics(
                batteryInfo = batteryInfo,
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                glassFill = glassFill,
                glassBorder = glassBorder,
                overheatRed = overheatRed
            )
            MetricsStyle.CYBER_BARS -> CyberBarsMetrics(
                batteryInfo = batteryInfo,
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                glassFill = glassFill,
                glassBorder = glassBorder,
                overheatRed = overheatRed
            )
            MetricsStyle.HOLOGRAM_DOTS -> HologramDotsMetrics(
                batteryInfo = batteryInfo,
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                glassFill = glassFill,
                glassBorder = glassBorder,
                overheatRed = overheatRed
            )
            MetricsStyle.LINEAR_CAPSULES -> LinearCapsulesMetrics(
                batteryInfo = batteryInfo,
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                glassFill = glassFill,
                glassBorder = glassBorder,
                overheatRed = overheatRed
            )
            MetricsStyle.TACHOMETER_MATRIX -> TachometerMatrixMetrics(
                batteryInfo = batteryInfo,
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                glassFill = glassFill,
                glassBorder = glassBorder,
                overheatRed = overheatRed
            )
        }
    }
}

// 1. CIRCULAR ORBITAL GAUGES (4 Glass Sphere Rings)
@Composable
private fun CircularOrbitalMetrics(
    batteryInfo: BatteryInfo,
    primaryColor: Color,
    secondaryColor: Color,
    glassFill: Color,
    glassBorder: Color,
    overheatRed: Color
) {
    val displayPowerWatts = if (batteryInfo.realChargerPowerWatts > 0f) batteryInfo.realChargerPowerWatts else batteryInfo.powerWatts
    val displayVoltageV = if (batteryInfo.realChargerVoltageV > 0f) batteryInfo.realChargerVoltageV else batteryInfo.voltageV

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            CircularGaugeItem("Power", if (displayPowerWatts > 0) String.format(Locale.US, "%.1f", displayPowerWatts) else "0.0", "W", (displayPowerWatts / 90f).coerceIn(0.1f, 1f), primaryColor, glassFill, glassBorder)
            CircularGaugeItem("Current", "${kotlin.math.abs(batteryInfo.currentmA)}", "mA", (kotlin.math.abs(batteryInfo.currentmA) / 8000f).coerceIn(0.1f, 1f), Color.White, glassFill, glassBorder)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            CircularGaugeItem("Voltage", String.format(Locale.US, "%.2f", displayVoltageV), "V", (displayVoltageV / 12f).coerceIn(0.2f, 1f), Color.White, glassFill, glassBorder)
            CircularGaugeItem("Temp", String.format(Locale.US, "%.1f", batteryInfo.temperatureC), "°C", (batteryInfo.temperatureC / 50f).coerceIn(0.1f, 1f), if (batteryInfo.temperatureC > 40) overheatRed else Color.White, glassFill, glassBorder)
        }
    }
}

@Composable
private fun CircularGaugeItem(
    title: String,
    value: String,
    unit: String,
    progress: Float,
    color: Color,
    glassFill: Color,
    glassBorder: Color
) {
    Box(
        modifier = Modifier
            .size(96.dp)
            .clip(CircleShape)
            .background(glassFill)
            .border(1.dp, glassBorder, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(5.dp)) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension / 2f - 3.dp.toPx()

            drawArc(Color.White.copy(alpha = 0.08f), 135f, 270f, false, Offset(center.x - radius, center.y - radius), Size(radius * 2f, radius * 2f), style = Stroke(3.5.dp.toPx(), cap = StrokeCap.Round))
            drawArc(color, 135f, 270f * progress, false, Offset(center.x - radius, center.y - radius), Size(radius * 2f, radius * 2f), style = Stroke(3.5.dp.toPx(), cap = StrokeCap.Round))
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 3.dp)
        ) {
            Text(
                text = title.uppercase(),
                fontSize = 7.5.sp,
                fontFamily = RobotoFontFamily,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF8E8E93),
                letterSpacing = 0.6.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = value,
                fontSize = 13.5.sp,
                fontFamily = RobotoFontFamily,
                fontWeight = FontWeight.Black,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = unit,
                fontSize = 7.5.sp,
                fontFamily = RobotoFontFamily,
                color = Color.White.copy(alpha = 0.6f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// 2. CYBER ENERGY BARS (Segmented Horizontal Sci-Fi Bars)
@Composable
private fun CyberBarsMetrics(
    batteryInfo: BatteryInfo,
    primaryColor: Color,
    secondaryColor: Color,
    glassFill: Color,
    glassBorder: Color,
    overheatRed: Color
) {
    val displayPowerWatts = if (batteryInfo.realChargerPowerWatts > 0f) batteryInfo.realChargerPowerWatts else batteryInfo.powerWatts
    val displayVoltageV = if (batteryInfo.realChargerVoltageV > 0f) batteryInfo.realChargerVoltageV else batteryInfo.voltageV

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(glassFill)
            .border(1.dp, glassBorder, RoundedCornerShape(16.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        CyberBarRow("POWER", if (displayPowerWatts > 0) String.format(Locale.US, "%.1f W", displayPowerWatts) else "0.0 W", (displayPowerWatts / 90f).coerceIn(0.05f, 1f), primaryColor)
        CyberBarRow("CURRENT", "${kotlin.math.abs(batteryInfo.currentmA)} mA", (kotlin.math.abs(batteryInfo.currentmA) / 8000f).coerceIn(0.05f, 1f), Color.White)
        CyberBarRow("VOLTAGE", String.format(Locale.US, "%.2f V", displayVoltageV), (displayVoltageV / 12f).coerceIn(0.1f, 1f), Color.White)
        CyberBarRow("TEMP", String.format(Locale.US, "%.1f °C", batteryInfo.temperatureC), (batteryInfo.temperatureC / 50f).coerceIn(0.1f, 1f), if (batteryInfo.temperatureC > 40) overheatRed else secondaryColor)
    }
}

@Composable
private fun CyberBarRow(title: String, value: String, progress: Float, color: Color) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 8.5.sp,
                fontFamily = RobotoFontFamily,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF8E8E93),
                letterSpacing = 0.8.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                fontSize = 10.sp,
                fontFamily = RobotoFontFamily,
                fontWeight = FontWeight.Bold,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color.White.copy(alpha = 0.08f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(color)
            )
        }
    }
}

// 3. HOLOGRAM DOT MATRIX (Concentric Holographic Rings)
@Composable
private fun HologramDotsMetrics(
    batteryInfo: BatteryInfo,
    primaryColor: Color,
    secondaryColor: Color,
    glassFill: Color,
    glassBorder: Color,
    overheatRed: Color
) {
    val displayPowerWatts = if (batteryInfo.realChargerPowerWatts > 0f) batteryInfo.realChargerPowerWatts else batteryInfo.powerWatts
    val displayVoltageV = if (batteryInfo.realChargerVoltageV > 0f) batteryInfo.realChargerVoltageV else batteryInfo.voltageV

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        HologramDotRing("PWR", if (displayPowerWatts > 0) String.format(Locale.US, "%.1f", displayPowerWatts) else "0.0", "W", (displayPowerWatts / 90f).coerceIn(0.1f, 1f), primaryColor, glassFill, glassBorder)
        HologramDotRing("CUR", "${kotlin.math.abs(batteryInfo.currentmA)}", "mA", (kotlin.math.abs(batteryInfo.currentmA) / 8000f).coerceIn(0.1f, 1f), Color.White, glassFill, glassBorder)
        HologramDotRing("VOLT", String.format(Locale.US, "%.2f", displayVoltageV), "V", (displayVoltageV / 12f).coerceIn(0.2f, 1f), Color.White, glassFill, glassBorder)
        HologramDotRing("TEMP", String.format(Locale.US, "%.1f", batteryInfo.temperatureC), "°C", (batteryInfo.temperatureC / 50f).coerceIn(0.1f, 1f), if (batteryInfo.temperatureC > 40) overheatRed else secondaryColor, glassFill, glassBorder)
    }
}

@Composable
private fun HologramDotRing(
    title: String,
    value: String,
    unit: String,
    progress: Float,
    color: Color,
    glassFill: Color,
    glassBorder: Color
) {
    Box(
        modifier = Modifier
            .size(70.dp)
            .clip(CircleShape)
            .background(glassFill)
            .border(1.dp, glassBorder, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension / 2f - 2.dp.toPx()

            drawCircle(
                color = color.copy(alpha = 0.25f),
                center = center,
                radius = radius,
                style = Stroke(width = 1.8.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 10f)))
            )

            drawArc(color, -90f, 360f * progress, false, Offset(center.x - radius, center.y - radius), Size(radius * 2f, radius * 2f), style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 2.dp)
        ) {
            Text(
                text = title,
                fontSize = 6.5.sp,
                fontFamily = RobotoFontFamily,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF8E8E93),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                fontSize = 10.5.sp,
                fontFamily = RobotoFontFamily,
                fontWeight = FontWeight.Black,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = unit,
                fontSize = 6.5.sp,
                fontFamily = RobotoFontFamily,
                color = Color.White.copy(alpha = 0.6f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// 4. MINIMAL LINEAR CAPSULES (Inline Pill Capsules)
@Composable
private fun LinearCapsulesMetrics(
    batteryInfo: BatteryInfo,
    primaryColor: Color,
    secondaryColor: Color,
    glassFill: Color,
    glassBorder: Color,
    overheatRed: Color
) {
    val displayPowerWatts = if (batteryInfo.realChargerPowerWatts > 0f) batteryInfo.realChargerPowerWatts else batteryInfo.powerWatts
    val displayVoltageV = if (batteryInfo.realChargerVoltageV > 0f) batteryInfo.realChargerVoltageV else batteryInfo.voltageV

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            LinearPillItem("POWER", if (displayPowerWatts > 0) String.format(Locale.US, "%.1f W", displayPowerWatts) else "0.0 W", primaryColor, glassFill, glassBorder, Modifier.weight(1f))
            LinearPillItem("CURRENT", "${kotlin.math.abs(batteryInfo.currentmA)} mA", Color.White, glassFill, glassBorder, Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            LinearPillItem("VOLTAGE", String.format(Locale.US, "%.2f V", displayVoltageV), Color.White, glassFill, glassBorder, Modifier.weight(1f))
            LinearPillItem("TEMP", String.format(Locale.US, "%.1f °C", batteryInfo.temperatureC), if (batteryInfo.temperatureC > 40) overheatRed else secondaryColor, glassFill, glassBorder, Modifier.weight(1f))
        }
    }
}

@Composable
private fun LinearPillItem(
    title: String,
    value: String,
    color: Color,
    glassFill: Color,
    glassBorder: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(glassFill)
            .border(1.dp, glassBorder, CircleShape)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 8.sp,
            fontFamily = RobotoFontFamily,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF8E8E93),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            fontSize = 10.5.sp,
            fontFamily = RobotoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// 5. TACHOMETER MATRIX (Racing Arc Dashboard Meters)
@Composable
private fun TachometerMatrixMetrics(
    batteryInfo: BatteryInfo,
    primaryColor: Color,
    secondaryColor: Color,
    glassFill: Color,
    glassBorder: Color,
    overheatRed: Color
) {
    val displayPowerWatts = if (batteryInfo.realChargerPowerWatts > 0f) batteryInfo.realChargerPowerWatts else batteryInfo.powerWatts
    val displayVoltageV = if (batteryInfo.realChargerVoltageV > 0f) batteryInfo.realChargerVoltageV else batteryInfo.voltageV

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            TachometerGaugeItem("POWER", if (displayPowerWatts > 0) String.format(Locale.US, "%.1f", displayPowerWatts) else "0.0", "W", (displayPowerWatts / 90f).coerceIn(0.1f, 1f), primaryColor, glassFill, glassBorder)
            TachometerGaugeItem("CURRENT", "${kotlin.math.abs(batteryInfo.currentmA)}", "mA", (kotlin.math.abs(batteryInfo.currentmA) / 8000f).coerceIn(0.1f, 1f), Color.White, glassFill, glassBorder)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            TachometerGaugeItem("VOLTAGE", String.format(Locale.US, "%.2f", displayVoltageV), "V", (displayVoltageV / 12f).coerceIn(0.2f, 1f), Color.White, glassFill, glassBorder)
            TachometerGaugeItem("TEMP", String.format(Locale.US, "%.1f", batteryInfo.temperatureC), "°C", (batteryInfo.temperatureC / 50f).coerceIn(0.1f, 1f), if (batteryInfo.temperatureC > 40) overheatRed else secondaryColor, glassFill, glassBorder)
        }
    }
}

@Composable
private fun TachometerGaugeItem(
    title: String,
    value: String,
    unit: String,
    progress: Float,
    color: Color,
    glassFill: Color,
    glassBorder: Color
) {
    Box(
        modifier = Modifier
            .size(96.dp)
            .clip(CircleShape)
            .background(glassFill)
            .border(1.dp, glassBorder, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension / 2f - 3.dp.toPx()

            for (i in 0..12) {
                val angleDeg = 140f + i * 20f
                val rad = Math.toRadians(angleDeg.toDouble())
                val p1 = Offset(center.x + (radius - 6.dp.toPx()) * cos(rad).toFloat(), center.y + (radius - 6.dp.toPx()) * sin(rad).toFloat())
                val p2 = Offset(center.x + radius * cos(rad).toFloat(), center.y + radius * sin(rad).toFloat())
                val lit = (i / 12f) <= progress
                drawLine(color = if (lit) color else Color.White.copy(alpha = 0.2f), start = p1, end = p2, strokeWidth = 1.8.dp.toPx())
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 3.dp)
        ) {
            Text(
                text = title,
                fontSize = 7.5.sp,
                fontFamily = RobotoFontFamily,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF8E8E93),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = value,
                fontSize = 13.5.sp,
                fontFamily = RobotoFontFamily,
                fontWeight = FontWeight.Black,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = unit,
                fontSize = 7.5.sp,
                fontFamily = RobotoFontFamily,
                color = Color.White.copy(alpha = 0.6f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
