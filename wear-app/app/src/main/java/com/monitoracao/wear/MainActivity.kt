package com.monitoracao.wear

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.monitoracao.wear.sensor.SensorManagerService
import com.monitoracao.wear.ui.WearApp

class MainActivity : ComponentActivity() {

    private lateinit var sensorManager: SensorManagerService

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (allGranted) {
            setupUI()
        } else {
            setupUI()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sensorManager = SensorManagerService(this)
        requestPermissions()
    }

    private fun requestPermissions() {
        val requiredPermissions = arrayOf(
            Manifest.permission.BODY_SENSORS,
            Manifest.permission.ACTIVITY_RECOGNITION
        )

        val needsPermission = requiredPermissions.any {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (needsPermission) {
            permissionLauncher.launch(requiredPermissions)
        } else {
            setupUI()
        }
    }

    private fun setupUI() {
        setContent {
            WearApp(sensorManager = sensorManager)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        sensorManager.disconnect()
    }
}
