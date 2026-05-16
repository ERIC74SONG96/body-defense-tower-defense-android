# Body Defense Tower Defense Android

Android/Kotlin tower-defense game made as a university software project.

## Overview

The game is a body-defense themed tower defense: the player places defensive towers to stop waves of enemies. The project demonstrates Android custom drawing, game-loop management, object-oriented design, and common design patterns.

## Features

- Custom `SurfaceView` rendering loop
- Touch-based gameplay
- Enemy waves and game state management
- Multiple tower/enemy types
- Observer pattern for game-state updates
- Strategy pattern for tower attacks
- Sound effects and UI assets

## Tech Stack

- Kotlin
- Android SDK
- Gradle Kotlin DSL
- AndroidX / Material components

## Project Structure

```text
app/src/main/java/com/example/myapplicationbodytd/
├── enemies/
├── managers/
├── observers/
├── towers/
├── ui/
├── utils/
├── GameView.kt
└── MainActivity.kt
```

## Screenshots

Screenshots are available in `screenshots/`:

- `home.png`
- `game.png`
- `end.png`

## Documentation

Project report and UML/use-case/sequence diagrams are available in `docs/`.

## Build

Open the project in Android Studio and sync Gradle.

If the Gradle wrapper JAR is absent, use Android Studio's bundled Gradle or regenerate the wrapper:

```bash
gradle wrapper --gradle-version 8.9
```

Then build:

```bash
./gradlew assembleDebug
```

## Notes

This repository is a cleaned portfolio version. Generated build folders, IDE metadata, ZIP archives, and APK artifacts are intentionally excluded.
