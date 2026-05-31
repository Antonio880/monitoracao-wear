package com.monitoracao.wear.sensor

import android.util.Log
import com.monitoracao.wear.data.SensorReading
import com.monitoracao.wear.data.SensorRepository
import com.samsung.android.service.health.tracking.HealthTracker
import com.samsung.android.service.health.tracking.data.DataPoint
import com.samsung.android.service.health.tracking.data.ValueKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class HeartRateTracker(
    private val repository: SensorRepository
) {

    private val _heartRate = MutableStateFlow(0)
    val heartRate: StateFlow<Int> = _heartRate

    private var tracker: HealthTracker? = null

    val listener = object : HealthTracker.TrackerEventListener {
        override fun onDataReceived(dataPoints: List<DataPoint>) {
            for (dp in dataPoints) {
                try {
                    val bpm = dp.getValue(ValueKey.HeartRateSet.HEART_RATE)
                    val status = dp.getValue(ValueKey.HeartRateSet.HEART_RATE_STATUS)

                    val ibiList: List<Int> = try {
                        dp.getValue(ValueKey.HeartRateSet.IBI_LIST)
                    } catch (_: Exception) {
                        emptyList()
                    }
                    val ibi = ibiList.firstOrNull()

                    if (bpm > 0) {
                        _heartRate.value = bpm

                        repository.submit(
                            SensorReading(
                                sensorType = "heart_rate",
                                hrBpm = bpm,
                                hrIbi = ibi,
                                hrStatus = mapStatus(status)
                            )
                        )
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Erro ao processar HR: ${e.message}")
                }
            }
        }

        override fun onFlushCompleted() {
            Log.d(TAG, "Flush HR completo")
        }

        override fun onError(error: HealthTracker.TrackerError) {
            Log.e(TAG, "Erro HR tracker: $error")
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
            0 -> "GOOD"
            -1 -> "UNRELIABLE"
            else -> "UNKNOWN($status)"
        }
    }

    companion object {
        private const val TAG = "HeartRateTracker"
    }
}
