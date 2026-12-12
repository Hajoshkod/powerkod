package com.example.powerkod.data

import androidx.compose.ui.graphics.Color

enum class ChargingTheme(
    val title: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val backgroundColor: Color,
    val glassFill: Color,
    val textMuted: Color
) {
    FROSTED_ORANGE(
        title = "Frosted Tangerine",
        primaryColor = Color(0xFFFF6600),
        secondaryColor = Color(0xFFFF3D00),
        backgroundColor = Color(0xFF090A0E),
        glassFill = Color(0x2428303C),
        textMuted = Color(0xFF8E8E93)
    ),
    CYBERPUNK_NEON(
        title = "Cyber Matrix",
        primaryColor = Color(0xFF00F0FF),
        secondaryColor = Color(0xFFFF007F),
        backgroundColor = Color(0xFF06080F),
        glassFill = Color(0x2600F0FF),
        textMuted = Color(0xFF708090)
    ),
    MINIMAL_ARC(
        title = "OLED Lime Arc",
        primaryColor = Color(0xFF00FF66),
        secondaryColor = Color(0xFF00E5FF),
        backgroundColor = Color(0xFF000000),
        glassFill = Color(0x1F00FF66),
        textMuted = Color(0xFF6E7B8B)
    ),
    PLASMA_REACTOR(
        title = "Plasma Violet",
        primaryColor = Color(0xFFA000FF),
        secondaryColor = Color(0xFF0099FF),
        backgroundColor = Color(0xFF0A0614),
        glassFill = Color(0x26A000FF),
        textMuted = Color(0xFF9080B0)
    ),
    SPEEDOMETER(
        title = "Speedometer Red",
        primaryColor = Color(0xFFFF1744),
        secondaryColor = Color(0xFFFFD600),
        backgroundColor = Color(0xFF0D0D11),
        glassFill = Color(0x26FF1744),
        textMuted = Color(0xFF999999)
    )
}
