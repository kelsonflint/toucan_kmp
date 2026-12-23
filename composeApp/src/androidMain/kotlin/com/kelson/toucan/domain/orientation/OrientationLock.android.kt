package com.kelson.toucan.domain.orientation

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

class AndroidOrientationLock(private val activity: Activity?) : OrientationLock {

    override fun lockLandscape() {
        try {
            activity?.let {
                if (!it.isFinishing && !it.isDestroyed) {
                    // Either landscape direction is fine: TiltClassifier is independent of
                    // display rotation, so players can hold the phone either way round.
                    it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                }
            }
        } catch (e: Exception) {
            // Ignore orientation lock errors to prevent crashes
        }
    }

    override fun unlock() {
        try {
            activity?.let {
                if (!it.isFinishing && !it.isDestroyed) {
                    // Explicitly force back to portrait orientation (matches iOS behavior)
                    it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                }
            }
        } catch (e: Exception) {
            // Ignore orientation unlock errors to prevent crashes
        }
    }
}

private fun Context.findActivity(): Activity? {
    var context = this
    while (context is ContextWrapper) {
        if (context is Activity) return context
        context = context.baseContext
    }
    return null
}

@Composable
actual fun rememberOrientationLock(): OrientationLock {
    val context = LocalContext.current
    return remember { AndroidOrientationLock(context.findActivity()) }
}
