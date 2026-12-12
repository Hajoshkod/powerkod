package com.example.powerkod.data

enum class AnimationStyle(
    val title: String,
    val description: String
) {
    FROSTED_CAPSULE("Blood Pressure Twin Arcs", "Twin side arcs & traffic-light markers"),
    CYBER_HUD("Activity Chapters", "Three rounded arcs for charge chapters"),
    NEON_PULSE("Sun & Moon Day Cycle", "Day-cycle ring with sun/moon badges"),
    PLASMA_ORB("Heart Rate Vessel", "U-shaped vessel with floating bubbles"),
    SPEEDOMETER_GAUGE("Compass Satellite Arc", "Double arc, key badge & compass needle"),
    MEDICATION_DIAL("Medication 24h Dial", "24h dot dial with quadrant badges"),
    CUSTOM_WALLPAPER("Custom Wallpaper / GIF", "Use custom photo or GIF from gallery as background")
}
