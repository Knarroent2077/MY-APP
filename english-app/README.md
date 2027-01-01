# English Quest — MY-APP v3
Offline-first Android English-learning app using Kotlin, Jetpack Compose and local SharedPreferences.

## Implemented in this milestone
- No login, server, or Internet permission.
- Six course stages: START, A1, A2, B1, B2, C1.
- 17 themed units, 85 vocabulary entries, and 85 interactive five-question lesson sets.
- Answer feedback, lesson completion, XP, daily streak and persistent local progress.
- Searchable dictionary and favorites.
- Review queue, grammar reference and offline Android TTS voice selection when an offline English voice is installed.
- Profile, daily goal, animation/sound preferences and progress reset.
- Unit tests for course data and review interval logic.

## Build
Run from this directory:
`gradle testDebugUnitTest`
`gradle :app:assembleDebug`

The core content is packaged in the APK. Progress is stored locally on the device.

## Roadmap
This is a substantial first learning release, not a claim that every requested advanced feature is finished. Next milestones: sentence-building exercises, varied exercise types, full listening dialogues, real review history and due-date scheduling, expanded course content, localization, and UI automation tests.
