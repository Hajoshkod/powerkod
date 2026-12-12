package com.example.powerkod

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.powerkod.data.BatteryMonitor
import com.example.powerkod.data.GyroscopeSensorTracker
import com.example.powerkod.data.ThemeManager
import com.example.powerkod.service.ChargingService
import com.example.powerkod.ui.charging.AlwaysOnDisplayScreen
import com.example.powerkod.ui.charging.ChargingScreen
import com.example.powerkod.ui.settings.SettingsScreen
import com.example.powerkod.ui.theme.PowerkodTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private lateinit var batteryMonitor: BatteryMonitor
    private lateinit var themeManager: ThemeManager
    private lateinit var gyroTracker: GyroscopeSensorTracker

    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        configureLockScreenFlags()
        enableFullScreenImmersiveMode()

        batteryMonitor = BatteryMonitor(applicationContext)
        themeManager = ThemeManager(applicationContext)
        gyroTracker = GyroscopeSensorTracker(applicationContext)

        checkNotificationPermission()
        startChargingServiceIfEnabled()

        setContent {
            PowerkodTheme {
                val batteryInfo by batteryMonitor.batteryInfo.collectAsState()
                val gyroOrientation by gyroTracker.orientationFlow.collectAsState()
                var selectedTab by remember { mutableIntStateOf(0) }

                var currentTheme by remember { mutableStateOf(themeManager.getSelectedTheme()) }
                var currentAnimation by remember { mutableStateOf(themeManager.getSelectedAnimation()) }
                var currentMetricsStyle by remember { mutableStateOf(themeManager.getSelectedMetricsStyle()) }
                var is3dFloatingEnabled by remember { mutableStateOf(themeManager.is3dFloatingEnabled()) }

                var isAodMode by remember { mutableStateOf(false) }
                var userActivityToken by remember { mutableIntStateOf(0) }

                // Auto AOD Mode Timer (1 minute / 60 seconds of idle while charging)
                LaunchedEffect(batteryInfo.isCharging, userActivityToken) {
                    if (batteryInfo.isCharging) {
                        delay(60000L) // 1 minute idle timer
                        isAodMode = true
                        setScreenBrightness(0.05f) // Dim display to minimum for AOD mode
                    } else {
                        isAodMode = false
                        setScreenBrightness(WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE)
                    }
                }

                val primaryColor = currentTheme.primaryColor
                val glassFill = currentTheme.glassFill
                val glassBorder = Color(0x38FFFFFF)

                if (isAodMode) {
                    AlwaysOnDisplayScreen(
                        batteryInfo = batteryInfo,
                        onDismissAod = {
                            isAodMode = false
                            setScreenBrightness(WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE)
                            userActivityToken++
                        }
                    )
                } else {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = currentTheme.backgroundColor
                    ) { innerPadding ->
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            // Compact Top Glass Header Bar with Tagline & Icon Buttons
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "POWERKOD",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White,
                                        letterSpacing = 1.8.sp
                                    )
                                    Spacer(modifier = Modifier.height(1.dp))
                                    Text(
                                        text = "Next-Gen Charging HUD & Battery Guardian",
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = primaryColor.copy(alpha = 0.85f),
                                        letterSpacing = 0.4.sp
                                    )
                                }

                                // Compact Top Icon Pill Toggle (⚡ Charging / ⚙️ Settings)
                                Row(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(glassFill)
                                        .border(1.dp, glassBorder, CircleShape)
                                        .padding(3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // ⚡ Charging Icon Button
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(if (selectedTab == 0) primaryColor.copy(alpha = 0.25f) else Color.Transparent)
                                            .border(
                                                width = 1.dp,
                                                color = if (selectedTab == 0) primaryColor else Color.Transparent,
                                                shape = CircleShape
                                            )
                                            .clickable {
                                                selectedTab = 0
                                                userActivityToken++
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "⚡",
                                            fontSize = 13.sp
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(3.dp))

                                    // ⚙️ Settings Icon Button
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(if (selectedTab == 1) primaryColor.copy(alpha = 0.25f) else Color.Transparent)
                                            .border(
                                                width = 1.dp,
                                                color = if (selectedTab == 1) primaryColor else Color.Transparent,
                                                shape = CircleShape
                                            )
                                            .clickable {
                                                selectedTab = 1
                                                userActivityToken++
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "⚙️",
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }

                            // Main Content Body
                            Box(modifier = Modifier.weight(1f)) {
                                when (selectedTab) {
                                    0 -> ChargingScreen(
                                        batteryInfo = batteryInfo,
                                        selectedTheme = currentTheme,
                                        selectedAnimation = currentAnimation,
                                        selectedMetricsStyle = currentMetricsStyle,
                                        is3dFloatingEnabled = is3dFloatingEnabled,
                                        gyroOrientation = gyroOrientation
                                    )
                                    1 -> SettingsScreen(
                                        selectedTheme = currentTheme,
                                        selectedAnimation = currentAnimation,
                                        selectedMetricsStyle = currentMetricsStyle,
                                        is3dFloatingEnabled = is3dFloatingEnabled,
                                        onThemeSelected = { newTheme ->
                                            currentTheme = newTheme
                                            themeManager.setSelectedTheme(newTheme)
                                            userActivityToken++
                                        },
                                        onAnimationSelected = { newAnim ->
                                            currentAnimation = newAnim
                                            themeManager.setSelectedAnimation(newAnim)
                                            userActivityToken++
                                        },
                                        onMetricsStyleSelected = { newMetricsStyle ->
                                            currentMetricsStyle = newMetricsStyle
                                            themeManager.setSelectedMetricsStyle(newMetricsStyle)
                                            userActivityToken++
                                        },
                                        on3dFloatingToggled = { enabled ->
                                            is3dFloatingEnabled = enabled
                                            themeManager.set3dFloatingEnabled(enabled)
                                            userActivityToken++
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        enableFullScreenImmersiveMode()
    }

    override fun onStart() {
        super.onStart()
        batteryMonitor.startMonitoring()
        gyroTracker.startListening()
        enableFullScreenImmersiveMode()
    }

    override fun onStop() {
        super.onStop()
        batteryMonitor.stopMonitoring()
        gyroTracker.stopListening()
    }

    private fun setScreenBrightness(brightness: Float) {
        try {
            val layoutParams = window.attributes
            layoutParams.screenBrightness = brightness
            window.attributes = layoutParams
        } catch (_: Exception) {
        }
    }

    private fun enableFullScreenImmersiveMode() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        insetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        insetsController.hide(WindowInsetsCompat.Type.systemBars())
    }

    private fun configureLockScreenFlags() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun startChargingServiceIfEnabled() {
        val prefs = getSharedPreferences("powerkod_prefs", Context.MODE_PRIVATE)
        val enabled = prefs.getBoolean("auto_launch", true)
        if (enabled) {
            val serviceIntent = Intent(this, ChargingService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(serviceIntent)
            } else {
                startService(serviceIntent)
            }
        }
    }
}
