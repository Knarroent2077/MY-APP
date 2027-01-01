# English Quest 4.0 — Android app

An offline-first Android English-learning app built with Kotlin and Jetpack Compose.

## Current implementation

- No account is required to use the learning features; lessons and progress work offline.
- Six course stages: START, A1, A2, B1, B2, C1.
- 17 themed units, 85 vocabulary entries, and 17 lessons with five multiple-choice questions each.
- Lesson feedback, completion tracking, XP, daily streak, and locally saved progress.
- Searchable dictionary and favorites.
- Spaced-repetition queue: words enter the queue after their lesson is completed; successful reviews increase the interval (1, 3, 7, 14, 30 days), while difficult words return the next day.
- Grammar reference and six sentence-building exercises.
- Android text-to-speech using an installed offline English voice, when available.
- Profile, daily goal, animation and sound settings, and progress reset.
- Firebase project configuration and SDK dependencies are present, but Google sign-in and cloud progress sync are not yet wired into the Android UI. The app remains local/offline-first.

## Build and tests

GitHub Actions runs unit tests and builds a debug APK for pull requests to `main`, and pushes to `main` or feature branches.

To build locally, install Gradle 8.9 and Android SDK platform/build tools 35, then run from the repository root:

```bash
gradle -p english-app testDebugUnitTest
gradle -p english-app :app:assembleDebug
```

The APK is written to `english-app/app/build/outputs/apk/debug/`.

## Known limitations / next milestones

This is an early learning release, not a complete Duolingo-scale course. The current content set is a starter curriculum and needs substantially more vocabulary, lessons, varied exercises, listening practice, and progressively assessed speaking/pronunciation activities. It does not yet include speech-recognition pronunciation scoring, detailed review history, or automated UI tests. The daily goal is currently a setting/display value and does not measure actual study time.

Progress is stored locally with SharedPreferences. Clearing app data or uninstalling the app removes that local progress. Cloud backup/sync is a future feature and must be added without making lessons depend on a network connection.
