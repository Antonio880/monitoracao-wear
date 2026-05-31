package com.monitoracao.wear.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SensorReading(
    @SerialName("device_id") val deviceId: String = "emulator-default",
    @SerialName("sensor_type") val sensorType: String,
    @SerialName("hr_bpm") val hrBpm: Int? = null,
    @SerialName("hr_ibi") val hrIbi: Int? = null,
    @SerialName("hr_status") val hrStatus: String? = null,
    @SerialName("spo2_value") val spo2Value: Int? = null,
    @SerialName("spo2_status") val spo2Status: String? = null,
    @SerialName("accel_x") val accelX: Float? = null,
    @SerialName("accel_y") val accelY: Float? = null,
    @SerialName("accel_z") val accelZ: Float? = null,
    @SerialName("recorded_at") val recordedAt: String? = null
)
