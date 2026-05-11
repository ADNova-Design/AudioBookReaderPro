# Data Specification (MVP)

## ADDED Requirements

### Requirement: Local Book Storage

The system MUST persist book metadata and progress locally using a Room database.

#### Scenario: Save Reading Progress
- GIVEN the user is reading a book
- WHEN the playback position changes (e.g., new paragraph or manual pause)
- THEN the system MUST update the database with the current chapter and offset.

### Requirement: Book Import (PDF)

The system SHALL allow importing PDF files and extracting their text content.

#### Scenario: Extract Text from PDF
- GIVEN a valid PDF file
- WHEN the user imports it
- THEN the system MUST extract the text and save it as a new book entry in the database.
