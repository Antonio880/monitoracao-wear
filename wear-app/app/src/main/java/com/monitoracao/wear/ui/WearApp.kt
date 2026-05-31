package com.monitoracao.wear.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.monitoracao.wear.sensor.SensorManagerService
import com.monitoracao.wear.ui.theme.HealthMonitorTheme
import kotlinx.coroutines.flow.MutableStateFlow

@Composable
fun WearApp(sensorManager: SensorManagerService) {
    var isRunning by remember { mutableStateOf(false) }
    val isFake by sensorManager.isUsingFakeData.collectAsState()

    val hrFlow = if (isFake) {
        sensorManager.fakeProvider?.heartRate ?: MutableStateFlow(0)
    } else {
        sensorManager.heartRateTracker.heartRate
    }

    val spo2Flow = if (isFake) {
        sensorManager.fakeProvider?.spo2 ?: MutableStateFlow(0)
    } else {
        sensorManager.spo2Tracker.spo2
    }

    val accelFlow = if (isFake) {
        sensorManager.fakeProvider?.accelerometer ?: MutableStateFlow(Triple(0f, 0f, 0f))
    } else {
        sensorManager.accelerometerTracker.accelerometer
    }

    HealthMonitorTheme {
        SensorScreen(
            heartRate = hrFlow,
            spo2 = spo2Flow,
            accelerometer = accelFlow,
            connectionStatus = sensorManager.connectionStatus,
            isRunning = isRunning,
            onToggle = {
                if (isRunning) {
                    sensorManager.disconnect()
                } else {
                    sensorManager.connect()
                }
                isRunning = !isRunning
            }
        )
    }
}
