# Getting Started

## Prerequisites

- **Android Studio** Ladybug (2024.2.1) or newer
- **JDK 17** (bundled with Android Studio)
- **Android SDK 36** (Android 16) installed via SDK Manager
- A **Pixel 10** device or **API 36 emulator**

## Clone & Open

```bash
git clone https://github.com/<your-org>/dashing-magnifier.git
cd dashing-magnifier
```

Open the project root in Android Studio. It will detect the Gradle project automatically.

## Generate Gradle Wrapper

If `gradlew` is not present, generate it:

```bash
gradle wrapper --gradle-version 8.11.1
```

Or let Android Studio generate it on first sync.

## Build

```bash
./gradlew assembleDebug
```

The APK will be at `app/build/outputs/apk/debug/app-debug.apk`.

## Run

1. Connect a Pixel 10 via USB (or start an API 36 emulator)
2. In Android Studio, select the `app` run configuration
3. Click **Run** (▶)

## Permissions

On first launch the app requests:
- `CAMERA` — required for the magnifier to function

No storage permission is needed on API 36; the app uses `MediaStore` for saving images.

## Release Build

```bash
./gradlew assembleRelease
```

Configure signing in `app/build.gradle.kts` under `signingConfigs` before building a release APK. See [Android signing docs](https://developer.android.com/studio/publish/app-signing).
