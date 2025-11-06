# ⚡ Quick Run Guide

## To Run This App:

### Method 1: Android Studio (Easiest) ⭐

```bash
1. Open Android Studio
2. File → Open → Select "ar app/AndroidApp" folder
3. Wait for Gradle sync (first time takes a few minutes)
4. Connect Android device via USB (enable USB debugging)
5. Click green "Run" button ▶️
```

### Method 2: Command Line

**Prerequisites:**
- Android SDK installed
- Gradle installed (or use Android Studio's bundled Gradle)

```bash
cd "ar app/AndroidApp"

# First time: Generate Gradle wrapper (if needed)
# Or open in Android Studio first to generate it

# Build APK
./gradlew assembleDebug

# Install on device
adb install -r app/build/outputs/apk/debug/app-debug.apk

# Or use the build script
cd ..
./build_and_run.sh
```

---

## ⚠️ IMPORTANT: Before Running

### 1. Setup Firebase (Required)

The app needs Firebase to work. Currently, `google-services.json` is a placeholder.

**Steps:**
1. Go to https://console.firebase.google.com
2. Create new project: "ARClass"
3. Enable Firestore Database (Test mode)
4. Add Android app:
   - Package name: `com.arclass.app`
   - Download `google-services.json`
5. **Replace** `AndroidApp/app/google-services.json` with the downloaded file

### 2. Add Sample Data to Firestore

1. Firebase Console → Firestore → Data
2. Start Collection: `topics`
3. Add document: `solar_system`
   - Fields:
     - `title` (string): "Solar System"
     - `description` (string): "The solar system..."
     - `model_path` (string): "models/solar_system.glb"
     - `quiz` (array): []

---

## 🚫 Current Limitations

1. **Unity AR Scene**: Not yet integrated. AR features will be placeholder until Unity project is built and linked.

2. **3D Models**: Need to be added to Unity project first.

3. **Firebase**: Must be configured before app can fetch topics/quiz data.

---

## ✅ What Works Right Now

- ✅ App navigation (Home → Quiz → Progress)
- ✅ UI screens and layouts
- ✅ Code structure (ready for integration)
- ✅ Firebase integration code (needs config)
- ✅ Quiz logic (needs data)

---

## 🎯 Recommended Workflow

1. **First**: Setup Firebase (15 min)
   - Create project
   - Add sample data
   - Download `google-services.json`

2. **Then**: Open in Android Studio
   - Let Gradle sync
   - Fix any dependency issues
   - Build → Run

3. **Next**: Add Unity integration
   - Build Unity AR scene
   - Link to Android project

4. **Finally**: Add 3D models
   - Import to Unity
   - Test AR rendering

---

## 📱 Testing

**Without Unity AR (Basic Test):**
- App should launch
- Home screen should show 3 buttons
- Quiz screen should work (with Firebase data)
- Progress screen should show stats

**With Unity AR (Full Test):**
- AR camera should work
- OCR should detect topics
- 3D models should render
- Touch gestures should work

---

## 🐛 If Build Fails

**Error: "google-services.json not found"**
→ Download from Firebase and replace placeholder

**Error: "Gradle sync failed"**
→ Open in Android Studio → File → Sync Project with Gradle Files

**Error: "SDK not found"**
→ Android Studio → Tools → SDK Manager → Install required SDKs

**Error: "No devices"**
→ Connect Android device → Enable USB debugging → Verify with `adb devices`

---

## 📞 Quick Help

- **Detailed setup**: See `SETUP_INSTRUCTIONS.md`
- **Project structure**: See `PROJECT_STRUCTURE.md`
- **Firebase help**: See `Firebase/firestore_setup.md`

**Ready to run?** Open Android Studio and follow Method 1 above! 🚀

