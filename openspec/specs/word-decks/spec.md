# Word Decks Specification

## Purpose
Provide themed, bilingual (English and Spanish) word decks and a responsive theme-selection screen so players can pick a category and play without seeing repeated words unnecessarily.

## Requirements

### Requirement: Built-In Bilingual Theme Catalog
The application SHALL provide at least 8 built-in themed word decks—including Videogames, Cars, Animals, Actors, Movies & TV, Food & Drinks, Sports, and World Places—each containing unique deck IDs, localized names and descriptions, visual theme colors, an emoji icon, and at least 30 distinct words in both English and Spanish.

#### Scenario: Viewing the deck catalog in English
- **WHEN** the user opens the Home screen with the language set to English
- **THEN** the application displays all built-in decks with English titles, English descriptions, and English word counts

#### Scenario: Viewing the deck catalog in Spanish
- **WHEN** the user switches the language to Spanish on the Home screen
- **THEN** the application immediately updates all deck cards to display Spanish titles, Spanish descriptions, and Spanish word counts

### Requirement: Responsive Deck Grid Layout
The Home screen SHALL display theme cards in an adaptive grid that fits comfortably in both portrait and landscape orientations without clipping card titles, descriptions, or word-count badges.

#### Scenario: Rotating Home screen between portrait and landscape
- **WHEN** the device orientation changes between portrait and landscape on the Home screen
- **THEN** the deck grid adapts its column count automatically while keeping every card's icon, title, description, and word count readable

### Requirement: Shuffled Word Queue with Exhaustion Wrap-Around
When a round starts for a selected deck, the game SHALL shuffle the deck's words for the active language and serve them sequentially without immediate repeats, reshuffling the deck automatically if all words are consumed within a single round.

#### Scenario: Starting a round with a selected deck
- **WHEN** the user selects a theme deck
- **THEN** the game prepares a shuffled queue of words from that deck in the currently selected language

#### Scenario: Exhausting all words in a deck during a round
- **WHEN** a player completes every word in the current queue before the round timer expires
- **THEN** the game reshuffles the deck's word list and continues serving words seamlessly without crashing
