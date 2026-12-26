package com.adivinup.app.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.abs

enum class TiltAction {
  CORRECT,
  PASS,
}

/**
 * Pure state machine for forehead tilt detection based on Android's gravity Z-axis.
 *
 * When the phone is upright against the player's forehead (screen facing outward):
 * - z ≈ 0 m/s² (normalized ≈ 0.0)
 * - Tilting the screen DOWN toward the floor makes z negative (zNorm <= -triggerThreshold) -> CORRECT
 * - Tilting the screen UP toward the ceiling makes z positive (zNorm >= +triggerThreshold) -> PASS
 *
 * This works identically in both normal landscape and reverse landscape.
 */
class TiltStateMachine(
  private val triggerThreshold: Float = 0.56f,
  private val neutralThreshold: Float = 0.28f,
  private val initialArmThreshold: Float = 0.45f,
  private val cooldownMs: Long = 750L,
) {
  private var armed = false
  private var awaitingNeutralReturn = false
  private var lastTriggerTimeMs = Long.MIN_VALUE

  fun reset() {
    armed = false
    awaitingNeutralReturn = false
    lastTriggerTimeMs = Long.MIN_VALUE
  }

  fun onGravityZ(zMetersPerSec2: Float, timestampMs: Long, invertTilt: Boolean = false): TiltAction? {
    val zNorm = (zMetersPerSec2 / GRAVITY_EARTH).coerceIn(-1f, 1f)

    // Wait until phone is brought roughly upright once before arming triggers.
    if (!armed) {
      if (abs(zNorm) <= initialArmThreshold) {
        armed = true
      }
      return null
    }

    if (awaitingNeutralReturn) {
      if (abs(zNorm) <= neutralThreshold) {
        awaitingNeutralReturn = false
      }
      return null
    }

    if (lastTriggerTimeMs != Long.MIN_VALUE && timestampMs - lastTriggerTimeMs < cooldownMs) {
      return null
    }

    val rawAction = when {
      zNorm <= -triggerThreshold -> TiltAction.CORRECT
      zNorm >= triggerThreshold -> TiltAction.PASS
      else -> null
    } ?: return null

    awaitingNeutralReturn = true
    lastTriggerTimeMs = timestampMs

    return if (!invertTilt) {
      rawAction
    } else {
      if (rawAction == TiltAction.CORRECT) TiltAction.PASS else TiltAction.CORRECT
    }
  }

  companion object {
    const val GRAVITY_EARTH = 9.80665f
  }
}

class ForeheadTiltSensor(
  context: Context,
  private val invertTiltProvider: () -> Boolean,
  private val onTiltAction: (TiltAction) -> Unit,
) : SensorEventListener {
  private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
  private val gravitySensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_GRAVITY)
  private val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
  private val stateMachine = TiltStateMachine()

  private var usingGravitySensor = false
  private var filteredAccelZ = 0f
  private var hasAccelSample = false

  fun start() {
    stateMachine.reset()
    hasAccelSample = false
    filteredAccelZ = 0f

    val sensor = gravitySensor ?: accelerometer ?: return
    usingGravitySensor = (sensor.type == Sensor.TYPE_GRAVITY)
    sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_GAME)
  }

  fun stop() {
    sensorManager.unregisterListener(this)
  }

  fun resetState() {
    stateMachine.reset()
  }

  override fun onSensorChanged(event: SensorEvent) {
    val zValue = if (usingGravitySensor) {
      event.values[2]
    } else {
      val rawZ = event.values[2]
      filteredAccelZ = if (!hasAccelSample) {
        hasAccelSample = true
        rawZ
      } else {
        ALPHA * filteredAccelZ + (1f - ALPHA) * rawZ
      }
      filteredAccelZ
    }

    val nowMs = System.currentTimeMillis()
    val action = stateMachine.onGravityZ(
      zMetersPerSec2 = zValue,
      timestampMs = nowMs,
      invertTilt = invertTiltProvider(),
    )
    if (action != null) {
      onTiltAction(action)
    }
  }

  override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

  private companion object {
    const val ALPHA = 0.8f
  }
}
