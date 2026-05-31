package com.monitoracao.wear.sensor

import android.util.Log
import com.monitoracao.wear.data.SensorReading
import com.monitoracao.wear.data.SensorRepository
import com.samsung.android.service.health.tracking.HealthTracker
import com.samsung.android.service.health.tracking.data.DataPoint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AccelerometerTracker(
    private val repository: SensorRepository
) {

    private val _accelerometer = MutableStateFlow(Triple(0f, 0f, 0f))
    val accelerometer: StateFlow<Triple<Float, Float, Float>> = _accelerometer

    private var tracker: HealthTracker? = null
    private var sampleCount = 0
    private var sumX = 0f
    private var sumY = 0f
    private var sumZ = 0f

    val listener = object : HealthTracker.TrackerEventListener {
        override fun onDataReceived(dataPoints: List<DataPoint>) {
            for (dp in dataPoints) {
                try {
                    val x = dp.getValue(com.samsung.android.service.health.tracking.data.ValueKey.AccelerometerSet.ACCELEROMETER_X).toFloat()
                    val y = dp.getValue(com.samsung.android.service.health.tracking.data.ValueKey.AccelerometerSet.ACCELEROMETER_Y).toFloat()
                    val z = dp.getValue(com.samsung.android.service.health.tracking.data.ValueKey.AccelerometerSet.ACCELEROMETER_Z).toFloat()

                    sumX += x
                    sumY += y
                    sumZ += z
                    sampleCount++

                    // Downsample: emite média a cada 25 amostras (~1 Hz a partir de 25 Hz)
                    if (sampleCount >= DOWNSAMPLE_FACTOR) {
                        val avgX = sumX / sampleCount
                        val avgY = sumY / sampleCount
                        val avgZ = sumZ / sampleCount

                        _accelerometer.value = Triple(avgX, avgY, avgZ)

                        repository.submit(
                            SensorReading(
                                sensorType = "accelerometer",
                                accelX = avgX,
                                accelY = avgY,
                                accelZ = avgZ
                            )
                        )

                        sampleCount = 0
                        sumX = 0f
                        sumY = 0f
                        sumZ = 0f
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Erro ao processar acelerómetro: ${e.message}")
                }
            }
        }

        override fun onFlushCompleted() {
            Log.d(TAG, "Flush acelerómetro completo")
        }

        override fun onError(error: HealthTracker.TrackerError) {
            Log.e(TAG, "Erro acelerómetro tracker: $error")
        }
    }

    fun setTracker(healthTracker: HealthTracker) {
        tracker = healthTracker
    }

    fun stop() {
        tracker?.unsetEventListener()
        tracker = null
    }

    companion object {
        private const val TAG = "AccelerometerTracker"
        private const val DOWNSAMPLE_FACTOR = 25
    }
}
