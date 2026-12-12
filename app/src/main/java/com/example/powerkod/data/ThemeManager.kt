package com.example.powerkod.data

import android.content.Context

class ThemeManager(context: Context) {
    private val prefs = context.getSharedPreferences("powerkod_theme_prefs", Context.MODE_PRIVATE)

    fun getSelectedTheme(): ChargingTheme {
        val name = prefs.getString("selected_theme", ChargingTheme.FROSTED_ORANGE.name)
        return try {
            ChargingTheme.valueOf(name ?: ChargingTheme.FROSTED_ORANGE.name)
        } catch (_: Exception) {
            ChargingTheme.FROSTED_ORANGE
        }
    }

    fun setSelectedTheme(theme: ChargingTheme) {
        prefs.edit().putString("selected_theme", theme.name).apply()
    }

    fun getSelectedAnimation(): AnimationStyle {
        val name = prefs.getString("selected_animation", AnimationStyle.FROSTED_CAPSULE.name)
        return try {
            AnimationStyle.valueOf(name ?: AnimationStyle.FROSTED_CAPSULE.name)
        } catch (_: Exception) {
            AnimationStyle.FROSTED_CAPSULE
        }
    }

    fun setSelectedAnimation(animation: AnimationStyle) {
        prefs.edit().putString("selected_animation", animation.name).apply()
    }

    fun getSelectedMetricsStyle(): MetricsStyle {
        val name = prefs.getString("selected_metrics_style", MetricsStyle.CIRCULAR_ORBITAL.name)
        return try {
            MetricsStyle.valueOf(name ?: MetricsStyle.CIRCULAR_ORBITAL.name)
        } catch (_: Exception) {
            MetricsStyle.CIRCULAR_ORBITAL
        }
    }

    fun setSelectedMetricsStyle(style: MetricsStyle) {
        prefs.edit().putString("selected_metrics_style", style.name).apply()
    }

    fun is3dFloatingEnabled(): Boolean {
        return prefs.getBoolean("is_3d_floating_enabled", true)
    }

    fun set3dFloatingEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("is_3d_floating_enabled", enabled).apply()
    }
}
