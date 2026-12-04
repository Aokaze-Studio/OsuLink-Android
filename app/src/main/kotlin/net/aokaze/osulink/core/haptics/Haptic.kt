/*
 * GNU Affero General Public License v3.0
 * Copyright (c) 2026 Zhyllan Fyllah (Jirankun) - Aokaze Studio
 */

package net.aokaze.osulink.core.haptics

import android.content.Context
import android.media.AudioAttributes
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

object Haptic {

    data class Spec(
        val durationMs: Long,
        val amplitude: Int,
    )

    val Tap = Spec(durationMs = 24L, amplitude = 200)
    val LongPress = Spec(durationMs = 40L, amplitude = 255)
    val Selection = Spec(durationMs = 20L, amplitude = 160)

    private val attributes: AudioAttributes by lazy {
        AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
    }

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
                val duration = spec.durationMs.coerceAtLeast(20L)
                val amplitude = if (vibrator.hasAmplitudeControl()) {
                    spec.amplitude.coerceIn(1, 255)
                } else {
                    VibrationEffect.DEFAULT_AMPLITUDE
                }
                vibrator.vibrate(VibrationEffect.createOneShot(duration, amplitude), attributes)
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(spec.durationMs.coerceAtLeast(20L))
            }
        }
    }
}
