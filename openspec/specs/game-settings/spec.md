# Game Settings Specification

## Purpose
Allow players to customize round duration, language, feedback, and control preferences and persist those choices locally across app launches.

## Requirements

### Requirement: Configurable Round Duration
The application SHALL default to a 60-second round duration and allow the player to select from preset durations (`30s`, `45s`, `60s`, `90s`, `120s`) via the Game Settings sheet.

#### Scenario: Changing round duration
- **WHEN** the user selects `90s` in the Game Settings sheet and starts a round
- **THEN** the round timer initializes to 90 seconds and displays `90s` on the Home screen summary bar

### Requirement: Instant Bilingual Language Switching
The application SHALL allow switching between English (`EN`) and Spanish (`ES`) from either the Home header pill or the Game Settings sheet without restarting the app.

#### Scenario: Toggling language from Home screen
- **WHEN** the user taps the `ES` option in the language pill
- **THEN** all UI labels, settings text, gameplay banners, and active deck words immediately switch to Spanish

### Requirement: Local Preferences Persistence
The application SHALL persist round duration, selected language, sound effects toggle, vibration/haptics toggle, on-screen controls toggle, and invert-tilt toggle in local `SharedPreferences`.

#### Scenario: Relaunching the application after changing settings
- **WHEN** the user modifies settings, closes the app, and launches it again
- **THEN** all previously configured settings are restored automatically
