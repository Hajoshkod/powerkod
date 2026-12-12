package com.example.powerkod.ui.charging

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.powerkod.data.AnimationStyle
import com.example.powerkod.data.ChargingTheme

@Composable
fun ChargingAnimationSelector(
    animationStyle: AnimationStyle,
    theme: ChargingTheme,
    batteryLevel: Int,
    isCharging: Boolean,
    isSlowCharging: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(195.dp),
        contentAlignment = Alignment.Center
    ) {
        when (animationStyle) {
            AnimationStyle.FROSTED_CAPSULE -> FrostedCapsuleAnimation(
                theme = theme,
                batteryLevel = batteryLevel,
                isCharging = isCharging,
                isSlowCharging = isSlowCharging
            )
            AnimationStyle.CYBER_HUD -> CyberHudAnimation(
                theme = theme,
                batteryLevel = batteryLevel,
                isCharging = isCharging
            )
            AnimationStyle.NEON_PULSE -> NeonPulseAnimation(
                theme = theme,
                batteryLevel = batteryLevel,
                isCharging = isCharging
            )
            AnimationStyle.PLASMA_ORB -> PlasmaOrbAnimation(
                theme = theme,
                batteryLevel = batteryLevel,
                isCharging = isCharging
            )
            AnimationStyle.SPEEDOMETER_GAUGE -> SpeedometerGaugeAnimation(
                theme = theme,
                batteryLevel = batteryLevel,
                isCharging = isCharging
            )
            AnimationStyle.MEDICATION_DIAL -> MedicationDialAnimation(
                theme = theme,
                batteryLevel = batteryLevel,
                isCharging = isCharging
            )
            AnimationStyle.CUSTOM_WALLPAPER -> CustomWallpaperAnimation(
                theme = theme,
                batteryLevel = batteryLevel,
                isCharging = isCharging
            )
        }
    }
}
