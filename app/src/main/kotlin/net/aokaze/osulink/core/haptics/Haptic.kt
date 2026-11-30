/*
 * MIT License
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.core.haptics

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

object Haptic {

    data class Spec(
        val durationMs: Long,
        val amplitude: Int,
    )

    val Tap = Spec(durationMs = 18L, amplitude = 90)
    val LongPress = Spec(durationMs = 35L, amplitude = 180)
    val Selection = Spec(durationMs = 12L, amplitude = 60)

    fun perform(
        context: Context,
        spec: Spec = LongPress,
    ) {
        runCatching {
            val appContext = context.applicationContext
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)
                    ?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return

            if (!vibrator.hasVibrator()) return

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

                val effect = if (vibrator.hasAmplitudeControl()) {
                    VibrationEffect.createOneShot(
                        spec.durationMs,
                        spec.amplitude.coerceIn(1, 255),
                    )
                } else {
                    VibrationEffect.createOneShot(
                        spec.durationMs,
                        VibrationEffect.DEFAULT_AMPLITUDE,
                    )
                }
                vibrator.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(spec.durationMs)
            }
        }
    }
}
