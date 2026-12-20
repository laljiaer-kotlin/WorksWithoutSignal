# Works Without Signal

An offline-first Android application for field agents who visit local shops and need a reliable way to record each visit, even when mobile connectivity is unavailable.

The app stores each visit on the device first. It then schedules a background upload when a network connection is available and keeps the visit marked as queued until the server responds successfully. The Today screen also exposes online/offline state, sync progress, and a retry action.

## Features

- Record a shop name, visit outcome, and optional note.
- View today's visits, with queued or synced status for each entry.
- Edit and delete visits. Deletion requires confirmation.
- View successfully uploaded visits on a separate screen.
- Persist visit data locally with Room across process restarts.
- Schedule uploads with WorkManager, constrained to a connected network.
- Retry failed uploads with exponential backoff and manually request another sync.
- Show online/offline connectivity and queued, running, or retrying sync state.

## Architecture

The code is organized around MVVM and Clean Architecture boundaries:

```text
presentation  Compose screens, navigation routes, and VisitViewModel
     ↓
domain        Visit model, VisitRepository contract, and use cases
     ↑
data          Room, repository implementation, Retrofit data source, WorkManager worker
```

- **Presentation** observes state from `VisitViewModel` and sends user actions through route composables. Screens receive state and callbacks rather than accessing data sources directly.
- **Domain** contains the visit model, use cases, and `VisitRepository` abstraction. It has no dependency on Android UI, Room, Retrofit, or WorkManager.
- **Data** implements the repository using Room and WorkManager. The Retrofit service and upload DTOs are kept in the remote data source.
- **Dependency injection** uses Hilt to provide the database, DAO, repository binding, Retrofit API, ViewModel, and worker dependencies.

## Upload and retry behavior

`VisitSyncWorker` loads unsynced visits from Room and uploads them one at a time using Retrofit. A visit is marked synced only after its HTTP response is successful. Exceptions and unsuccessful HTTP responses cause the worker to return `Result.retry()`. WorkManager waits for network connectivity and applies exponential backoff; the UI observes the unique work request to display queued, running, and retrying states.

The current demo API is JSONPlaceholder (`POST https://jsonplaceholder.typicode.com/posts`). It accepts requests but does not persist visit records. Therefore the app's synced state demonstrates successful HTTP delivery to a stub, not durable server storage. A production backend should provide durable storage, authentication, idempotency using the local visit ID, and an explicit response contract. The demo endpoint URL is configured in `di/NetworkModule.kt`.

## Project setup

- Android Studio with a JDK supported by the configured Android Gradle Plugin.
- Android SDK 37.
- An emulator or device running API 26 or newer.
- Network access for Gradle dependency resolution and for the demo upload endpoint.

Open the repository in Android Studio and allow Gradle to sync. To build the debug app from the project root:

```bash
./gradlew :app:assembleDebug
```

Run the `app` configuration on an emulator or connected device. The app itself remains usable offline; uploads wait until WorkManager observes a connected network.

## Configuration

The Android module uses `minSdk = 26`, `compileSdk = 37`, and `targetSdk = 37`. Dependency versions are centralized in `gradle/libs.versions.toml`; Compose artifacts are managed with the Compose BOM.

## Current scope and next steps

The implementation covers local visit capture, persistence, editing/deletion, navigation, connectivity display, and background upload/retry. The current endpoint is a non-persistent demo service. Before production use, replace it with a real authenticated API and add automated tests for repository mapping, upload success/failure, worker retry behavior, and UI flows. Other useful additions include photo capture, pagination for long visit histories, and an explicit upload error detail for each visit.

