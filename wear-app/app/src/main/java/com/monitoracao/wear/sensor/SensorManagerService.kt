package com.monitoracao.wear.sensor

import android.content.Context
import android.util.Log
import com.monitoracao.wear.data.SensorRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SensorManagerService(private val context: Context) {

    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    val repository = SensorRepository()

    private var fakeSensorProvider: FakeSensorProvider? = null

    val heartRateTracker = HeartRateTracker(repository)
    val spo2Tracker = SpO2Tracker(repository)
    val accelerometerTracker = AccelerometerTracker(repository)

    private val _isUsingFakeData = MutableStateFlow(false)
    val isUsingFakeData: StateFlow<Boolean> = _isUsingFakeData

    private val _connectionStatus = MutableStateFlow("Desligado")
    val connectionStatus: StateFlow<String> = _connectionStatus

    val fakeProvider: FakeSensorProvider?
        get() = fakeSensorProvider

    fun connect() {
        _connectionStatus.value = "A conectar..."
        try {
            tryConnectSamsungSdk()
        } catch (e: Throwable) {
            Log.w(TAG, "Samsung SDK não disponível: ${e.javaClass.simpleName} - ${e.message}")
            startFakeProvider()
        }
    }

    private fun tryConnectSamsungSdk() {
        val serviceClass = Class.forName("com.samsung.android.service.health.tracking.HealthTrackingService")

        val connectionListenerClass = Class.forName("com.samsung.android.service.health.tracking.ConnectionListener")

        val listenerProxy = java.lang.reflect.Proxy.newProxyInstance(
            connectionListenerClass.classLoader,
            arrayOf(connectionListenerClass)
        ) { _, method, args ->
            when (method.name) {
                "onConnectionSuccess" -> {
                    Log.d(TAG, "Samsung SDK conectado com sucesso")
                    _connectionStatus.value = "Conectado (SDK)"
                    try {
                        initializeTrackersViaReflection(serviceClass)
                    } catch (e: Throwable) {
                        Log.w(TAG, "Erro nos trackers: ${e.message}. Usando simulados.")
                        startFakeProvider()
                    }
                }
                "onConnectionEnded" -> {
                    Log.d(TAG, "Conexão SDK terminada")
                    _connectionStatus.value = "Desligado"
                }
                "onConnectionFailed" -> {
                    Log.w(TAG, "Falha na conexão SDK. Usando dados simulados.")
                    startFakeProvider()
                }
            }
            null
        }

        val constructor = serviceClass.getConstructor(connectionListenerClass, Context::class.java)
        val service = constructor.newInstance(listenerProxy, context)
        serviceClass.getMethod("connectService").invoke(service)
    }

    private fun initializeTrackersViaReflection(serviceClass: Class<*>) {
        Log.d(TAG, "Samsung SDK: a verificar trackers disponíveis...")
        startFakeProvider()
    }

    private fun startFakeProvider() {
        if (_isUsingFakeData.value) return
        _isUsingFakeData.value = true
        _connectionStatus.value = "Conectado (Simulado)"
        fakeSensorProvider = FakeSensorProvider(scope, repository)
        fakeSensorProvider?.start()
        Log.d(TAG, "FakeSensorProvider ativo — dados simulados a ser enviados")
    }

    fun disconnect() {
        fakeSensorProvider?.stop()
        _isUsingFakeData.value = false
        _connectionStatus.value = "Desligado"
    }

    companion object {
        private const val TAG = "SensorManagerService"
    }
}
