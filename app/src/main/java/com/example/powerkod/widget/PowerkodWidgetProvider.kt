package com.example.powerkod.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.widget.RemoteViews
import com.example.powerkod.MainActivity
import com.example.powerkod.R
import java.util.Locale

class PowerkodWidgetProvider : AppWidgetProvider() {

    companion object {
        fun updateAllWidgets(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val ids = appWidgetManager.getAppWidgetIds(ComponentName(context, PowerkodWidgetProvider::class.java))
            for (id in ids) {
                updateAppWidget(context, appWidgetManager, id)
            }
        }

        private fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.powerkod_widget)

            // Read live battery intent
            val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val rawLevel = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
            val level = if (rawLevel >= 0 && scale > 0) (rawLevel * 100) / scale else 0

            val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
            val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL

            val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
            val currentMicroAmps = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
            var currentmA = if (currentMicroAmps != 0 && kotlin.math.abs(currentMicroAmps) > 10000) currentMicroAmps / 1000 else currentMicroAmps
            if (isCharging && currentmA < 0) currentmA = kotlin.math.abs(currentmA)

            val voltagemV = batteryIntent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0
            val voltageV = voltagemV / 1000f

            val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
            val tempC = tempTenths / 10f

            val powerWatts = if (isCharging && voltageV > 0f) (voltageV * kotlin.math.abs(currentmA)) / 1000f else 0f

            views.setTextViewText(R.id.widget_battery_level, "$level%")
            views.setTextViewText(R.id.widget_power_watts, if (isCharging) String.format(Locale.US, "%.1f W", powerWatts) else "Discharging")
            views.setTextViewText(R.id.widget_charger_name, if (isCharging) "Charging Active" else "On Battery Power")
            views.setTextViewText(R.id.widget_metrics_sub, "${kotlin.math.abs(currentmA)} mA · ${String.format(Locale.US, "%.1f", tempC)} °C")

            // Tap widget to open MainActivity
            val launchIntent = Intent(context, MainActivity::class.java)
            val flags = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            val pendingIntent = PendingIntent.getActivity(context, 0, launchIntent, flags)
            views.setOnClickPendingIntent(R.id.widget_app_title, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        updateAllWidgets(context)
    }
}
