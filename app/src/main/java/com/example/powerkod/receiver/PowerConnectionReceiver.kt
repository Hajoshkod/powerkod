package com.example.powerkod.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.powerkod.MainActivity
import com.example.powerkod.service.ChargingService

class PowerConnectionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_POWER_CONNECTED -> {
                // 1. Ensure ChargingService is active to trigger instant wakeup & full-screen popup
                startChargingService(context)

                // 2. Direct activity launch attempt
                val launchIntent = Intent(context, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                    putExtra("AUTO_LAUNCHED_BY_CHARGING", true)
                }
                try {
                    context.startActivity(launchIntent)
                } catch (_: Exception) {
                    // Handled via ChargingService full-screen popup
                }
            }
            Intent.ACTION_POWER_DISCONNECTED -> {
                // Disconnected
            }
            Intent.ACTION_BOOT_COMPLETED -> {
                startChargingService(context)
            }
        }
    }

    private fun startChargingService(context: Context) {
        val serviceIntent = Intent(context, ChargingService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent)
        } else {
            context.startService(serviceIntent)
        }
    }
}
