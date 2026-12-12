package com.example.powerkod.data

enum class PluggedType {
    NONE,
    AC,
    USB,
    WIRELESS
}

enum class ChargingSpeedCategory {
    DISCHARGING,
    SLOW,        // < 5.5W
    NORMAL,      // 5.5W - 12W
    FAST,        // 12W - 25W
    SUPER_FAST   // > 25W
}

data class BatteryInfo(
    val level: Int = 0,
    val isCharging: Boolean = false,
    val pluggedType: PluggedType = PluggedType.NONE,
    val currentmA: Int = 0,
    val voltageV: Float = 0f,
    val powerWatts: Float = 0f,
    val temperatureC: Float = 0f,
    val health: String = "Good",
    val chargingTimeRemainingMillis: Long = -1L,
    val isSlowCharging: Boolean = false,
    val chargingSpeedCategory: ChargingSpeedCategory = ChargingSpeedCategory.DISCHARGING,
    val slowChargingReason: String = "",
    val chargerName: String = "Not Connected",
    val chargerDetails: String = "Disconnected from power source",
    val sessionmAhAdded: Int = 0,
    val sessionDurationSeconds: Long = 0L,
    val sessionPeakWatts: Float = 0f,
    val isOverheated: Boolean = false,
    val thermalAlertReason: String = "",
    val healthPercentage: Int = 96,
    val healthCapacitymAh: Int = 4320,
    val designCapacitymAh: Int = 4500,
    val estimatedCycleCount: Int = 215,
    val isMaliciousCableDetected: Boolean = false,
    val maliciousCableTitle: String = "",
    val maliciousCableDetails: String = "",
    val isPublicUsbRisk: Boolean = false,
    val isAdbRisk: Boolean = false,
    val publicUsbRiskTitle: String = "",
    val publicUsbRiskDetails: String = "",
    val realChargerPowerWatts: Float = 0f,
    val realChargerVoltageV: Float = 0f,
    val realChargerCurrentA: Float = 0f,
    val isChargePumpActive: Boolean = false
)
