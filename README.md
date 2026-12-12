# WalkQuest — Wear OS Fitness & Heart-Rate Quest Tracker

A native Wear OS wearable fitness tracker built with **Kotlin**, **Jetpack Compose for Wear OS (Material 3)**, **MVVM + Clean Architecture**, and **Google Health Services API**. WalkQuest transforms daily step targets and live heart-rate zones into progressive trail milestones with real-time XP multipliers.

## Demo Preview
<img width="384" height="384" alt="image" src="https://github.com/user-attachments/assets/05ec06cf-13d8-4ef0-8cdd-311e6e0cbab0" />
<img width="384" height="384" alt="image" src="https://github.com/user-attachments/assets/456fe1f3-5f6f-4214-9f88-678512a84579" />
<img width="384" height="384" alt="image" src="https://github.com/user-attachments/assets/9f52ac98-48bc-47e9-9989-993eda3d720f" />
<img width="384" height="384" alt="image" src="https://github.com/user-attachments/assets/d36406d6-fd72-4311-9fa3-ff81c3352350" />
<img width="384" height="384" alt="image" src="https://github.com/user-attachments/assets/73912359-40ad-49f9-9b58-747c90aabb39" />
<img width="384" height="384" alt="image" src="https://github.com/user-attachments/assets/08074cc4-2061-4896-b869-407359d5b50c" />



## Architecture & Engineering Highlights

- **Clean MVVM & Unidirectional Data Flow:** Decoupled `domain` (`QuestProgressEngine`, `HeartRateZone`, `QuestStage`), `data` (`HealthSensorRepository`), and `presentation` (`WalkQuestViewModel`, `WalkQuestScreen`) layers exposing immutable UI state via `StateFlow<WalkQuestUiState>`.
- **Hardware Telemetry & Resilient Emulator Fallback:** Integrates `HealthServices.getClient(context).measureClient` (`HEART_RATE_BPM`) alongside `Sensor.TYPE_STEP_COUNTER`, backed by a 2-second coroutine watchdog that automatically switches to realistic cadence/BPM telemetry on emulators lacking physical PPG sensors.
- **Dynamic Heart-Rate Zone Gamification:** Classifies live BPM across five physiological zones (*Resting, Warm-Up, Fat Burn, Cardio, Peak*) to compute dynamic XP multipliers (`1.0x`–`1.75x`), stage completion bonuses, distance (`km`), and calorie burn (`kcal`).
- **Round-Screen Wear Compose UI:** Built with `AppScaffold`, `ScreenScaffold`, `ScalingLazyColumn`, `TimeText`, and a custom `CircularProgressIndicator` quest dial optimized for round watch faces.
- **Automated Unit Testing:** Verified state transitions, coroutine timers, stage progression, and XP/distance math using **JUnit 4** and `kotlinx-coroutines-test` (`StandardTestDispatcher`).

## Tech Stack

- **Language:** Kotlin 2.2
- **UI Framework:** Jetpack Compose for Wear OS (`androidx.wear.compose:compose-material3`, `compose-foundation`)
- **Concurrency & State:** Kotlin Coroutines, `StateFlow`, `ViewModel`, Lifecycle Compose
- **Wearable APIs:** Android Health Services (`androidx.health:health-services-client`), Android SensorManager
- **Testing:** JUnit 4, `kotlinx-coroutines-test`

## Project Structure

```text
app/src/
├── main/java/com/walkquest/wear/
│   ├── data/repository/HealthSensorRepository.kt   # Health Services + Emulator watchdog stream
│   ├── domain/model/FitnessModels.kt               # QuestStage, HeartRateZone, WalkQuestUiState
│   ├── domain/usecase/QuestProgressEngine.kt       # Gamification, XP multiplier & calorie math
│   └── presentation/
│       ├── MainActivity.kt                         # Runtime sensor permissions & lifecycle host
│       ├── ui/WalkQuestScreen.kt                   # Round-face Wear Compose UI components
│       └── viewmodel/WalkQuestViewModel.kt         # Coroutine session & StateFlow controller
└── test/java/com/walkquest/wear/
    └── WalkQuestViewModelTest.kt                   # Unit tests for ViewModel & QuestProgressEngine
```

## Running Locally

1. Open `walkquest-wearos` in **Android Studio** (API 30+ / Wear OS 3.0+ SDK).
2. Select a **Wear OS Small Round** or **Wear OS Large Round** AVD.
3. Click **Run** (`Shift + F10`) and tap **Start Quest** to begin live step and heart-rate tracking.
4. Run unit tests via `./gradlew testDebugUnitTest`.
