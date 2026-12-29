package com.seon.camera.camera

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.atan2
import kotlin.math.sqrt

/**
 * Computes a smoothed roll angle (degrees from horizon, 0 = perfectly level)
 * for the electronic viewfinder spirit level.
 */
class OrientationSensor(
    context: Context,
    private val onRollAngleChanged: (Float) -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private var smoothedRoll = 0f
    private var active = false

    fun start() {
        if (active || accelerometer == null) return
        active = true
        sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI)
    }

    fun stop() {
        if (!active) return
        active = false
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_ACCELEROMETER) return
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]
        val mag = sqrt((x * x + y * y + z * z).toDouble()).toFloat()
        if (mag < 2f || (kotlin.math.abs(z) / mag) > 0.92f) {
            // Phone is nearly flat facing up/down; suppress jitter
            return
        }
        val rawAngle = Math.toDegrees(atan2(x.toDouble(), y.toDouble())).toFloat()
        // Normalize relative to nearest 90° portrait/landscape axis
        val normalized = when {
            rawAngle in -45f..45f -> rawAngle
            rawAngle in 45f..135f -> rawAngle - 90f
            rawAngle in -135f..-45f -> rawAngle + 90f
            rawAngle > 135f -> rawAngle - 180f
            else -> rawAngle + 180f
        }
        smoothedRoll = smoothedRoll * 0.82f + normalized * 0.18f
        onRollAngleChanged(smoothedRoll)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
