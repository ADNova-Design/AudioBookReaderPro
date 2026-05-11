# Audio & TTS Specification (MVP)

## ADDED Requirements

### Requirement: Text-to-Speech Playback

The system MUST utilize the Android TextToSpeech engine to read book content aloud.

#### Scenario: Start Reading from Current Position
- GIVEN a book is loaded in the player
- WHEN the user presses Play
- THEN the system SHALL begin converting text to speech starting from the saved position.

### Requirement: Background Playback

The system MUST continue audio playback even when the application is in the background or the screen is locked.

#### Scenario: Maintain Playback in Background
- GIVEN the application is reading a book
- WHEN the user switches to another app or locks the device
- THEN the audio MUST NOT stop
- AND a media notification MUST be visible with playback controls.
