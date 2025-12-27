package com.example.shakeyroo

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import kotlin.math.sqrt

class ShakeDetector(
    private val onShake: () -> Unit
) : SensorEventListener {

    companion object {
        private const val SHAKE_DEBOUNCE_MS = 1500L

        // 감도 레벨별 threshold (낮을수록 민감)
        val THRESHOLD_LEVELS = floatArrayOf(
            6.0f,   // 레벨 0: 매우 민감
            9.0f,   // 레벨 1: 민감
            12.0f,  // 레벨 2: 보통 (기본값)
            16.0f,  // 레벨 3: 둔감
            22.0f   // 레벨 4: 매우 둔감
        )
        const val DEFAULT_LEVEL = 2
    }

    var threshold: Float = THRESHOLD_LEVELS[DEFAULT_LEVEL]

    private var lastShakeTime = 0L

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_ACCELEROMETER) return

        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        val acceleration = sqrt(x * x + y * y + z * z) - 9.81f

        if (acceleration > threshold) {
            val now = System.currentTimeMillis()
            if (now - lastShakeTime > SHAKE_DEBOUNCE_MS) {
                lastShakeTime = now
                onShake()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Not used
    }
}
