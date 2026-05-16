# Body Defense - Android Tower Defense

Body Defense is a Kotlin/Android tower-defense game developed as a university software engineering project. The player defends the human body against waves of enemies by placing and upgrading defensive towers.

The goal of this repository is to present a clean portfolio version of the project: source code, screenshots, UML diagrams, and the final report are grouped in one readable GitHub repository.

## Preview

| Home | Gameplay | Game Over |
| --- | --- | --- |
| ![Home screen](screenshots/home.png) | ![Gameplay screen](screenshots/game.png) | ![End screen](screenshots/end.png) |

## What The Game Does

- Lets the player start a tower-defense match from a custom Android screen.
- Renders the game with a custom `SurfaceView` and a dedicated game loop.
- Spawns waves of enemies such as viruses, bacteria, and parasites.
- Lets the player place different tower types with specific attack behavior.
- Tracks money, health, score, waves, victory, and game-over states.
- Uses sound effects and custom visual assets to make the game feel complete.

## Technical Highlights

- `Kotlin` Android application with Gradle Kotlin DSL.
- Custom rendering using `SurfaceView`, `Canvas`, and a manual game loop targeting about 60 FPS.
- Object-oriented game architecture split into enemies, towers, managers, observers, UI, and utility classes.
- `Singleton` pattern for central game-state management through `GameManager`.
- `Observer` pattern for game-state updates.
- `Strategy` pattern for tower attack behavior.
- Persistent high score using Android `SharedPreferences`.

## Tech Stack

- Kotlin
- Android SDK
- AndroidX
- Material Components
- Gradle Kotlin DSL

## Project Structure

```text
body-defense-tower-defense-android/
├── app/src/main/java/com/example/myapplicationbodytd/
│   ├── enemies/
│   ├── managers/
│   ├── observers/
│   ├── towers/
│   ├── ui/
│   ├── utils/
│   ├── GameView.kt
│   └── MainActivity.kt
├── docs/
│   ├── Rapport_Projet_Info.pdf
│   ├── class-diagram.pdf
│   ├── sequence-diagram.pdf
│   └── usecase.pdf
├── screenshots/
│   ├── home.png
│   ├── game.png
│   └── end.png
└── README.md
```

## Documentation

The `docs/` folder contains the final project report and design documents:

- `Rapport_Projet_Info.pdf`: final university report.
- `class-diagram.pdf`: UML class diagram.
- `sequence-diagram.pdf`: sequence diagram.
- `usecase.pdf`: use-case diagram.

## How To Run

1. Open the project in Android Studio.
2. Let Android Studio sync the Gradle project.
3. Select an emulator or a physical Android device.
4. Run the `app` configuration.

If the Gradle wrapper JAR is missing on your machine, regenerate the wrapper or use Android Studio's bundled Gradle:

```bash
gradle wrapper --gradle-version 8.9
```

Then build from the terminal:

```bash
./gradlew assembleDebug
```

## My Contribution

This project demonstrates my ability to structure an Android game, organize game logic into separate classes, work with Kotlin, and document a software project with UML diagrams and a final technical report.

## Notes

This repository is a cleaned portfolio version of a university project. Generated build folders, IDE metadata, ZIP archives, and APK artifacts are intentionally excluded.
