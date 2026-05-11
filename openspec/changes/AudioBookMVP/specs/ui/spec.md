# UI Specification (MVP)

## ADDED Requirements

### Requirement: Glassmorphism Theme

The system SHALL implement a global theme based on Glassmorphism principles for all UI components.

#### Scenario: Apply Frosted Glass Effect
- GIVEN a UI component (Card or Panel)
- WHEN rendered on a dark background
- THEN it MUST have a semi-transparent background (approx. 10% opacity)
- AND it MUST apply a backdrop blur effect (minimum 10px)
- AND it MUST have a subtle 1px border with 20% opacity.

### Requirement: Home Screen Layout

The Home screen MUST display the "Continue Reading" section, "Recent Books", and "Statistics" as defined in the design document.

#### Scenario: Display Continue Reading Card
- GIVEN the user has a book in progress
- WHEN the Home screen is opened
- THEN the "Continue Reading" card MUST show the book cover, title, current chapter, and a progress bar.

### Requirement: Player Screen (Immersive)

The Player screen SHALL provide an immersive reading experience with minimal distractions.

#### Scenario: Toggle Play/Pause
- GIVEN the Player screen is active
- WHEN the user taps the Play/Pause button
- THEN the system MUST toggle the audio/TTS playback
- AND the UI MUST update the icon accordingly.
