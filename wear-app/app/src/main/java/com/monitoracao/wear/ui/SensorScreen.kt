package com.monitoracao.wear.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.ButtonDefaults
import androidx.wear.compose.material.Text
import com.monitoracao.wear.ui.theme.AccelGreen
import com.monitoracao.wear.ui.theme.HeartRed
import com.monitoracao.wear.ui.theme.OnSurfaceLight
import com.monitoracao.wear.ui.theme.SpO2Blue
import com.monitoracao.wear.ui.theme.SurfaceDark
import kotlinx.coroutines.flow.StateFlow

@Composable
fun SensorScreen(
    heartRate: StateFlow<Int>,
    spo2: StateFlow<Int>,
    accelerometer: StateFlow<Triple<Float, Float, Float>>,
    connectionStatus: StateFlow<String>,
    isRunning: Boolean,
    onToggle: () -> Unit
) {
    val hr by heartRate.collectAsState()
    val sp by spo2.collectAsState()
    val accel by accelerometer.collectAsState()
    val status by connectionStatus.collectAsState()

    val listState = rememberScalingLazyListState()

    ScalingLazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceDark),
        state = listState,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Botão Iniciar/Parar (primeiro para ficar visível de imediato)
        item {
            Button(
                onClick = onToggle,
                modifier = Modifier.size(width = 120.dp, height = 40.dp),
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = if (isRunning) HeartRed else AccelGreen
                )
            ) {
                Text(
                    text = if (isRunning) "Parar" else "Iniciar",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Status
        item {
            Text(
                text = status,
                fontSize = 11.sp,
                color = OnSurfaceLight.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )
        }

        // Heart Rate
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (hr > 0) "$hr BPM" else "-- BPM",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = HeartRed
                )
            }
        }

        // SpO2
        item {
            Text(
                text = if (sp > 0) "SpO2: $sp%" else "SpO2: --%",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = SpO2Blue,
                textAlign = TextAlign.Center
            )
        }

        // Accelerometer
        item {
            Text(
                text = "x:${"%.1f".format(accel.first)} y:${"%.1f".format(accel.second)} z:${"%.1f".format(accel.third)}",
                fontSize = 12.sp,
                color = AccelGreen,
                textAlign = TextAlign.Center
            )
        }
    }
}
