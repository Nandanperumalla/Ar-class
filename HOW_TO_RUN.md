# 🚀 How to Run ARClass App - Step by Step

## Method 1: Using Android Studio (Recommended - Easiest) ⭐

### Step 1: Open Project in Android Studio
1. Launch **Android Studio**
2. Click **"Open"** or go to **File → Open**
3. Navigate to and select: `/Users/nandanp/Desktop/ar app/AndroidApp`
4. Click **"OK"**
5. **Wait for Gradle sync** to complete (first time takes 2-5 minutes)

### Step 2: Setup Firebase (Required - Takes 5 minutes)

1. **Create Firebase Project:**
   - Go to https://console.firebase.google.com
   - Click **"Add Project"** or **"Create a project"**
   - Project name: **"ARClass"**
   - Continue through setup (disable/enable Analytics as you prefer)
   - Click **"Create Project"**

2. **Enable Firestore:**
   - In Firebase Console, click **"Firestore Database"** in left menu
   - Click **"Create Database"**
   - Choose **"Start in test mode"** (for development)
   - Select location (e.g., `us-central1`)
   - Click **"Enable"**

3. **Add Android App:**
   - Click **Project Settings** (gear icon)
   - Scroll down to **"Your apps"** section
   - Click **"Add app"** → Select **Android** icon
   - **Android package name:** `com.arclass.app`
   - **App nickname:** ARClass (optional)
   - Click **"Register app"**
   - **Download** `google-services.json`
   - **Important:** Place this file in: `/Users/nandanp/Desktop/ar app/AndroidApp/app/`
   - Click **"Next"** → **"Continue to console"**

4. **Add Sample Data:**
   - In Firebase Console → **Firestore Database** → **Data** tab
   - Click **"Start Collection"**
   - **Collection ID:** `topics`
   - Click **"Next"**
   - **Document ID:** `solar_system` (or click "Auto-ID")
   - Add these fields:
     - Field: `title`, Type: **string**, Value: `Solar System`
     - Field: `description`, Type: **string**, Value: `The solar system consists of eight planets...`
     - Field: `model_path`, Type: **string**, Value: `models/solar_system.glb`
     - Field: `quiz`, Type: **array**, Value: Leave empty `[]`
   - Click **"Save"**

### Step 3: Connect Android Device

1. **Enable Developer Options on your Android phone:**
   - Go to **Settings** → **About Phone**
   - Tap **"Build Number"** 7 times
   - Go back → **Settings** → **Developer Options**
   - Enable **"USB Debugging"**

2. **Connect Phone:**
   - Connect phone to computer via USB
   - On phone, tap **"Allow USB debugging"** when prompted
   - In Android Studio, you should see your device in the device dropdown

### Step 4: Run the App! 🎉

1. In Android Studio, select your device from the device dropdown (top toolbar)
2. Click the green **"Run"** button ▶️ (or press `Shift + F10`)
3. Wait for build to complete
4. App will automatically install and launch on your device!

---

## Method 2: Command Line (Advanced)

If you prefer terminal, but **Android Studio is still recommended**:

### Prerequisites:
- Android SDK installed
- Gradle 8.5+ or wrapper set up
- ADB in PATH

### Commands:

```bash
cd "/Users/nandanp/Desktop/ar app/AndroidApp"

# Build APK
./gradlew assembleDebug

# Install on connected device
adb install -r app/build/outputs/apk/debug/app-debug.apk

# Launch app
adb shell am start -n com.arclass.app/.MainActivity
```

---

## 🎯 What You'll See When Running

### Home Screen:
- Three buttons:
  - **"Scan Textbook Page"** → Opens AR camera
  - **"Quiz Mode"** → Shows quiz interface
  - **"My Progress"** → Shows quiz history

### Expected Behavior:
- ✅ All buttons work and navigate correctly
- ✅ Quiz mode shows interface (needs Firebase data to show questions)
- ✅ Progress screen shows stats (empty at first)
- ⚠️ AR features need Unity integration (shows placeholder for now)

---

## 🐛 Common Issues & Solutions

### Issue: "Unsupported class file major version 69" (Java Version)
**Solution:**
You're using Java 25 which isn't fully supported. Use Java 17 or 21:
```bash
# Install Java 17
brew install openjdk@17

# Set as default (temporary)
export JAVA_HOME=$(/usr/libexec/java_home -v 17)

# Verify
java -version  # Should show version 17

# Then build again
cd AndroidApp && ./gradlew assembleDebug
```

**Or use Android Studio** - it handles Java versions automatically!

### Issue: "Gradle sync failed"
**Solution:**
- Check internet connection
- File → **Invalidate Caches** → **Invalidate and Restart**
- Try syncing again

### Issue: "google-services.json not found"
**Solution:**
- Download from Firebase Console (Step 2 above)
- Place file in: `AndroidApp/app/google-services.json`
- **NOT** in `app/src/main/` - must be in `app/` folder

### Issue: "No devices found"
**Solution:**
- Connect phone via USB
- Enable USB debugging
- Run in terminal: `adb devices` (should show your device)
- If not, check USB cable and try different USB port

### Issue: "App crashes on launch"
**Solution:**
- Check Android Studio **Logcat** for error messages
- Common causes:
  - Missing `google-services.json`
  - Firebase not configured
  - Missing internet connection

### Issue: "Build failed"
**Solution:**
- Check Android Studio **Build** tab for errors
- Common fixes:
  - Sync Gradle files
  - Clean project: **Build → Clean Project**
  - Rebuild: **Build → Rebuild Project**

---

## ✅ Quick Checklist

Before running, make sure:
- [ ] Android Studio is installed and open
- [ ] Project is opened in Android Studio (`AndroidApp` folder)
- [ ] Gradle sync completed successfully
- [ ] Firebase project created
- [ ] `google-services.json` downloaded and placed in `app/` folder
- [ ] Firestore database enabled
- [ ] Sample data added (at least one `topics` document)
- [ ] Android device connected via USB
- [ ] USB debugging enabled on device
- [ ] Device appears in Android Studio device dropdown

---

## 📱 Device Requirements

- **Android 8.0 (API 28)** or higher
- **ARCore supported device** (for AR features - check: https://developers.google.com/ar/discover/supported-devices)
- USB debugging enabled

---

## 🎓 Next Steps After Running

1. ✅ Test navigation between screens
2. ✅ Verify Firebase connection works
3. ✅ Add more quiz questions to Firestore
4. ✅ Test quiz functionality
5. ⏳ Build Unity AR scene (for AR features)
6. ⏳ Add 3D models to Unity project
7. ⏳ Integrate Unity with Android app

---

## 📞 Still Need Help?

- **Detailed Setup:** See `SETUP_INSTRUCTIONS.md`
- **Project Structure:** See `PROJECT_STRUCTURE.md`
- **Firebase Guide:** See `Firebase/firestore_setup.md`
- **Quick Start:** See `QUICK_START.md`

---

## 🚀 TL;DR - Fastest Path

1. Open Android Studio
2. Open `/Users/nandanp/Desktop/ar app/AndroidApp`
3. Setup Firebase → Download `google-services.json` → Place in `app/` folder
4. Connect phone → Enable USB debugging
5. Click Run button ▶️

**That's it!** The app will build and launch on your device.

