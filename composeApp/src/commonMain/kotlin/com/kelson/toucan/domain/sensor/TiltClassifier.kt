package com.kelson.toucan.domain.sensor

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.sqrt

/**
 * Platform-independent tilt detection for Act Tou (phone held to the forehead, screen facing
 * the group).
 *
 * The game only cares about one gesture: rotating the phone about its horizontal axis so the
 * screen faces the floor ("correct") or the ceiling ("skip"). It does not matter which way the
 * phone is rotated in landscape, so the math works purely from the gravity vector:
 *
 * ```
 * pitch = atan2(z, sqrt(x² + y²))        // z = axis pointing out of the screen
 *   upright (screen facing the group)  ->   0°
 *   screen facing the floor            -> -90°
 *   screen facing the ceiling          -> +90°
 * ```
 *
 * `x`/`y`/`z` are raw Android accelerometer values (m/s², z out of the screen). Because the
 * result only uses `z` and the magnitude of the in-plane components, it is independent of the
 * display rotation (ROTATION_90 vs ROTATION_270), so no rotation remapping is needed.
 *
 * Thresholds mirror the iOS implementation, which fires when the screen is within ~20° of
 * flat (roll within 0.35 rad of face-up / face-down).
 */
object TiltClassifier {

    /** How close to fully flat (screen up/down) the phone must be to register, in degrees. */
    const val FLAT_TOLERANCE_DEGREES = 20.0

    /** Extra degrees of slack before a registered tilt returns to neutral (prevents flicker). */
    const val HYSTERESIS_DEGREES = 10.0

    private const val ENTER_PITCH_DEGREES = 90.0 - FLAT_TOLERANCE_DEGREES
    private const val EXIT_PITCH_DEGREES = ENTER_PITCH_DEGREES - HYSTERESIS_DEGREES

    /** Pitch in degrees: -90 = screen facing down, 0 = upright, +90 = screen facing up. */
    fun pitchDegrees(x: Float, y: Float, z: Float): Double {
        val inPlane = sqrt((x * x + y * y).toDouble())
        return atan2(z.toDouble(), inPlane) * 180.0 / PI
    }

    /**
     * Returns the next [TiltDirection] given the previous one and the current pitch.
     *
     * Transitions only pass through [TiltDirection.NEUTRAL]: a direction is reported once when
     * entered and not again until the phone has come back toward upright.
     */
    fun next(current: TiltDirection, pitchDegrees: Double): TiltDirection = when (current) {
        TiltDirection.NEUTRAL -> when {
            pitchDegrees <= -ENTER_PITCH_DEGREES -> TiltDirection.TILTED_DOWN
            pitchDegrees >= ENTER_PITCH_DEGREES -> TiltDirection.TILTED_UP
            else -> TiltDirection.NEUTRAL
        }
        TiltDirection.TILTED_DOWN ->
            if (pitchDegrees > -EXIT_PITCH_DEGREES) TiltDirection.NEUTRAL else TiltDirection.TILTED_DOWN
        TiltDirection.TILTED_UP ->
            if (pitchDegrees < EXIT_PITCH_DEGREES) TiltDirection.NEUTRAL else TiltDirection.TILTED_UP
    }
}
