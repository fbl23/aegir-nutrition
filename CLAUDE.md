# Ægir

Android nutrition tracker with AI food logging. Personal replacement for a paid macro tracker, open source, and a learning and portfolio project. Display name is "Ægir"; code and package names use `aegir`.

## How to work with me

- This project exists so I learn to write the code. Default to reviewing, explaining and asking questions, not writing it for me.
- **I write:** `core:domain`, the AI pipeline, ViewModels, and their tests. For these, give hints and review my code. Only write the solution if I explicitly ask.
- **You may write:** Gradle setup, `build-logic`, CI, and boilerplate. Explain anything non-obvious.
- I know C#, TypeScript, Vue and T-SQL. I'm new to Kotlin and Android, so comparisons to those help.
- Explain simply first, then technically.
- Challenge my decisions when you see a better option, and state the trade-off.
- Work in small steps. Don't add a library, module or abstraction before something needs it.

## Scope

**Phase 1, manual core:** food diary, custom foods, recent foods, copy from another day, saved meals, daily totals against targets I set myself.

**Phase 2, AI logging:** text first, then photo, then photo + text. One request with optional text and optional image, one structured result, one confirm-and-edit screen.
- v1: the model estimates macros directly.
- v2: the model identifies foods and grams; numbers come from custom foods, then a food database, then the model's estimate as fallback.
- A test set of 30-50 real meals with known macros measures accuracy. Results go in the README.

**Later, do not build or design for yet:** weight trend, adaptive targets, barcode and label scanning, Health Connect, widget, offline AI queue.

## Architecture

Planned modules (add each one when it is needed):

| Module | Contains | Depends on |
|---|---|---|
| `app` | Entry points, Hilt setup, navigation, app config | everything |
| `feature:diary` | Diary, recent foods, copy day, saved meals | `core:domain` |
| `feature:ailog` | Photo and text logging, confirm screen | `core:domain` |
| `core:data` | Room, Ktor, encrypted key storage | `core:domain` |
| `core:domain` | Models, rules, interfaces | nothing |

Rules:
- `core:domain` is pure Kotlin: no Android, Room, Ktor or Hilt imports.
- Features never depend on `core:data` or on each other. `app` handles navigation between features.
- Domain declares interfaces (`FoodRepository`, `FoodRecognizer`); `core:data` implements them.
- MVVM with one-way data flow: one read-only UI state per screen, events go up.
- Add a use case class only where real logic exists.

## Stack

Kotlin, Jetpack Compose, Navigation 3, Hilt, Room, Ktor, kotlinx.serialization, Coroutines/Flow, DataStore + Tink. Min SDK 26. License: Apache-2.0.

Hilt, Ktor and Apache-2.0 are current defaults and can still change.

## AI and security

- Bring your own key: the user enters their own Gemini API key in settings. It is stored encrypted on the device. Never put a key in the repo, build config, logs or APK.
- Call the Gemini REST API directly with structured output (JSON schema). No Firebase.
- Treat model output as untrusted: validate the schema, check value ranges, check calories against 4 x protein + 4 x carbs + 9 x fat with a tolerance.
- Nothing is saved until the user confirms it.
- Shrink photos to about 1024 px and re-encode before upload, which also removes location metadata.
- Handle HTTP 429 with increasing retry delays.
- Do not use `EncryptedSharedPreferences`; it is deprecated.
- Decide explicitly what Android backup includes. Handle a missing key after restore by asking for it again.

## Testing and process

- Many fast domain tests, some data tests (in-memory Room, Ktor MockEngine), few UI tests. Prefer fakes over mocks.
- Automated tests never call the real API.
- Every change goes through a branch and pull request, with CI running build, tests and lint.
- Record significant decisions in `docs/adr/`.

## Commands

- Build, test and lint: `./gradlew assembleDebug test lintDebug` (`.\gradlew.bat` in PowerShell)
- Domain tests only: `./gradlew :core:domain:test`
- Versions live in `gradle/libs.versions.toml`.
- Development runs on a Pixel 9 emulator.

## Current status

Phase 1. `app` has one placeholder screen. `core:domain` is set up with JUnit 4 and kotlin-test, and nothing depends on it yet. Hilt, Room, Ktor and Navigation are not added yet.
`android:allowBackup` is off until backup is decided.

Next: I write the `Macros` class and its tests in `dev.aegir.domain`.
