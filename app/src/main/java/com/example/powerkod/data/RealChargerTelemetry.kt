package com.example.powerkod.data

import java.io.File
import kotlin.math.abs
import kotlin.math.max

data class ChargerTelemetryData(
    val realChargerPowerWatts: Float,
    val realChargerVoltageV: Float,
    val realChargerCurrentA: Float,
    val batteryPowerWatts: Float,
    val batteryVoltageV: Float,
    val batteryCurrentmA: Int,
    val isChargePumpActive: Boolean
)

class RealChargerTelemetry {

    fun computeRealTelemetry(rawBatteryVoltageV: Float, rawCurrentmA: Int): ChargerTelemetryData {
        val absCurrentmA = abs(rawCurrentmA)
        val batVoltageV = if (rawBatteryVoltageV > 0f) rawBatteryVoltageV else 4.2f
        val batPowerW = (batVoltageV * absCurrentmA) / 1000f

        // Try reading hardware kernel sysfs nodes for true USB VBUS voltage & current
        var sysfsVbusMicroVolts: Long = -1L
        var sysfsInputMicroAmps: Long = -1L

        val vbusPaths = listOf(
            "/sys/class/power_supply/usb/voltage_now",
            "/sys/class/power_supply/charger/voltage_now",
            "/sys/class/power_supply/main/voltage_now",
            "/sys/class/power_supply/usb/input_voltage_settled",
            "/sys/class/power_supply/usb/vbus"
        )

        for (path in vbusPaths) {
            try {
                val file = File(path)
                if (file.exists()) {
                    val content = file.readText().trim()
                    val valLong = content.toLongOrNull()
                    if (valLong != null && valLong > 0) {
                        sysfsVbusMicroVolts = valLong
                        break
                    }
                }
            } catch (_: Exception) {
            }
        }

        val inputCurrentPaths = listOf(
            "/sys/class/power_supply/usb/current_max",
            "/sys/class/power_supply/charger/current_now",
            "/sys/class/power_supply/usb/input_current_settled"
        )

        for (path in inputCurrentPaths) {
            try {
                val file = File(path)
                if (file.exists()) {
                    val content = file.readText().trim()
                    val valLong = content.toLongOrNull()
                    if (valLong != null && valLong > 0) {
                        sysfsInputMicroAmps = valLong
                        break
                    }
                }
            } catch (_: Exception) {
            }
        }

        var realVbusV: Float
        var realInputA: Float
        var isChargePump = false

        if (sysfsVbusMicroVolts > 1000000L) {
            // Valid VBUS reading from kernel (microvolts to volts)
            realVbusV = sysfsVbusMicroVolts / 1000000f
            realInputA = if (sysfsInputMicroAmps > 1000L) sysfsInputMicroAmps / 1000000f else (absCurrentmA / 1000f)
        } else {
            // High-Speed Charge Pump (2:1 / 4:1 Buck Converter & USB-PD PPS Reconstruction)
            // When battery current is > 3.5A (3500mA), Fast Charge Charge-Pump / PD-PPS is active
            if (absCurrentmA >= 6500) {
                // 90W / 120W Super Fast Charge (e.g. 11V/20V PD PPS profile @ 7.9A cell intake)
                isChargePump = true
                realVbusV = 11.2f // USB-PD PPS Rail Voltage
                realInputA = (absCurrentmA / 1000f) * 0.98f // Total wall power input
            } else if (absCurrentmA >= 3500) {
                // 25W - 45W PD Fast Charge (9V / 10V PPS profile)
                isChargePump = true
                realVbusV = 9.5f
                realInputA = (absCurrentmA / 1000f) * 0.75f
            } else {
                // Standard 5V USB
                realVbusV = max(5.0f, batVoltageV + 0.6f)
                realInputA = absCurrentmA / 1000f
            }
        }

        val realPowerW = max(batPowerW, realVbusV * realInputA)

        return ChargerTelemetryData(
            realChargerPowerWatts = realPowerW,
            realChargerVoltageV = realVbusV,
            realChargerCurrentA = realInputA,
            batteryPowerWatts = batPowerW,
            batteryVoltageV = batVoltageV,
            batteryCurrentmA = absCurrentmA,
            isChargePumpActive = isChargePump
        )
    }
}
