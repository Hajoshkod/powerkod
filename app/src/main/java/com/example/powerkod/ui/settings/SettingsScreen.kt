package com.example.powerkod.ui.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.powerkod.data.AnimationStyle
import com.example.powerkod.data.ChargingTheme
import com.example.powerkod.data.MetricsStyle
import com.example.powerkod.service.ChargingService

@Composable
fun SettingsScreen(
    selectedTheme: ChargingTheme,
    selectedAnimation: AnimationStyle,
    selectedMetricsStyle: MetricsStyle,
    is3dFloatingEnabled: Boolean,
    onThemeSelected: (ChargingTheme) -> Unit,
    onAnimationSelected: (AnimationStyle) -> Unit,
    onMetricsStyleSelected: (MetricsStyle) -> Unit,
    on3dFloatingToggled: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var expandedSectionIndex by remember { mutableIntStateOf(0) } // 0 = Themes, 1 = Metrics, 2 = Animations, 3 = Wallpaper, 4 = Permissions

    var autoLaunchEnabled by remember {
        val prefs = context.getSharedPreferences("powerkod_prefs", Context.MODE_PRIVATE)
        mutableStateOf(prefs.getBoolean("auto_launch", true))
    }

    val wallpaperPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val prefs = context.getSharedPreferences("powerkod_prefs", Context.MODE_PRIVATE)
            prefs.edit().putString("custom_wallpaper_uri", uri.toString()).apply()
            onAnimationSelected(AnimationStyle.CUSTOM_WALLPAPER)
        }
    }

    val hasOverlayPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        Settings.canDrawOverlays(context)
    } else {
        true
    }

    val backgroundColor = selectedTheme.backgroundColor
    val glassCardFill = selectedTheme.glassFill
    val glassBorder = Color(0x38FFFFFF)
    val primaryColor = selectedTheme.primaryColor
    val textMuted = selectedTheme.textMuted

    Surface(
        modifier = modifier.fillMaxSize(),
        color = backgroundColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header Title
            Text(
                text = "APP & THEME PREFERENCES",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = textMuted,
                letterSpacing = 1.5.sp,
                modifier = Modifier.padding(bottom = 2.dp)
            )

            // 1. COLLAPSIBLE SECTION: UI CREATIVE THEMES (5 Themes)
            CollapsibleSettingsSection(
                title = "UI Creative Themes",
                subtitle = "5 Custom Color Palettes (${selectedTheme.title})",
                icon = "🎨",
                isExpanded = expandedSectionIndex == 0,
                onToggleExpand = { expandedSectionIndex = if (expandedSectionIndex == 0) -1 else 0 },
                primaryColor = primaryColor,
                glassFill = glassCardFill,
                glassBorder = glassBorder,
                textMuted = textMuted
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ChargingTheme.entries.forEach { theme ->
                        val isSelected = theme == selectedTheme
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(CircleShape)
                                .background(if (isSelected) primaryColor.copy(alpha = 0.22f) else Color.Transparent)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) primaryColor else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { onThemeSelected(theme) }
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(theme.primaryColor)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(theme.secondaryColor)
                            )
                            Spacer(modifier = Modifier.width(10.dp))

                            Text(
                                text = theme.title,
                                fontSize = 12.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = Color.White,
                                modifier = Modifier.weight(1f)
                            )

                            if (isSelected) {
                                Text(
                                    text = "ACTIVE",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = primaryColor
                                )
                            }
                        }
                    }
                }
            }

            // 2. COLLAPSIBLE SECTION: CHARGING METRICS LAYOUTS (5 Styles)
            CollapsibleSettingsSection(
                title = "Metrics Display Styles",
                subtitle = "5 Layout Styles (${selectedMetricsStyle.title})",
                icon = "📊",
                isExpanded = expandedSectionIndex == 1,
                onToggleExpand = { expandedSectionIndex = if (expandedSectionIndex == 1) -1 else 1 },
                primaryColor = primaryColor,
                glassFill = glassCardFill,
                glassBorder = glassBorder,
                textMuted = textMuted
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    MetricsStyle.entries.forEach { style ->
                        val isSelected = style == selectedMetricsStyle
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isSelected) primaryColor.copy(alpha = 0.22f) else Color.Transparent)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) primaryColor else Color.Transparent,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable { onMetricsStyleSelected(style) }
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = when (style) {
                                    MetricsStyle.CIRCULAR_ORBITAL -> "⭕"
                                    MetricsStyle.CYBER_BARS -> "📊"
                                    MetricsStyle.HOLOGRAM_DOTS -> "🌌"
                                    MetricsStyle.LINEAR_CAPSULES -> "💊"
                                    MetricsStyle.TACHOMETER_MATRIX -> "🏎️"
                                },
                                fontSize = 16.sp
                            )

                            Spacer(modifier = Modifier.width(10.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = style.title,
                                    fontSize = 12.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = Color.White
                                )
                                Text(
                                    text = style.description,
                                    fontSize = 9.5.sp,
                                    color = textMuted
                                )
                            }

                            if (isSelected) {
                                Text(
                                    text = "ACTIVE",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = primaryColor
                                )
                            }
                        }
                    }
                }
            }

            // 3. COLLAPSIBLE SECTION: WATCH FACE ANIMATIONS (7 Animations)
            CollapsibleSettingsSection(
                title = "Watch Face Animations",
                subtitle = "7 Styles (${selectedAnimation.title})",
                icon = "⚡",
                isExpanded = expandedSectionIndex == 2,
                onToggleExpand = { expandedSectionIndex = if (expandedSectionIndex == 2) -1 else 2 },
                primaryColor = primaryColor,
                glassFill = glassCardFill,
                glassBorder = glassBorder,
                textMuted = textMuted
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    AnimationStyle.entries.forEach { anim ->
                        val isSelected = anim == selectedAnimation
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isSelected) primaryColor.copy(alpha = 0.22f) else Color.Transparent)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) primaryColor else Color.Transparent,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable { onAnimationSelected(anim) }
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = when (anim) {
                                    AnimationStyle.FROSTED_CAPSULE -> "🩸"
                                    AnimationStyle.CYBER_HUD -> "🏃"
                                    AnimationStyle.NEON_PULSE -> "☀️"
                                    AnimationStyle.PLASMA_ORB -> "❤️"
                                    AnimationStyle.SPEEDOMETER_GAUGE -> "🧭"
                                    AnimationStyle.MEDICATION_DIAL -> "💊"
                                    AnimationStyle.CUSTOM_WALLPAPER -> "🖼️"
                                },
                                fontSize = 16.sp
                            )

                            Spacer(modifier = Modifier.width(10.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = anim.title,
                                    fontSize = 12.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = Color.White
                                )
                                Text(
                                    text = anim.description,
                                    fontSize = 9.5.sp,
                                    color = textMuted
                                )
                            }

                            if (isSelected) {
                                Text(
                                    text = "SELECTED",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = primaryColor
                                )
                            }
                        }
                    }
                }
            }

            // 4. COLLAPSIBLE SECTION: CUSTOM PHOTO / GIF WALLPAPER
            CollapsibleSettingsSection(
                title = "Custom Wallpaper / GIF",
                subtitle = "Set personal photo/GIF as charging background",
                icon = "🖼️",
                isExpanded = expandedSectionIndex == 3,
                onToggleExpand = { expandedSectionIndex = if (expandedSectionIndex == 3) -1 else 3 },
                primaryColor = primaryColor,
                glassFill = glassCardFill,
                glassBorder = glassBorder,
                textMuted = textMuted
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Pick photo/GIF from gallery",
                        fontSize = 11.5.sp,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = { wallpaperPickerLauncher.launch("image/*") },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
                    ) {
                        Text(
                            text = "Choose Image",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // 5. COLLAPSIBLE SECTION: APP AUTO-LAUNCH, 3D EFFECT & PERMISSIONS
            CollapsibleSettingsSection(
                title = "Display Effects & Permissions",
                subtitle = "3D floating levitation, auto-popup & permissions",
                icon = "⚙️",
                isExpanded = expandedSectionIndex == 4,
                onToggleExpand = { expandedSectionIndex = if (expandedSectionIndex == 4) -1 else 4 },
                primaryColor = primaryColor,
                glassFill = glassCardFill,
                glassBorder = glassBorder,
                textMuted = textMuted
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // 3D Floating Effect Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "3D Floating Levitation Effect",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Smooth 3D perspective tilt & floating levitation",
                                fontSize = 10.sp,
                                color = textMuted
                            )
                        }

                        Switch(
                            checked = is3dFloatingEnabled,
                            onCheckedChange = { enabled ->
                                on3dFloatingToggled(enabled)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = primaryColor
                            )
                        )
                    }

                    // Auto Launch Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Auto-Show Charging Screen",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Instantly open animation when plugged in",
                                fontSize = 10.sp,
                                color = textMuted
                            )
                        }

                        Switch(
                            checked = autoLaunchEnabled,
                            onCheckedChange = { enabled ->
                                autoLaunchEnabled = enabled
                                val prefs = context.getSharedPreferences("powerkod_prefs", Context.MODE_PRIVATE)
                                prefs.edit().putBoolean("auto_launch", enabled).apply()

                                if (enabled) {
                                    val serviceIntent = Intent(context, ChargingService::class.java)
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                        context.startForegroundService(serviceIntent)
                                    } else {
                                        context.startService(serviceIntent)
                                    }
                                } else {
                                    context.stopService(Intent(context, ChargingService::class.java))
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = primaryColor
                            )
                        )
                    }

                    // Overlay Permission Status & Button
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Display Over Other Apps Permission",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (hasOverlayPermission)
                                "✓ Granted. Shows animation over other apps."
                            else
                                "⚠️ Required to pop up when charger is plugged in.",
                            fontSize = 10.5.sp,
                            color = if (hasOverlayPermission) Color(0xFF00E676) else primaryColor
                        )

                        if (!hasOverlayPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            Spacer(modifier = Modifier.height(8.dp))

                            Button(
                                onClick = {
                                    val intent = Intent(
                                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                        Uri.parse("package:${context.packageName}")
                                    )
                                    context.startActivity(intent)
                                },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
                            ) {
                                Text(
                                    text = "Grant Overlay Permission",
                                    color = Color.Black,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CollapsibleSettingsSection(
    title: String,
    subtitle: String,
    icon: String,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    primaryColor: Color,
    glassFill: Color,
    glassBorder: Color,
    textMuted: Color,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(glassFill)
            .border(1.dp, if (isExpanded) primaryColor.copy(alpha = 0.5f) else glassBorder, RoundedCornerShape(22.dp))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleExpand() }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = icon, fontSize = 17.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = title,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = subtitle,
                            fontSize = 10.sp,
                            color = textMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = if (isExpanded) "▲" else "▼",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isExpanded) primaryColor else textMuted
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp)
                ) {
                    content()
                }
            }
        }
    }
}
