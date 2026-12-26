# Tilt Controls Specification

## Purpose
Detect intentional forehead tilt gestures accurately across Android hardware while preventing accidental double-triggers and supporting on-screen fallback controls.

## Requirements

### Requirement: Gravity Z-Axis Tilt Detection
The application SHALL detect forehead tilt actions using Android's gravity sensor (`TYPE_GRAVITY`), automatically falling back to a low-pass filtered accelerometer (`TYPE_ACCELEROMETER`) on devices without a dedicated gravity sensor, using the screen-normal Z-axis so behavior is identical in both normal and reverse landscape.

#### Scenario: Tilting phone downward while upright on forehead
- **WHEN** the phone is armed upright on the player's forehead and tilted downward past the trigger threshold (`zNorm <= -0.56`)
- **THEN** the detector emits a `CORRECT` action (or `PASS` if Invert Tilt is enabled)

#### Scenario: Tilting phone upward while upright on forehead
- **WHEN** the phone is armed upright on the player's forehead and tilted upward past the trigger threshold (`zNorm >= +0.56`)
- **THEN** the detector emits a `PASS` action (or `CORRECT` if Invert Tilt is enabled)

### Requirement: Upright Arming, Hysteresis, and Cooldown Guards
The tilt detector SHALL require the phone to reach an upright orientation once before arming, require returning to a neutral upright band (`|zNorm| <= 0.28`) after each trigger before allowing another trigger, and enforce a cooldown window (`750ms`) between consecutive triggers.

#### Scenario: Phone is still tilted when active play begins
- **WHEN** active play starts while the phone is still tilted flat (`|zNorm| > 0.45`)
- **THEN** the detector does not trigger any word action until the phone is first held upright

#### Scenario: Holding the phone tilted after a trigger
- **WHEN** the player triggers a tilt action and keeps the phone tilted beyond the cooldown period
- **THEN** the detector does not fire a second action until the phone returns to the neutral upright zone

### Requirement: On-Screen Tap Fallback Controls
When On-Screen Controls are enabled in settings, the Playing screen SHALL render accessible `PASS` and `CORRECT` buttons so players can test on emulators or play by tapping.

#### Scenario: Playing with on-screen controls enabled
- **WHEN** On-Screen Controls are enabled and the user taps the `CORRECT` or `PASS` button during active play
- **THEN** the current word is resolved with the corresponding outcome identically to a tilt gesture
