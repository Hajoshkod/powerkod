package com.example.powerkod.data

enum class MetricsStyle(
    val title: String,
    val description: String
) {
    CIRCULAR_ORBITAL("Circular Orbital Gauges", "4 spherical glass ring meters"),
    CYBER_BARS("Cyber Energy Bars", "Horizontal sci-fi segmented progress bars"),
    HOLOGRAM_DOTS("Hologram Dot Matrix", "Concentric dot rings & holographic stats"),
    LINEAR_CAPSULES("Minimal Linear Capsules", "Floating pill capsules & inline badges"),
    TACHOMETER_MATRIX("Tachometer Dashboard", "Digital arc dials & speed zone meters")
}
