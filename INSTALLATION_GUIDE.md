# 📱 ARClass App - Installation Guide

## ✅ Quick Installation (3 Methods)

---

## Method 1: ADB Install (Recommended - Fastest)

### Prerequisites:
- Android phone connected via USB
- USB Debugging enabled
- ADB installed (comes with Android Studio)

### Steps:

1. **Enable USB Debugging on your Android phone:**
   - Go to **Settings** → **About Phone**
   - Tap **Build Number** 7 times (until "You are now a developer!" appears)
   - Go back to **Settings** → **Developer Options**
   - Enable **USB Debugging**
   - Connect phone to computer via USB

2. **Open Terminal and navigate to project:**
   ```bash
   cd "/Users/nandanp/Desktop/ar app/AndroidApp"
   ```

3. **Install APK:**
   ```bash
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```

4. **Launch app:**
   ```bash
   adb shell am start -n com.arclass.app/.MainActivity
   ```

**Done!** The app should now be installed and running on your phone.

---

## Method 2: Android Studio (Easiest)

### Steps:

1. **Open project in Android Studio:**
   - Open Android Studio
   - Click **File** → **Open**
   - Navigate to: `/Users/nandanp/Desktop/ar app/AndroidApp`
   - Click **OK**

2. **Connect your Android phone:**
   - Connect via USB
   - Enable USB Debugging (see Method 1, Step 1)

3. **Run the app:**
   - Click the green **Run** button (▶️) or press `Shift + F10`
   - Select your device from the device list
   - Click **OK**

**Done!** Android Studio will automatically install and launch the app.

---

## Method 3: Manual APK Transfer (For Testing Without USB)

### Steps:

1. **Build APK (if not already built):**
   ```bash
   cd "/Users/nandanp/Desktop/ar app/AndroidApp"
   ./gradlew assembleDebug
   ```

2. **Locate APK:**
   - APK location: `AndroidApp/app/build/outputs/apk/debug/app-debug.apk`
   - Size: ~59 MB

3. **Transfer to phone:**
   - Email APK to yourself
   - Upload to Google Drive/Dropbox and download on phone
   - Use AirDrop (if Mac + compatible phone)
   - Use USB file transfer

4. **Install on phone:**
   - Open **Files** or **File Manager** app
   - Navigate to downloaded APK
   - Tap APK file
   - If prompted: **Settings** → **Allow from this source**
   - Tap **Install**
   - Tap **Open** when done

**Done!** App is installed on your phone.

---

## 🔧 Troubleshooting

### Issue: "adb: command not found"
**Solution:**
```bash
# Add ADB to PATH or use full path
export PATH="$PATH:$HOME/Library/Android/sdk/platform-tools"
```

Or use full path:
```bash
"$HOME/Library/Android/sdk/platform-tools/adb" install -r app/build/outputs/apk/debug/app-debug.apk
```

### Issue: "Device not found" or "unauthorized"
**Solution:**
1. On your phone, check for "Allow USB Debugging?" popup → Tap **Allow**
2. Try disconnecting and reconnecting USB cable
3. Check USB connection mode (should be "File Transfer" or "MTP")

### Issue: "App not installed" or "Install blocked"
**Solution:**
1. Go to **Settings** → **Security** → Enable **Unknown Sources** (or **Install Unknown Apps**)
2. Allow installation from your file manager/browser
3. Try installing again

### Issue: "Package installer has stopped"
**Solution:**
- Clear cache: **Settings** → **Apps** → **Package Installer** → **Clear Cache**
- Restart phone
- Try installing again

### Issue: Build fails with Java version error
**Solution:**
```bash
# Ensure using Java 21
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
cd "/Users/nandanp/Desktop/ar app/AndroidApp"
./gradlew clean assembleDebug
```

---

## ✅ Verify Installation

### Check if app is installed:
```bash
adb shell pm list packages | grep arclass
```

Should output: `package:com.arclass.app`

### Check app version:
```bash
adb shell dumpsys package com.arclass.app | grep versionName
```

### Launch app from command line:
```bash
adb shell am start -n com.arclass.app/.MainActivity
```

---

## 📱 First Launch

### When you open the app:

1. **Grant Permissions:**
   - **Camera Permission** - Required for scanning textbook pages
   - **Storage Permission** - Not required on newer Android (handled automatically)

2. **Home Screen:**
   - You'll see 4 main buttons:
     - Scan Textbook Page
     - Quiz Mode
     - My Progress
     - Upload PDF & Generate Quiz

3. **Test Features:**
   - Tap **"Upload PDF & Generate Quiz"** → Select a PDF → Test quiz generation
   - Tap **"Scan Textbook Page"** → Test camera scanning
   - Tap **"Quiz Mode"** → Take a sample quiz
   - Tap **"My Progress"** → View progress screen

---

## 🎯 Quick Install Commands

### One-liner install:
```bash
cd "/Users/nandanp/Desktop/ar app/AndroidApp" && adb install -r app/build/outputs/apk/debug/app-debug.apk && adb shell am start -n com.arclass.app/.MainActivity
```

### Rebuild and install:
```bash
cd "/Users/nandanp/Desktop/ar app/AndroidApp"
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
./gradlew assembleDebug && adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

## 📋 System Requirements

### Android Device:
- **Minimum:** Android 8.0 (API 28)
- **Target:** Android 14 (API 34)
- **RAM:** 2GB+ recommended
- **Storage:** 100MB free space

### Computer (for development):
- **Java:** Version 21
- **Android SDK:** API 28-34
- **ADB:** Included with Android SDK

---

## 🚀 Success Indicators

### ✅ App installed successfully if:
1. App icon appears in app drawer
2. App name: **"ARClass"**
3. Can open app without errors
4. Home screen displays correctly
5. All 4 buttons are visible

### ⚠️ If app crashes:
1. Check Logcat for errors: `adb logcat | grep -i arclass`
2. Ensure device meets minimum requirements
3. Try uninstalling and reinstalling: `adb uninstall com.arclass.app`

---

## 📞 Need Help?

### Check logs:
```bash
# View app logs in real-time
adb logcat | grep -i "MainActivity\|PDFHelper\|ARClass"
```

### Uninstall app:
```bash
adb uninstall com.arclass.app
```

### Clear app data:
```bash
adb shell pm clear com.arclass.app
```

---

## 🎉 Next Steps

After installation:

1. ✅ **Test PDF Upload** - Upload any educational PDF
2. ✅ **Test Camera Scan** - Scan a textbook page
3. ✅ **Take Quiz** - Test question generation
4. ✅ **Check Progress** - View learning statistics

**Enjoy using ARClass!** 🚀

