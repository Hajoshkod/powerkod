package com.example.powerkod.data

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.speech.tts.TextToSpeech
import java.util.Locale

class AudioFeedbackManager(private val context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isTtsReady = false

    init {
        try {
            tts = TextToSpeech(context, this)
        } catch (_: Exception) {
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale.US)
            isTtsReady = result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED
        }
    }

    fun playConnectionSound(chargerName: String, powerWatts: Float, enableVoice: Boolean = true, enableTone: Boolean = true) {
        if (enableTone) {
            try {
                val toneGen = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 90)
                toneGen.startTone(ToneGenerator.TONE_PROP_BEEP, 150)
            } catch (_: Exception) {
            }
        }

        if (enableVoice && isTtsReady) {
            val message = if (powerWatts > 0f) {
                String.format(Locale.US, "%s connected at %.1f Watts.", chargerName, powerWatts)
            } else {
                "$chargerName connected."
            }
            tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "POWERKOD_TTS_CONN")
        }
    }

    fun playOverheatAlert() {
        try {
            val toneGen = ToneGenerator(AudioManager.STREAM_ALARM, 100)
            toneGen.startTone(ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK, 300)
        } catch (_: Exception) {
        }

        if (isTtsReady) {
            tts?.speak("Warning. Battery temperature high. Overheat safeguard active.", TextToSpeech.QUEUE_ADD, null, "POWERKOD_TTS_OVERHEAT")
        }
    }

    fun playMaliciousCableSecurityAlert() {
        try {
            val toneGen = ToneGenerator(AudioManager.STREAM_ALARM, 100)
            toneGen.startTone(ToneGenerator.TONE_SUP_ERROR, 500)
        } catch (_: Exception) {
        }

        if (isTtsReady) {
            tts?.speak("Security Red Alert! Malicious USB Ninja or O.M.G Cable detected! Disconnect immediately!", TextToSpeech.QUEUE_FLUSH, null, "POWERKOD_TTS_OMG_CABLE")
        }
    }

    fun playPublicUsbSecurityWarning(isAdbOn: Boolean) {
        try {
            val toneGen = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80)
            toneGen.startTone(ToneGenerator.TONE_PROP_BEEP2, 200)
        } catch (_: Exception) {
        }

        if (isTtsReady) {
            val msg = if (isAdbOn) {
                "Security Warning: Connected to PC or Public USB. A D B Debugging is active! Set USB to Charge Only."
            } else {
                "Security Warning: Connected to PC or Public USB port. Data transfer risk active."
            }
            tts?.speak(msg, TextToSpeech.QUEUE_ADD, null, "POWERKOD_TTS_PUBLIC_USB")
        }
    }

    fun shutdown() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
    }
}
