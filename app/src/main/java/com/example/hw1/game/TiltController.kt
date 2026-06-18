package com.example.hw1.game

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.abs

/**
 * Translates accelerometer readings into discrete steering events plus a continuous
 * pitch signal. Roll (X axis) steers left/right with a debounce so a single tilt moves
 * one lane; pitch (Y axis) is forwarded raw for the speed-control bonus.
 */
class TiltController(
    context: Context,
    private val listener: Listener
) : SensorEventListener {

    interface Listener {
        fun onTiltLeft()
        fun onTiltRight()
        fun onPitch(pitch: Float)
    }

    private val sensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private var steerHandled = false

    val isSupported: Boolean
        get() = accelerometer != null

    fun start() {
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_ACCELEROMETER) return
        handleSteering(event.values[AXIS_X])
        listener.onPitch(event.values[AXIS_Y])
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    // A right-side-down tilt makes X negative, a left-side-down tilt makes it positive.
    private fun handleSteering(x: Float) {
        when {
            !steerHandled && x <= -TILT_MOVE_THRESHOLD -> {
                steerHandled = true
                listener.onTiltRight()
            }
            !steerHandled && x >= TILT_MOVE_THRESHOLD -> {
                steerHandled = true
                listener.onTiltLeft()
            }
            abs(x) < TILT_RESET_THRESHOLD -> steerHandled = false
        }
    }

    companion object {
        private const val AXIS_X = 0
        private const val AXIS_Y = 1
        private const val TILT_MOVE_THRESHOLD = 3.0f
        private const val TILT_RESET_THRESHOLD = 1.5f
    }
}
