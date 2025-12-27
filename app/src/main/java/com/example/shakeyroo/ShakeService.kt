package com.example.shakeyroo

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.widget.Toast
import androidx.core.app.NotificationCompat

class ShakeService : Service() {

    companion object {
        private const val NOTIFICATION_ID = 1
        private const val CHANNEL_ID = "shake_service_channel"
        const val ACTION_STOP_SERVICE = "com.example.shakeyroo.STOP_SERVICE"
        const val ACTION_UPDATE_SETTINGS = "com.example.shakeyroo.UPDATE_SETTINGS"
        const val EXTRA_SENSITIVITY_LEVEL = "sensitivity_level"
        const val EXTRA_MODE = "mode"
    }

    private lateinit var sensorManager: SensorManager
    private var shakeDetector: ShakeDetector? = null
    private var accelerometer: Sensor? = null
    private var currentMode: Int = Prefs.MODE_TOGGLE

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        initializeSensor()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP_SERVICE -> {
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_UPDATE_SETTINGS -> {
                updateSettings(intent)
                return START_STICKY
            }
        }

        loadSettings()
        startForeground(NOTIFICATION_ID, createNotification())
        registerSensor()

        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        unregisterSensor()
    }

    private fun initializeSensor() {
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        shakeDetector = ShakeDetector { onShakeDetected() }
    }

    private fun loadSettings() {
        val level = Prefs.getSensitivityLevel(this)
        shakeDetector?.threshold = ShakeDetector.THRESHOLD_LEVELS.getOrElse(level) {
            ShakeDetector.THRESHOLD_LEVELS[ShakeDetector.DEFAULT_LEVEL]
        }
        currentMode = Prefs.getMode(this)
    }

    private fun updateSettings(intent: Intent) {
        val level = intent.getIntExtra(EXTRA_SENSITIVITY_LEVEL, ShakeDetector.DEFAULT_LEVEL)
        shakeDetector?.threshold = ShakeDetector.THRESHOLD_LEVELS.getOrElse(level) {
            ShakeDetector.THRESHOLD_LEVELS[ShakeDetector.DEFAULT_LEVEL]
        }
        currentMode = intent.getIntExtra(EXTRA_MODE, Prefs.MODE_TOGGLE)
    }

    private fun registerSensor() {
        accelerometer?.let { sensor ->
            sensorManager.registerListener(
                shakeDetector,
                sensor,
                SensorManager.SENSOR_DELAY_NORMAL
            )
        }
    }

    private fun unregisterSensor() {
        shakeDetector?.let { detector ->
            sensorManager.unregisterListener(detector)
        }
    }

    private fun onShakeDetected() {
        if (!Settings.System.canWrite(this)) {
            return
        }

        when (currentMode) {
            Prefs.MODE_TOGGLE -> toggleAutoRotation()
            Prefs.MODE_PORTRAIT -> togglePortraitMode()
        }
    }

    private fun toggleAutoRotation() {
        val currentRotation = Settings.System.getInt(
            contentResolver,
            Settings.System.ACCELEROMETER_ROTATION,
            0
        )

        val newRotation = if (currentRotation == 1) 0 else 1
        Settings.System.putInt(
            contentResolver,
            Settings.System.ACCELEROMETER_ROTATION,
            newRotation
        )

        val message = if (newRotation == 1) {
            getString(R.string.toast_rotation_enabled)
        } else {
            getString(R.string.toast_rotation_disabled)
        }
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun togglePortraitMode() {
        val currentRotation = Settings.System.getInt(
            contentResolver,
            Settings.System.ACCELEROMETER_ROTATION,
            0
        )

        if (currentRotation == 1) {
            // 자동 회전이 켜져 있으면 -> 세로 고정
            Settings.System.putInt(
                contentResolver,
                Settings.System.ACCELEROMETER_ROTATION,
                0
            )
            Settings.System.putInt(
                contentResolver,
                Settings.System.USER_ROTATION,
                0  // 0 = Portrait
            )
            Toast.makeText(this, getString(R.string.toast_rotation_disabled), Toast.LENGTH_SHORT).show()
        } else {
            // 자동 회전이 꺼져 있으면 -> 자동 회전 켜기
            Settings.System.putInt(
                contentResolver,
                Settings.System.ACCELEROMETER_ROTATION,
                1
            )
            Toast.makeText(this, getString(R.string.toast_rotation_enabled), Toast.LENGTH_SHORT).show()
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.notification_channel_description)
            }

            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        val mainIntent = Intent(this, MainActivity::class.java)
        val mainPendingIntent = PendingIntent.getActivity(
            this,
            0,
            mainIntent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, ShakeService::class.java).apply {
            action = ACTION_STOP_SERVICE
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            0,
            stopIntent,
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.notification_title))
            .setContentText(getString(R.string.notification_text))
            .setSmallIcon(android.R.drawable.ic_menu_rotate)
            .setContentIntent(mainPendingIntent)
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                getString(R.string.notification_action_stop),
                stopPendingIntent
            )
            .setOngoing(true)
            .build()
    }
}
