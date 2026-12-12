package com.example.powerkod.data

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class GyroOrientation(
    val pitchDegrees: Float = 0f,
    val rollDegrees: Float = 0f
)

class GyroscopeSensorTracker(context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val rotationSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        ?: sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private val _orientationFlow = MutableStateFlow(GyroOrientation())
    val orientationFlow: StateFlow<GyroOrientation> = _orientationFlow.asStateFlow()

    private var smoothPitch = 0f
    private var smoothRoll = 0f

    fun startListening() {
        rotationSensor?.let { sensor ->
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    fun stopListening() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return

        if (event.sensor.type == Sensor.TYPE_ROTATION_VECTOR) {
            val rotationMatrix = FloatArray(9)
            SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)

            val orientationValues = FloatArray(3)
            SensorManager.getOrientation(rotationMatrix, orientationValues)

            val targetPitch = Math.toDegrees(orientationValues[1].toDouble()).toFloat().coerceIn(-45f, 45f)
            val targetRoll = Math.toDegrees(orientationValues[2].toDouble()).toFloat().coerceIn(-45f, 45f)

            // Low pass filter for butter-smooth 3D movement
            smoothPitch += (targetPitch - smoothPitch) * 0.15f
            smoothRoll += (targetRoll - smoothRoll) * 0.15f

            _orientationFlow.value = GyroOrientation(
                pitchDegrees = smoothPitch,
                rollDegrees = smoothRoll
            )
        } else if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
            val ax = event.values[0]
            val ay = event.values[1]

            val targetRoll = (-ax * 4f).coerceIn(-35f, 35f)
            val targetPitch = (ay * 4f).coerceIn(-35f, 35f)

            smoothPitch += (targetPitch - smoothPitch) * 0.15f
            smoothRoll += (targetRoll - smoothRoll) * 0.15f

            _orientationFlow.value = GyroOrientation(
                pitchDegrees = smoothPitch,
                rollDegrees = smoothRoll
            )
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}
