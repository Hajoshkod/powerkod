# ⚡ POWERKOD
> **Next-Gen Charging HUD & Battery Guardian for Android**  
> *Developer: hajoshkod | 2026*

---

## 🌟 Overview

**POWERKOD** is a futuristic, ultra-compact Android charging animation, live metrics monitor, and hardware security defense system built natively with **Kotlin** and **Jetpack Compose**.

When plugged into any AC adapter, PC USB port, or wireless pad, **POWERKOD** instantly wakes up your screen and displays a 3D gyroscope-controlled Watch Face charging animation core, real-time power metrics ($W, mA, V, °C$), charger identification, and BadUSB hardware threat detection.

---

## ✨ Key Features

### 🌀 1. 3D Gyroscope Motion & Levitation Core
* **Real-time 3D Perspective Tilt**: Tilting your physical phone in 3D space (`rotationX`, `rotationY`) rotates the charging core in real-time using device gyroscope sensors.
* **Spatial Levitation**: Continuous smooth $Y$-axis floating animation with perspective projection.

### ⌚ 2. 7 Selectable Watch Face Animations
1. 🩸 **Blood Pressure Twin Arcs**: Twin side progress arcs with traffic-light markers and traveling glint pulses.
2. 🏃 **Activity Chapters**: Segmented chapter rings with direction chevrons.
3. ☀️ **Sun & Moon Day Cycle**: Day/night gradient ring with sun and moon badges and a charge pointer.
4. ❤️ **Heart Rate Vessel**: U-shaped glass vessel filled with soft, rising plasma bubbles.
5. 🧭 **Compass Satellite Arc**: Double arc with satellite indicators and a compass needle.
6. 💊 **Medication 24h Dial**: 24-hour dot dial with quadrant badges and a full-charge checkmark.
7. 🖼️ **Custom Photo / GIF Wallpaper**: Pick any photo or animated GIF from your device gallery.

### 🛡️ 3. Hardware Security & Malicious Cable Defense
* **🚨 O.M.G / USB Ninja Cable Alert**: Scans attached USB hardware descriptors. If a hidden BadUSB payload, O.M.G cable, or keylogger is detected, it triggers a red alert screen and emergency security sound.
* **🛡️ PC & Public USB Data Risk Advisory**: Detects when connected to PC USB ports or public charging kiosks, warning about Juice Jacking risks and checking if Android ADB Debugging is active.

### 📊 4. 5 Customizable Metrics Display Styles
* ⭕ **Circular Orbital Gauges**: 4 glass sphere ring meters with active progress arcs.
* 📊 **Cyber Energy Bars**: Horizontal sci-fi segmented progress bars.
* 🌌 **Hologram Dot Matrix**: Concentric dashed dot rings with holographic readouts.
* 💊 **Minimal Linear Capsules**: Floating inline pill capsules.
* 🏎️ **Tachometer Dashboard**: Digital racing tachometers with redline warning zones.

### 🌙 5. Battery Saver Always On Display (AOD) Mode
* **1-Minute Auto-Dim**: After 60 seconds of idle charging, the app dims screen brightness to `0.05f` and switches to a **Pure OLED Black (`#000000`)** display to prevent battery drain and screen burn-in.
* **Instant Tap Wake-Up**: Tapping anywhere on the screen instantly restores the full UI.

### 🔊 6. Custom Sci-Fi Audio & Voice Feedback
* **Voice Connection Feedback**: Announces connected charger name and output (e.g. *"Super Fast Charger 25W connected at 24.5 Watts"*).
* **Thermal Overheat Alarm**: Triggers alarm sound and voice warning if battery temperature exceeds **45°C**.

### 📲 7. Home Screen Live Speed & Wattage Widget
* **AppWidget Integration**: Displays live Charging Wattage ($W$), Battery %, Current ($mA$), Temp (°C), and Charger Name directly on your Android home screen.

---

## 🛠️ Tech Stack & Architecture

* **Language**: Kotlin 2.2+
* **UI Framework**: Jetpack Compose (Material3)
* **Graphics**: Custom Canvas 2D/3D Drawing, `graphicsLayer` perspective transforms
* **Hardware APIs**: `BatteryManager`, `UsbManager`, `SensorManager` (Gyroscope / Rotation Vector), `TextToSpeech`, `ToneGenerator`
* **Architecture**: Clean Modular Architecture (Flow, StateFlow, Coroutines, SharedPreferences)

---

## 🚀 How to Build & Run

### Prerequisites
* Android Studio Ladybug (or newer)
* JDK 11 or 17
* Android SDK 35/36/37
* Minimum SDK: Android 7.0 (API 24)

### Build Commands
```bash
# Clone the repository
git clone https://github.com/YOUR_USERNAME/powerkod.git
cd powerkod

# Build Debug APK
./gradlew assembleDebug
```

---

## 📤 Publishing to GitHub Guide

1. Open Terminal or Command Prompt in the project folder.
2. Initialize Git:
   ```bash
   git init
   git add .
   git commit -m "Initial commit of POWERKOD Android app"
   ```
3. Create a new repository on [GitHub](https://github.com/new) named **`powerkod`**.
4. Link local repo to GitHub and push:
   ```bash
   git remote add origin https://github.com/YOUR_USERNAME/powerkod.git
   git branch -M main
   git push -u origin main
   ```

---

## 📄 License

Distributed under the MIT License. See `LICENSE` for more information.

*Created by **hajoshkod** · 2026*
