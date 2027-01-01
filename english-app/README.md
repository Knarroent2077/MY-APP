# English Quest — Android app

An offline Android English-learning app built with Kotlin and Jetpack Compose.

## Current implementation

- No account, registration, backend, or Internet permission.
- Six course stages: START, A1, A2, B1, B2, C1.
- 17 themed units, 85 vocabulary entries, and 17 lessons with five multiple-choice questions each.
- Lesson feedback, completion tracking, XP, daily streak, and locally saved progress.
- Searchable dictionary and favorites.
- Spaced-repetition queue: words enter the queue after their lesson is completed; successful reviews increase the interval (1, 3, 7, 14, 30 days), while difficult words return the next day.
- Grammar reference and six sentence-building exercises.
- Android text-to-speech using an installed offline English voice, when available.
- Profile, daily goal, animation and sound settings, and progress reset.

## Build and tests

The GitHub Actions workflow runs unit tests and builds a debug APK on pushes to `main`.

To build locally, install Gradle 8.9 and Android SDK platform/build tools 35, then run from the repository root:

```bash
gradle -p english-app testDebugUnitTest
gradle -p english-app :app:assembleDebug
```

The APK is written to `english-app/app/build/outputs/apk/debug/`.

## Known limitations / next milestones

This is an early learning release, not a complete Duolingo-scale course. It does not yet include full audio dialogues, speech-recognition pronunciation scoring, a large vocabulary database, varied exercise formats throughout the course, detailed review history, or automated UI tests. The daily goal is currently a setting/display value and does not measure actual study time.

Progress is stored locally with SharedPreferences. Clearing app data or uninstalling the app removes that local progress.
