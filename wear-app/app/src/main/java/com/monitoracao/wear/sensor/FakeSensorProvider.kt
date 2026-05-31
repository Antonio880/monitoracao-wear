package com.monitoracao.wear.sensor

import android.util.Log
import com.monitoracao.wear.data.SensorReading
import com.monitoracao.wear.data.SensorRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

class FakeSensorProvider(
    private val scope: CoroutineScope,
    private val repository: SensorRepository
) {

    private val _heartRate = MutableStateFlow(0)
    val heartRate: StateFlow<Int> = _heartRate

    private val _spo2 = MutableStateFlow(0)
    val spo2: StateFlow<Int> = _spo2

    private val _accelerometer = MutableStateFlow(Triple(0f, 0f, 0f))
    val accelerometer: StateFlow<Triple<Float, Float, Float>> = _accelerometer

    private var hrJob: Job? = null
    private var spo2Job: Job? = null
    private var accelJob: Job? = null

    fun start() {
        Log.d(TAG, "Iniciando FakeSensorProvider (modo emulador)")

        hrJob = scope.launch {
            var baseBpm = 72
            while (true) {
                baseBpm += Random.nextInt(-2, 3)
                baseBpm = baseBpm.coerceIn(55, 110)
                _heartRate.value = baseBpm

                repository.submit(
                    SensorReading(
                        sensorType = "heart_rate",
                        hrBpm = baseBpm,
                        hrIbi = (60_000.0 / baseBpm).toInt(),
                        hrStatus = "GOOD"
                    )
                )
                delay(1000L)
            }
        }

        spo2Job = scope.launch {
            var baseSpO2 = 97
            while (true) {
                baseSpO2 += Random.nextInt(-1, 2)
                baseSpO2 = baseSpO2.coerceIn(94, 100)
                _spo2.value = baseSpO2

                repository.submit(
                    SensorReading(
                        sensorType = "spo2",
                        spo2Value = baseSpO2,
                        spo2Status = "GOOD"
                    )
                )
                delay(30_000L)
            }
        }

        accelJob = scope.launch {
            while (true) {
                val x = Random.nextFloat() * 0.4f - 0.2f
                val y = Random.nextFloat() * 0.4f - 0.2f
                val z = 9.8f + Random.nextFloat() * 0.2f - 0.1f
                _accelerometer.value = Triple(x, y, z)

                repository.submit(
                    SensorReading(
                        sensorType = "accelerometer",
                        accelX = x,
                        accelY = y,
                        accelZ = z
                    )
                )
                delay(1000L)
            }
        }
    }

    fun stop() {
        hrJob?.cancel()
        spo2Job?.cancel()
        accelJob?.cancel()
        Log.d(TAG, "FakeSensorProvider parado")
    }

    companion object {
        private const val TAG = "FakeSensorProvider"
    }
}
