package com.kelson.toucan.domain.sensor

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TiltClassifierTest {

    private val g = 9.81f

    private fun classify(current: TiltDirection, x: Float, y: Float, z: Float) =
        TiltClassifier.next(current, TiltClassifier.pitchDegrees(x, y, z))

    @Test
    fun uprightLandscapeIsNeutral_bothRotations() {
        // Phone held upright against the forehead: gravity lies in the screen plane.
        // ROTATION_90: screen-up = device +x. ROTATION_270: screen-up = device -x.
        assertEquals(TiltDirection.NEUTRAL, classify(TiltDirection.NEUTRAL, g, 0f, 0f))
        assertEquals(TiltDirection.NEUTRAL, classify(TiltDirection.NEUTRAL, -g, 0f, 0f))
        // Portrait upright
        assertEquals(TiltDirection.NEUTRAL, classify(TiltDirection.NEUTRAL, 0f, g, 0f))
    }

    @Test
    fun screenFacingFloorIsTiltedDown() {
        assertEquals(TiltDirection.TILTED_DOWN, classify(TiltDirection.NEUTRAL, 0f, 0f, -g))
    }

    @Test
    fun screenFacingCeilingIsTiltedUp() {
        assertEquals(TiltDirection.TILTED_UP, classify(TiltDirection.NEUTRAL, 0f, 0f, g))
    }

    @Test
    fun halfwayTiltDoesNotTrigger() {
        // 45 degrees forward: not close enough to flat to count.
        val s = g * 0.7071f
        assertEquals(TiltDirection.NEUTRAL, classify(TiltDirection.NEUTRAL, s, 0f, -s))
        assertEquals(TiltDirection.NEUTRAL, classify(TiltDirection.NEUTRAL, s, 0f, s))
    }

    @Test
    fun triggersWithinTwentyDegreesOfFlat() {
        // 15 degrees short of fully flat, screen down
        val rad = 15.0 * kotlin.math.PI / 180.0
        val z = (-g * kotlin.math.cos(rad)).toFloat()
        val inPlane = (g * kotlin.math.sin(rad)).toFloat()
        assertEquals(TiltDirection.TILTED_DOWN, classify(TiltDirection.NEUTRAL, inPlane, 0f, z))
    }

    @Test
    fun staysTiltedUntilBackNearUpright_thenNeutral() {
        // Once tilted down, small movement back (still near flat) must not flicker to NEUTRAL.
        val nearFlat = TiltClassifier.next(TiltDirection.TILTED_DOWN, -65.0)
        assertEquals(TiltDirection.TILTED_DOWN, nearFlat)
        // Back toward upright releases it.
        assertEquals(TiltDirection.NEUTRAL, TiltClassifier.next(TiltDirection.TILTED_DOWN, -30.0))
        assertEquals(TiltDirection.NEUTRAL, TiltClassifier.next(TiltDirection.TILTED_UP, 10.0))
    }

    @Test
    fun cannotJumpDirectlyBetweenDownAndUp() {
        // From TILTED_DOWN a single sample at +80 degrees must pass through NEUTRAL first.
        assertEquals(TiltDirection.NEUTRAL, TiltClassifier.next(TiltDirection.TILTED_DOWN, 80.0))
    }

    @Test
    fun pitchIsSignedAndBounded() {
        assertTrue(TiltClassifier.pitchDegrees(0f, 0f, g) > 89.0)
        assertTrue(TiltClassifier.pitchDegrees(0f, 0f, -g) < -89.0)
        assertEquals(0.0, TiltClassifier.pitchDegrees(g, 0f, 0f), 1e-9)
    }
}
