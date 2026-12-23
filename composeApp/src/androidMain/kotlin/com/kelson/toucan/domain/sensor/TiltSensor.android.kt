package com.kelson.toucan.domain.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Accelerometer-based tilt sensor for Act Tou.
 *
 * Holds only the application context (never an Activity), so it cannot leak or touch a
 * destroyed Activity when the screen is recreated. Direction logic lives in [TiltClassifier]
 * and is shared with unit tests.
 */
class AndroidTiltSensor(context: Context) : TiltSensor, SensorEventListener {

    private val sensorManager =
        context.applicationContext.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private val _tiltDirection = MutableStateFlow(TiltDirection.NEUTRAL)
    override val tiltDirection: Flow<TiltDirection> = _tiltDirection

    private var isStarted = false

    // Low-pass filtered gravity estimate; NaN until the first sample after start().
    private var fx = Float.NaN
    private var fy = Float.NaN
    private var fz = Float.NaN

    /** True when the device has an accelerometer at all. */
    val isAvailable: Boolean get() = accelerometer != null

    override fun start() {
        if (isStarted) return
        val manager = sensorManager ?: return
        val sensor = accelerometer ?: return

        resetFilter()
        _tiltDirection.value = TiltDirection.NEUTRAL

        isStarted = try {
            manager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_GAME)
        } catch (e: RuntimeException) {
            // e.g. SecurityException when sensor rate limits apply; fail soft (no tilt input).
            false
        }
    }

    override fun stop() {
        if (!isStarted) return
        sensorManager?.unregisterListener(this)
        isStarted = false
        _tiltDirection.value = TiltDirection.NEUTRAL
    }

    override fun onSensorChanged(event: SensorEvent?) {
        val values = event?.values ?: return
        if (values.size < 3) return
        val x = values[0]
        val y = values[1]
        val z = values[2]
        if (!x.isFinite() || !y.isFinite() || !z.isFinite()) return

        // Smooth out hand shake so only a deliberate rotation counts.
        if (fx.isNaN()) {
            fx = x; fy = y; fz = z
        } else {
            fx += ALPHA * (x - fx)
            fy += ALPHA * (y - fy)
            fz += ALPHA * (z - fz)
        }

        val pitch = TiltClassifier.pitchDegrees(fx, fy, fz)
        val next = TiltClassifier.next(_tiltDirection.value, pitch)
        if (next != _tiltDirection.value) {
            _tiltDirection.value = next
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun resetFilter() {
        fx = Float.NaN
        fy = Float.NaN
        fz = Float.NaN
    }

    private companion object {
        /** Smoothing factor at SENSOR_DELAY_GAME (~50 Hz): higher = more responsive. */
        const val ALPHA = 0.3f
    }
}

@Composable
actual fun rememberTiltSensor(): TiltSensor {
    val context = LocalContext.current.applicationContext
    val sensor = remember { AndroidTiltSensor(context) }
    // Safety net: never leave a listener registered if the composable leaves composition.
    DisposableEffect(sensor) {
        onDispose { sensor.stop() }
    }
    return sensor
}
