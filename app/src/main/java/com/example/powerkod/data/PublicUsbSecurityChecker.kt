package com.example.powerkod.data

import android.content.Context
import android.provider.Settings

data class PublicUsbSecurityRisk(
    val isPublicOrPcUsb: Boolean,
    val isAdbEnabled: Boolean,
    val riskTitle: String,
    val riskDetails: String
)

class PublicUsbSecurityChecker(private val context: Context) {

    fun checkPublicUsbSecurity(isCharging: Boolean, pluggedType: PluggedType): PublicUsbSecurityRisk {
        if (!isCharging || pluggedType != PluggedType.USB) {
            return PublicUsbSecurityRisk(false, false, "", "")
        }

        val isAdbOn = try {
            Settings.Global.getInt(context.contentResolver, Settings.Global.ADB_ENABLED, 0) == 1
        } catch (_: Exception) {
            false
        }

        val title = "🛡️ PUBLIC USB / PC DATA RISK"
        val details = if (isAdbOn) {
            "⚠️ ADB Debugging is ON! Connected PC or Public USB station can execute code or access files. Disable ADB & set USB to 'Charge Only'."
        } else {
            "Juice Jacking & MTP Risk! Public USB ports can intercept data. Ensure USB preferences are set to 'No Data Transfer'."
        }

        return PublicUsbSecurityRisk(
            isPublicOrPcUsb = true,
            isAdbEnabled = isAdbOn,
            riskTitle = title,
            riskDetails = details
        )
    }
}
