# Round Gameplay Specification

## Purpose
Deliver the core forehead word-guessing round experience—from pre-round countdown and landscape forehead display through word resolution feedback and end-of-round score review.

## Requirements

### Requirement: Forehead Landscape Mode
During active gameplay (countdown, playing, and feedback phases), the application SHALL lock the screen to sensor landscape, keep the screen awake, and hide system bars in immersive mode, restoring the previous orientation and window flags when exiting or finishing a round.

#### Scenario: Entering a round from the Home screen
- **WHEN** the player selects a theme deck to begin a round
- **THEN** the screen locks to sensor landscape, stays awake, and enters immersive fullscreen mode

#### Scenario: Finishing or exiting a round
- **WHEN** the round finishes or the player exits the round early
- **THEN** the application releases the landscape lock, clears keep-screen-on, and restores system bars

### Requirement: Pre-Round Forehead Countdown
Before the round timer starts, the application SHALL display a 5-second countdown prompting the player to place the phone on their forehead facing outward, along with a "Start Now" control to skip directly into active play.

#### Scenario: Countdown completes naturally
- **WHEN** the 5-second pre-round countdown reaches zero
- **THEN** the round transitions automatically to the Playing phase and begins the configured round timer

#### Scenario: Player skips countdown early
- **WHEN** the player taps "Start Now" during the countdown phase
- **THEN** the countdown cancels immediately and the round enters the Playing phase

### Requirement: Active Word Display and Timer
During the Playing phase, the application SHALL display the current word in large, centered, high-contrast typography that scales down cleanly for longer words, alongside the theme badge, remaining time, and current score.

#### Scenario: Round timer approaches zero
- **WHEN** the remaining round time drops to 10 seconds or fewer, and then 5 seconds or fewer
- **THEN** the timer pill shifts to warning amber (≤10s) and urgent red (≤5s) to signal time running out

#### Scenario: Resolving a word shows feedback before advancing
- **WHEN** a word is marked as Correct or Pass during the Playing phase
- **THEN** the screen displays a full-screen green ("CORRECT!") or orange ("PASS") feedback banner with the resolved word for approximately 650ms, increments the score by 1 on Correct, and then advances to the next word

### Requirement: Round Summary and Replay
When the round timer reaches zero, the application SHALL transition to the Round Summary screen showing the final score, counts of guessed and passed words, a scrollable breakdown of every word played, and actions to play the same theme again or choose another theme.

#### Scenario: Timer expires mid-round
- **WHEN** the active round timer reaches 0 seconds
- **THEN** active word input stops and the Round Summary screen displays all completed words with their Correct or Pass outcomes

#### Scenario: Replaying the same theme
- **WHEN** the player taps "Play Again" on the Round Summary screen
- **THEN** a fresh round starts immediately for the same theme with a newly shuffled queue and full configured duration
