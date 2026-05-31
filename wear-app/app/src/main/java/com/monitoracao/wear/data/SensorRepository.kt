package com.monitoracao.wear.data

import android.util.Log
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SensorRepository {

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val buffer = Channel<SensorReading>(capacity = Channel.BUFFERED)

    init {
        scope.launch { processBuffer() }
    }

    fun submit(reading: SensorReading) {
        buffer.trySend(reading)
    }

    private suspend fun processBuffer() {
        val batch = mutableListOf<SensorReading>()

        while (true) {
            val reading = buffer.receiveCatching().getOrNull() ?: break
            batch.add(reading)

            while (batch.size < BATCH_SIZE) {
                val extra = buffer.tryReceive().getOrNull() ?: break
                batch.add(extra)
            }

            if (batch.isNotEmpty()) {
                flush(batch.toList())
                batch.clear()
            }

            delay(FLUSH_INTERVAL_MS)
        }
    }

    private suspend fun flush(readings: List<SensorReading>) {
        try {
            supabaseClient.from("sensor_readings").insert(readings)
            Log.d(TAG, "Enviadas ${readings.size} leituras para Supabase")
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao enviar leituras: ${e.message}", e)
        }
    }

    companion object {
        private const val TAG = "SensorRepository"
        private const val BATCH_SIZE = 10
        private const val FLUSH_INTERVAL_MS = 2000L
    }
}
