# ARClass — Android App Only

An AR educational Android app built with Kotlin and ARCore. This repository now contains only the Android application in `AndroidApp/`.

## Prerequisites
- Android Studio (latest stable)
- Android SDK and Platform Tools (adb)
- ARCore‑supported Android device

## Setup
1. Open `AndroidApp/` in Android Studio.
2. If using Firebase, place `google-services.json` into `AndroidApp/app/`.
3. Optionally copy `AndroidApp/local.properties.example` to `AndroidApp/local.properties` and set local keys.
4. Sync Gradle and build.

## Build from Terminal
From the repo root:

```bash
./run.sh
```

The debug APK will be at:
`AndroidApp/app/build/outputs/apk/debug/app-debug.apk`

If a device is connected and `adb` is available, the script can install and launch the app.

## Project Structure
- `AndroidApp/` — Kotlin Android application
