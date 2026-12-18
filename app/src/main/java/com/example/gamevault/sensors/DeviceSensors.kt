package com.example.gamevault.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.math.sqrt

@Composable
fun DeviceSensors(
    shakeEnabled: Boolean,
    adaptiveLightingEnabled: Boolean,
    onShake: () -> Unit,
    onLightChanged: (Float) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val currentOnShake by rememberUpdatedState(onShake)
    val currentOnLightChanged by rememberUpdatedState(
        onLightChanged
    )

    val sensorManager = remember {
        context.getSystemService(
            Context.SENSOR_SERVICE
        ) as SensorManager
    }

    DisposableEffect(
        lifecycleOwner,
        shakeEnabled,
        adaptiveLightingEnabled
    ) {
        val accelerometer = sensorManager.getDefaultSensor(
            Sensor.TYPE_ACCELEROMETER
        )

        val lightSensor = sensorManager.getDefaultSensor(
            Sensor.TYPE_LIGHT
        )

        var lastShakeTime = SystemClock.elapsedRealtime()

        val listener = object : SensorEventListener {

            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {

                    Sensor.TYPE_ACCELEROMETER -> {
                        if (shakeEnabled) {
                            val x = event.values[0]
                            val y = event.values[1]
                            val z = event.values[2]

                            val acceleration = sqrt(
                                x * x + y * y + z * z
                            ) / SensorManager.GRAVITY_EARTH

                            val now = SystemClock.elapsedRealtime()

                            if (
                                acceleration > 2.7f &&
                                now - lastShakeTime > 2000L
                            ) {
                                lastShakeTime = now
                                currentOnShake()
                            }
                        }
                    }

                    Sensor.TYPE_LIGHT -> {
                        if (adaptiveLightingEnabled) {
                            currentOnLightChanged(
                                event.values[0]
                            )
                        }
                    }
                }
            }

            override fun onAccuracyChanged(
                sensor: Sensor?,
                accuracy: Int
            ) {
                // No additional accuracy handling required.
            }
        }

        fun registerSensors() {
            if (shakeEnabled && accelerometer != null) {
                sensorManager.registerListener(
                    listener,
                    accelerometer,
                    SensorManager.SENSOR_DELAY_UI
                )
            }

            if (
                adaptiveLightingEnabled &&
                lightSensor != null
            ) {
                sensorManager.registerListener(
                    listener,
                    lightSensor,
                    SensorManager.SENSOR_DELAY_NORMAL
                )
            }
        }

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    registerSensors()
                }

                Lifecycle.Event.ON_PAUSE -> {
                    sensorManager.unregisterListener(listener)
                }

                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            sensorManager.unregisterListener(listener)
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
}
