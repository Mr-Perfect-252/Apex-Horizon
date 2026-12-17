package com.ventures.apexhorizon3k.audio

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class RacingAudioHaptics(context: Context) {

    private val toneGen: ToneGenerator? = runCatching {
        ToneGenerator(AudioManager.STREAM_MUSIC, 60)
    }.getOrNull()

    private val vibrator: Vibrator? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }.getOrNull()

    var soundEnabled: Boolean = true

    fun playNearMissChime() {
        if (soundEnabled) toneGen?.startTone(ToneGenerator.TONE_PROP_BEEP2, 90)
        vibrate(25L, 120)
    }

    fun playSwapChime() {
        if (soundEnabled) toneGen?.startTone(ToneGenerator.TONE_PROP_ACK, 70)
        vibrate(18L, 80)
    }

    fun playImpact() {
        if (soundEnabled) toneGen?.startTone(ToneGenerator.TONE_PROP_NACK, 130)
        vibrate(60L, 210)
    }

    private fun vibrate(ms: Long, amp: Int) {
        val v = vibrator ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(ms, amp.coerceIn(1, 255)))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(ms)
            }
        }
    }

    fun release() {
        runCatching { toneGen?.release() }
    }
}
