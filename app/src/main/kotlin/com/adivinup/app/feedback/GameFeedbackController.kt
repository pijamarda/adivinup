package com.adivinup.app.feedback

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class GameFeedbackController(context: Context) {
  private val appContext = context.applicationContext
  private var toneGenerator: ToneGenerator? = try {
    ToneGenerator(AudioManager.STREAM_MUSIC, 85)
  } catch (_: Throwable) {
    null
  }

  private val vibrator: Vibrator? = try {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      val vm = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
      vm?.defaultVibrator
    } else {
      @Suppress("DEPRECATION")
      appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }
  } catch (_: Throwable) {
    null
  }

  fun playCountdownTick(soundEnabled: Boolean, hapticsEnabled: Boolean) {
    if (soundEnabled) playTone(ToneGenerator.TONE_PROP_BEEP, 90)
    if (hapticsEnabled) vibrate(VibrationEffect.createOneShot(35, 110))
  }

  fun playRoundStart(soundEnabled: Boolean, hapticsEnabled: Boolean) {
    if (soundEnabled) playTone(ToneGenerator.TONE_PROP_ACK, 200)
    if (hapticsEnabled) vibrate(VibrationEffect.createOneShot(80, 180))
  }

  fun playCorrect(soundEnabled: Boolean, hapticsEnabled: Boolean) {
    if (soundEnabled) playTone(ToneGenerator.TONE_PROP_ACK, 180)
    if (hapticsEnabled) {
      vibrate(VibrationEffect.createWaveform(longArrayOf(0, 45, 45, 70), intArrayOf(0, 180, 0, 230), -1))
    }
  }

  fun playPass(soundEnabled: Boolean, hapticsEnabled: Boolean) {
    if (soundEnabled) playTone(ToneGenerator.TONE_PROP_NACK, 160)
    if (hapticsEnabled) vibrate(VibrationEffect.createOneShot(90, 140))
  }

  fun playTimeWarningTick(soundEnabled: Boolean, hapticsEnabled: Boolean) {
    if (soundEnabled) playTone(ToneGenerator.TONE_CDMA_PIP, 70)
    if (hapticsEnabled) vibrate(VibrationEffect.createOneShot(25, 90))
  }

  fun playRoundOver(soundEnabled: Boolean, hapticsEnabled: Boolean) {
    if (soundEnabled) playTone(ToneGenerator.TONE_CDMA_ABBR_ALERT, 400)
    if (hapticsEnabled) {
      vibrate(VibrationEffect.createWaveform(longArrayOf(0, 120, 70, 220), intArrayOf(0, 200, 0, 255), -1))
    }
  }

  fun release() {
    try {
      toneGenerator?.release()
    } catch (_: Throwable) {
      // Ignore release errors
    }
    toneGenerator = null
  }

  private fun playTone(toneType: Int, durationMs: Int) {
    try {
      toneGenerator?.startTone(toneType, durationMs)
    } catch (_: Throwable) {
      // Ignore audio errors on headless/emulator devices
    }
  }

  private fun vibrate(effect: VibrationEffect) {
    try {
      if (vibrator?.hasVibrator() == true) {
        vibrator.vibrate(effect)
      }
    } catch (_: Throwable) {
      // Ignore haptics errors
    }
  }
}
