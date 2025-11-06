# Commands to Run the Android App - Line by Line

## Step 1: Navigate to Android project directory
```bash
cd "/Users/nandanp/Desktop/ar app/AndroidApp"
```

## Step 2: Add Android SDK tools to PATH
```bash
export PATH="$HOME/Library/Android/sdk/platform-tools:$PATH"
```

## Step 3: Check if device/emulator is connected
```bash
adb devices
```

## Step 4: If device is connected, install the APK
```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Step 5: Launch the app
```bash
adb shell am start -n com.arclass.app/.MainActivity
```

## Alternative: Build first (if needed)
```bash
./gradlew assembleDebug
```

## Alternative: Run build and install in one go
```bash
./gradlew assembleDebug && adb install -r app/build/outputs/apk/debug/app-debug.apk && adb shell am start -n com.arclass.app/.MainActivity
```

