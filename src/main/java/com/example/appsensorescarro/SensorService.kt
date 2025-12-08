package com.example.appsensorescarro

import android.app.Service
import android.car.Car
import android.car.VehiclePropertyIds
import android.car.hardware.CarPropertyValue
import android.car.hardware.property.CarPropertyManager
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class SensorService : Service() {

    // VARIÁVEIS GLOBAIS (ESTÁTICAS) PARA ACESSO FÁCIL
    companion object {
        // Velocidade
        private val _velocidadeKmh = MutableStateFlow(0f)
        val velocidadeKmh = _velocidadeKmh.asStateFlow()

        // Temperatura Ambiente (Externa)
        private val _tempAmbiente = MutableStateFlow(0f)
        val tempAmbiente = _tempAmbiente.asStateFlow()
    }

    private var car: Car? = null
    private var carPropertyManager: CarPropertyManager? = null

    // Callback que recebe os eventos do carro
    private val carCallback = object : CarPropertyManager.CarPropertyEventCallback {
        override fun onChangeEvent(value: CarPropertyValue<*>) {
            when (value.propertyId) {

                VehiclePropertyIds.PERF_VEHICLE_SPEED -> {
                    val ms = value.value as Float
                    _velocidadeKmh.value = ms * 3.6f // Converte m/s para km/h
                }

                VehiclePropertyIds.ENV_OUTSIDE_TEMPERATURE -> {
                    val temp = value.value as Float
                    _tempAmbiente.value = temp
                    Log.d("SensorService", "Temp Ambiente recebida: $temp")
                }
            }
        }

        override fun onErrorEvent(propId: Int, zone: Int) {
            Log.e("SensorService", "Erro ao ler propriedade ID: $propId")
        }
    }

    override fun onCreate() {
        super.onCreate()
        Log.d("SensorService", "Serviço Iniciado")
        conectarAoCarro()
    }

    private fun conectarAoCarro() {
        car = Car.createCar(this, null, Car.CAR_WAIT_TIMEOUT_WAIT_FOREVER) { car, ready ->
            if (ready) {
                carPropertyManager = car.getCarManager(Car.PROPERTY_SERVICE) as CarPropertyManager
                registrarSensores()
            }
        }
    }

    private fun registrarSensores() {
        // Registra Velocidade
        carPropertyManager?.registerCallback(
            carCallback,
            VehiclePropertyIds.PERF_VEHICLE_SPEED,
            CarPropertyManager.SENSOR_RATE_NORMAL
        )

        // Registra Temp Ambiente
        carPropertyManager?.registerCallback(
            carCallback,
            VehiclePropertyIds.ENV_OUTSIDE_TEMPERATURE,
            CarPropertyManager.SENSOR_RATE_NORMAL
        )
        Log.d("SensorService", "Sensores registrados com sucesso.")
    }

    override fun onDestroy() {
        super.onDestroy()
        carPropertyManager?.unregisterCallback(carCallback)
        car?.disconnect()
    }

    // Binder padrão
    inner class LocalBinder : Binder() {
        fun getService(): SensorService = this@SensorService
    }
    private val binder = LocalBinder()
    override fun onBind(intent: Intent): IBinder = binder
}