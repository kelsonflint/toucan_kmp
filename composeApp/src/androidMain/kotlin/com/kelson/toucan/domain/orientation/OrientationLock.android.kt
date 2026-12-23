package com.kelson.toucan.domain.orientation

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

class AndroidOrientationLock(private val activity: Activity?) : OrientationLock {

    override fun lockLandscape() = request(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE, "landscape")

    override fun unlock() {
        // Explicitly force back to portrait orientation (matches iOS behavior)
        request(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT, "portrait")
    }

    private fun request(orientation: Int, label: String) {
        val host = activity
        if (host == null) {
            Log.w(TAG, "No Activity found; cannot lock $label")
            return
        }
        try {
            if (host.isFinishing || host.isDestroyed) return
            if (host.requestedOrientation != orientation) {
                host.requestedOrientation = orientation
            }
        } catch (e: Exception) {
            // Never crash for an orientation request, but do leave a trace for `adb logcat`.
            Log.w(TAG, "Failed to lock $label", e)
        }
    }

    private companion object {
        const val TAG = "OrientationLock"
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
