package com.adivinup.app.sensor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TiltStateMachineTest {

  @Test
  fun requiresInitialUprightArmingBeforeTriggering() {
    val sm = TiltStateMachine()
    // Phone starts tilted flat down (e.g. still being lifted to forehead) -> must NOT trigger
    assertNull(sm.onGravityZ(zMetersPerSec2 = -9.5f, timestampMs = 100L))
    // Phone reaches upright forehead orientation -> arms without triggering
    assertNull(sm.onGravityZ(zMetersPerSec2 = 0.2f, timestampMs = 200L))
    // Now tilting down triggers CORRECT
    assertEquals(TiltAction.CORRECT, sm.onGravityZ(zMetersPerSec2 = -6.5f, timestampMs = 300L))
  }

  @Test
  fun tiltDownIsCorrectAndTiltUpIsPassWithNeutralHysteresis() {
    val sm = TiltStateMachine()
    // Arm upright
    assertNull(sm.onGravityZ(0f, 1000L))

    // Tilt down -> CORRECT
    assertEquals(TiltAction.CORRECT, sm.onGravityZ(-7.0f, 1100L))
    // Staying tilted down does NOT double-trigger even after cooldown
    assertNull(sm.onGravityZ(-7.2f, 2500L))

    // Return to upright neutral
    assertNull(sm.onGravityZ(0.1f, 2600L))

    // Tilt up -> PASS
    assertEquals(TiltAction.PASS, sm.onGravityZ(7.0f, 2700L))
  }

  @Test
  fun cooldownPreventsImmediateRetriggerAfterReturningToNeutral() {
    val sm = TiltStateMachine(cooldownMs = 750L)
    assertNull(sm.onGravityZ(0f, 1000L))
    assertEquals(TiltAction.CORRECT, sm.onGravityZ(-7.0f, 1100L))
    // Quickly return to neutral and tilt again within 750ms
    assertNull(sm.onGravityZ(0f, 1300L))
    assertNull(sm.onGravityZ(7.0f, 1500L))
    // After cooldown expires -> triggers PASS
    assertEquals(TiltAction.PASS, sm.onGravityZ(7.0f, 1900L))
  }

  @Test
  fun invertTiltSwapsCorrectAndPass() {
    val sm = TiltStateMachine()
    assertNull(sm.onGravityZ(0f, 1000L, invertTilt = true))
    assertEquals(TiltAction.PASS, sm.onGravityZ(-7.0f, 1100L, invertTilt = true))
    assertNull(sm.onGravityZ(0f, 2000L, invertTilt = true))
    assertEquals(TiltAction.CORRECT, sm.onGravityZ(7.0f, 2100L, invertTilt = true))
  }
}
