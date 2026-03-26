package com.kelson.toucan.domain.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.view.Display
import android.view.Surface
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.math.atan2
import kotlin.math.sqrt

class AndroidTiltSensor(private val context: Context) : TiltSensor, SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private val _tiltDirection = MutableStateFlow(TiltDirection.NEUTRAL)
    override val tiltDirection: Flow<TiltDirection> = _tiltDirection

    private var lastDirection = TiltDirection.NEUTRAL
    private var isStarted = false
    private var lastUpdateTime = 0L

    companion object {
        // Match iOS update interval (30Hz = 33ms)
        private const val UPDATE_INTERVAL_MS = 33L
        // Threshold in degrees (~20 degrees to match iOS 0.35 radians)
        private const val TILT_THRESHOLD_DEGREES = 20.0
    }

    override fun start() {
        if (isStarted) return
        accelerometer?.let {
            sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
            isStarted = true
        }
        lastDirection = TiltDirection.NEUTRAL
        lastUpdateTime = 0L
        _tiltDirection.value = TiltDirection.NEUTRAL
    }

    override fun stop() {
        if (!isStarted) return
        sensorManager?.unregisterListener(this)
        isStarted = false
        _tiltDirection.value = TiltDirection.NEUTRAL
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return
        if (event.values.size < 3) return

        // Throttle updates to match iOS (30Hz)
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastUpdateTime < UPDATE_INTERVAL_MS) return
        lastUpdateTime = currentTime

        try {
            // Get raw accelerometer values (always in device's natural orientation)
            var x = event.values[0]
            var y = event.values[1]
            val z = event.values[2]

            // Validate values
            if (!x.isFinite() || !y.isFinite() || !z.isFinite()) return

            // Remap coordinates based on screen rotation
            // We lock to REVERSE_LANDSCAPE (home button on left when in landscape)
            val rotation = getDisplayRotation()
            val (screenX, screenY) = when (rotation) {
                Surface.ROTATION_90 -> {
                    // Landscape with home button on right: rotate 90° CCW
                    Pair(-y, x)
                }
                Surface.ROTATION_270 -> {
                    // Landscape with home button on left (REVERSE_LANDSCAPE): rotate 90° CW
                    Pair(y, -x)
                }
                Surface.ROTATION_180 -> {
                    // Upside down portrait: rotate 180°
                    Pair(-x, -y)
                }
                else -> {
                    // Portrait (natural): no rotation
                    Pair(x, y)
                }
            }

            // In landscape orientation on forehead:
            // - screenY represents tilt forward/backward
            // - Tilting top edge down (correct) = screenY becomes more negative
            // - Tilting top edge up (skip) = screenY becomes more positive

            // Calculate tilt angle using screenY
            val tiltAngle = atan2(screenY.toDouble(), sqrt((screenX * screenX + z * z).toDouble()))
            val tiltDegrees = Math.toDegrees(tiltAngle)

            val newDirection = when {
                tiltDegrees < -TILT_THRESHOLD_DEGREES -> TiltDirection.TILTED_DOWN  // top tilts toward ground
                tiltDegrees > TILT_THRESHOLD_DEGREES -> TiltDirection.TILTED_UP     // top tilts toward sky
                else -> TiltDirection.NEUTRAL
            }

            // Match iOS behavior: only transition through NEUTRAL
            if (newDirection != lastDirection) {
                if (lastDirection == TiltDirection.NEUTRAL || newDirection == TiltDirection.NEUTRAL) {
                    lastDirection = newDirection
                    _tiltDirection.value = newDirection
                }
            }
        } catch (e: Exception) {
            // Ignore sensor errors to prevent crashes
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Not needed
    }

    @Suppress("DEPRECATION")
    private fun getDisplayRotation(): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            context.display?.rotation ?: Surface.ROTATION_0
        } else {
            val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
            windowManager?.defaultDisplay?.rotation ?: Surface.ROTATION_0
        }
    }
}

@Composable
actual fun rememberTiltSensor(): TiltSensor {
    val context = LocalContext.current
    return remember { AndroidTiltSensor(context) }
}
