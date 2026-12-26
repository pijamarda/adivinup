# Audio and Haptics Specification

## Purpose
Provide immediate, eyes-free audio and vibration cues so the player holding the phone on their forehead knows when the round starts, when a tilt registers as Correct or Pass, and when time is almost up.

## Requirements

### Requirement: Distinct Gameplay Cues
The application SHALL emit distinct audio tones and vibration patterns for countdown ticks (`3`, `2`, `1`), round start, correct guess (double haptic pulse + confirmation chime), pass (single pulse + lower tone), final 5-second warning ticks, and round-over alert.

#### Scenario: Guessing a word correctly with sound and haptics enabled
- **WHEN** a word is marked `CORRECT` while sound effects and haptics are both enabled
- **THEN** the feedback controller plays the confirmation chime and triggers a double-pulse vibration

#### Scenario: Final 5 seconds of a round
- **WHEN** the active round timer ticks down through seconds 5 to 1
- **THEN** the feedback controller emits a brief warning tick cue each second

### Requirement: Respecting User Toggles and Hardware Availability
The feedback controller SHALL independently honor the Sound Effects and Vibration/Haptics settings and SHALL fail silently without crashing on emulators or devices lacking audio or vibrator hardware.

#### Scenario: Playing with sound muted and haptics enabled
- **WHEN** Sound Effects is disabled and Vibration/Haptics is enabled
- **THEN** no audio tones are played while haptic feedback continues to fire normally
