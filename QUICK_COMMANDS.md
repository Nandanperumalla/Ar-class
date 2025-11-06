# ⚡ Quick Commands Reference

## From Project Root (`ar app/`)

```bash
# Use the run script (easiest)
./run.sh

# Or navigate manually
cd AndroidApp
./gradlew assembleDebug
```

## From AndroidApp Directory

```bash
# Build APK
./gradlew assembleDebug

# Clean build
./gradlew clean assembleDebug

# Install on connected device
adb install -r app/build/outputs/apk/debug/app-debug.apk

# Launch app
adb shell am start -n com.arclass.app/.MainActivity

# View logs
adb logcat | grep ARClass
```

## Important Paths

- **Project root:** `/Users/nandanp/Desktop/ar app/`
- **Android project:** `/Users/nandanp/Desktop/ar app/AndroidApp/`
- **APK output:** `AndroidApp/app/build/outputs/apk/debug/app-debug.apk`
- **Firebase config:** `AndroidApp/app/google-services.json`

## Common Issues

**"zsh: no such file or directory: ./gradlew"**
→ You're in the wrong directory. Use:
```bash
cd AndroidApp
./gradlew assembleDebug
```

Or use the script from project root:
```bash
./run.sh
```

---

**Remember:** The easiest way is to use **Android Studio** and click the Run button ▶️

