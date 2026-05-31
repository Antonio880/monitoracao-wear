package com.monitoracao.wear.sensor

import android.util.Log
import com.monitoracao.wear.data.SensorReading
import com.monitoracao.wear.data.SensorRepository
import com.samsung.android.service.health.tracking.HealthTracker
import com.samsung.android.service.health.tracking.data.DataPoint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SpO2Tracker(
    private val repository: SensorRepository
) {

    private val _spo2 = MutableStateFlow(0)
    val spo2: StateFlow<Int> = _spo2

    private var tracker: HealthTracker? = null

    val listener = object : HealthTracker.TrackerEventListener {
        override fun onDataReceived(dataPoints: List<DataPoint>) {
            for (dp in dataPoints) {
                try {
                    val value = dp.getValue(com.samsung.android.service.health.tracking.data.ValueKey.SpO2Set.SPO2)
                    val status = dp.getValue(com.samsung.android.service.health.tracking.data.ValueKey.SpO2Set.STATUS)

                    if (value > 0) {
                        _spo2.value = value

                        repository.submit(
                            SensorReading(
                                sensorType = "spo2",
                                spo2Value = value,
                                spo2Status = mapStatus(status)
                            )
                        )
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Erro ao processar SpO2: ${e.message}")
                }
            }
        }

        override fun onFlushCompleted() {
            Log.d(TAG, "Flush SpO2 completo")
        }

        override fun onError(error: HealthTracker.TrackerError) {
            Log.e(TAG, "Erro SpO2 tracker: $error")
        }
    }

    fun setTracker(healthTracker: HealthTracker) {
        tracker = healthTracker
    }

    fun stop() {
        tracker?.unsetEventListener()
        tracker = null
    }

    private fun mapStatus(status: Int): String {
        return when (status) {
            0 -> "MEASUREMENT_COMPLETED"
            -1 -> "MEASUREMENT_FAILED"
            else -> "UNKNOWN($status)"
        }
    }

    companion object {
        private const val TAG = "SpO2Tracker"
    }
}
