package com.example.shakeyroo

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.shakeyroo.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var isServiceRunning = false

    private val sensitivityLabels by lazy {
        arrayOf(
            getString(R.string.sensitivity_level_0),
            getString(R.string.sensitivity_level_1),
            getString(R.string.sensitivity_level_2),
            getString(R.string.sensitivity_level_3),
            getString(R.string.sensitivity_level_4)
        )
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startShakeService()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        setupModeSelector()
        setupSensitivitySlider()
        updateUI()
    }

    override fun onResume() {
        super.onResume()
        updateUI()
    }

    private fun setupUI() {
        binding.btnToggleService.setOnClickListener {
            if (isServiceRunning) {
                stopShakeService()
            } else {
                checkPermissionsAndStartService()
            }
        }

        binding.btnPermission.setOnClickListener {
            openWriteSettingsPermission()
        }
    }

    private fun setupModeSelector() {
        val savedMode = Prefs.getMode(this)
        when (savedMode) {
            Prefs.MODE_TOGGLE -> binding.rbModeToggle.isChecked = true
            Prefs.MODE_PORTRAIT -> binding.rbModePortrait.isChecked = true
        }

        binding.rgMode.setOnCheckedChangeListener { _, checkedId ->
            val mode = when (checkedId) {
                R.id.rbModeToggle -> Prefs.MODE_TOGGLE
                R.id.rbModePortrait -> Prefs.MODE_PORTRAIT
                else -> Prefs.MODE_TOGGLE
            }
            Prefs.setMode(this, mode)

            if (isServiceRunning) {
                sendSettingsToService()
            }
        }
    }

    private fun setupSensitivitySlider() {
        val savedLevel = Prefs.getSensitivityLevel(this)
        binding.sliderSensitivity.value = savedLevel.toFloat()
        updateSensitivityLabel(savedLevel)

        binding.sliderSensitivity.addOnChangeListener { _, value, fromUser ->
            if (fromUser) {
                val level = value.toInt()
                Prefs.setSensitivityLevel(this, level)
                updateSensitivityLabel(level)

                if (isServiceRunning) {
                    sendSettingsToService()
                }
            }
        }
    }

    private fun sendSettingsToService() {
        val intent = Intent(this, ShakeService::class.java).apply {
            action = ShakeService.ACTION_UPDATE_SETTINGS
            putExtra(ShakeService.EXTRA_SENSITIVITY_LEVEL, Prefs.getSensitivityLevel(this@MainActivity))
            putExtra(ShakeService.EXTRA_MODE, Prefs.getMode(this@MainActivity))
        }
        startService(intent)
    }

    private fun updateSensitivityLabel(level: Int) {
        binding.tvSensitivityValue.text = sensitivityLabels.getOrElse(level) { sensitivityLabels[2] }
    }

    private fun updateUI() {
        val hasWriteSettingsPermission = Settings.System.canWrite(this)

        if (!hasWriteSettingsPermission) {
            binding.tvStatus.text = getString(R.string.status_permission_required)
            binding.tvStatus.setTextColor(ContextCompat.getColor(this, R.color.status_stopped))
            binding.btnPermission.visibility = View.VISIBLE
            binding.btnToggleService.isEnabled = false
        } else {
            binding.btnPermission.visibility = View.GONE
            binding.btnToggleService.isEnabled = true

            if (isServiceRunning) {
                binding.tvStatus.text = getString(R.string.status_service_running)
                binding.tvStatus.setTextColor(ContextCompat.getColor(this, R.color.status_running))
                binding.btnToggleService.text = getString(R.string.btn_stop_service)
            } else {
                binding.tvStatus.text = getString(R.string.status_service_stopped)
                binding.tvStatus.setTextColor(ContextCompat.getColor(this, R.color.status_stopped))
                binding.btnToggleService.text = getString(R.string.btn_start_service)
            }
        }
    }

    private fun checkPermissionsAndStartService() {
        if (!Settings.System.canWrite(this)) {
            openWriteSettingsPermission()
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }

        startShakeService()
    }

    private fun startShakeService() {
        val intent = Intent(this, ShakeService::class.java)
        ContextCompat.startForegroundService(this, intent)
        isServiceRunning = true
        updateUI()
    }

    private fun stopShakeService() {
        val intent = Intent(this, ShakeService::class.java)
        stopService(intent)
        isServiceRunning = false
        updateUI()
    }

    private fun openWriteSettingsPermission() {
        val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
            data = Uri.parse("package:$packageName")
        }
        startActivity(intent)
    }
}
