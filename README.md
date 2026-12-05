# MusicApp

A console-based Kotlin music library manager for working with songs and playlists, backed by JSON persistence via `kotlinx.serialization`, structured logging via `KotlinLogging`, and automated testing with JUnit 5.

## Features

- **Song Management & Search/Filtering (`SongService`):**
  - Manage songs with attributes including `songTitle`, `artist`, `energyLevel` (`1`–`5`), and `danceability` (`"L"`, `"M"`, `"H"`).
  - Search songs by artist keyword and filter by danceability and energy level using non-mutating `.filter` operations.
- **Playlist Management & Filtering (`PlaylistService`):**
  - Create, list, find, update, and delete playlists, including filtering by `mainGenre`.
- **Interactive CLI (`Main.kt`):**
  - Menu-driven console interface for song and playlist operations, search/filter prompts, and clear empty-state feedback.
- **Persistence & Logging:**
  - JSON serialization/deserialization for saved data and `KotlinLogging` across service and application flows.

## Tech Stack

- **Language:** Kotlin (1.7+)
- **Build Tool:** Gradle (with Gradle Wrapper)
- **Testing:** JUnit 5 (including `@TempDir` for isolated file/persistence tests)
- **Serialization & Logging:** `kotlinx.serialization`, `KotlinLogging`
- **CI/CD:** GitHub Actions (`.github/workflows/gradle.yml`)

## Prerequisites

- **JDK 17 or later** (tested locally with OpenJDK 25 and in CI with JDK 21)

## Getting Started

### Run Tests

```bash
./gradlew test
