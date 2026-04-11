package com.kelson.toucan.ui.utils

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

// Store context for haptic feedback
private var appContext: Context? = null

fun initializeHaptics(context: Context) {
    appContext = context.applicationContext
}

actual fun performHapticFeedback(type: HapticFeedbackType) {
    val context = appContext ?: return

    val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        vibratorManager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    vibrator?.let {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val effect = when (type) {
                HapticFeedbackType.SUCCESS -> VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE)
                HapticFeedbackType.WARNING -> VibrationEffect.createOneShot(100, 128)
                HapticFeedbackType.ERROR -> VibrationEffect.createWaveform(longArrayOf(0, 50, 50, 50), -1)
                HapticFeedbackType.LIGHT -> VibrationEffect.createOneShot(20, VibrationEffect.DEFAULT_AMPLITUDE)
                HapticFeedbackType.MEDIUM -> VibrationEffect.createOneShot(40, VibrationEffect.DEFAULT_AMPLITUDE)
                HapticFeedbackType.HEAVY -> VibrationEffect.createOneShot(60, 255)
            }
            it.vibrate(effect)
        } else {
            @Suppress("DEPRECATION")
            when (type) {
                HapticFeedbackType.SUCCESS, HapticFeedbackType.LIGHT -> it.vibrate(20)
                HapticFeedbackType.MEDIUM -> it.vibrate(40)
                HapticFeedbackType.WARNING, HapticFeedbackType.HEAVY -> it.vibrate(60)
                HapticFeedbackType.ERROR -> it.vibrate(longArrayOf(0, 50, 50, 50), -1)
            }
        }
    }
}
