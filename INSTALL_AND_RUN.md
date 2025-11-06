# 📱 Step-by-Step: Install & Run ARClass App

## Method 1: Using ADB (Command Line) ⚡

### Step 1: Connect Your Android Phone

1. **Get a USB cable** that connects your phone to your computer
2. **Plug in your phone** to your Mac via USB
3. **On your phone**, you'll see a notification: "Charging this device via USB"
   - Tap the notification
   - Select **"File Transfer"** or **"MTP"** mode

### Step 2: Enable Developer Options & USB Debugging

1. **Open Settings** on your Android phone
2. Go to **"About Phone"** (or **"About Device"**)
3. Find **"Build Number"** (usually at the bottom)
4. **Tap "Build Number" 7 times**
   - You'll see a message: "You are now a developer!"
5. **Go back** to Settings
6. Find **"Developer Options"** (usually under System or Advanced)
7. **Enable Developer Options** (toggle switch)
8. Scroll down and find **"USB Debugging"**
9. **Enable USB Debugging**
   - You may see a warning - click **"OK"**

### Step 3: Allow USB Debugging (First Time Only)

1. **Connect your phone** to your Mac
2. On your phone, you'll see a popup: **"Allow USB debugging?"**
3. Check **"Always allow from this computer"** (optional but helpful)
4. Click **"Allow"** or **"OK"**

### Step 4: Verify Connection

Open Terminal and run:

```bash
export PATH="$HOME/Library/Android/sdk/platform-tools:$PATH"
adb devices
```

**You should see:**
```
List of devices attached
XXXXXXXXX    device
```

If you see "device", you're connected! ✅

If you see "unauthorized", check your phone for the USB debugging permission popup.

### Step 5: Install the APK

```bash
cd "/Users/nandanp/Desktop/ar app/AndroidApp"

# Add ADB to path if needed
export PATH="$HOME/Library/Android/sdk/platform-tools:$PATH"

# Install the APK
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

**You should see:**
```
Performing Streamed Install
Success
```

### Step 6: Launch the App

**Option A: From Terminal**
```bash
adb shell am start -n com.arclass.app/.MainActivity
```

**Option B: On Your Phone**
- Find the **"ARClass"** app icon
- Tap to open

---

## Method 2: Using Android Studio (Easiest) 🎯

### Step 1: Open Project in Android Studio

1. **Launch Android Studio**
2. Click **"Open"** or **File → Open**
3. Navigate to: `/Users/nandanp/Desktop/ar app/AndroidApp`
4. Click **"OK"**
5. Wait for **Gradle sync** to complete (2-5 minutes first time)

### Step 2: Connect Your Phone

1. **Connect phone via USB** (follow Steps 1-3 from Method 1 for USB debugging)
2. **Enable USB debugging** on your phone
3. In Android Studio, you should see your device in the **device dropdown** (top toolbar)

### Step 3: Run the App

1. **Select your device** from the dropdown (top toolbar)
2. Click the green **"Run"** button ▶️ (or press `Shift + F10`)
3. Android Studio will:
   - Build the app
   - Install it on your device
   - Launch it automatically

**That's it!** 🎉

---

## Method 3: Manual Installation (No Computer Needed) 📲

### Step 1: Transfer APK to Phone

**Option A: Email**
1. Email the APK file to yourself: `app-debug.apk`
2. Open email on your phone
3. Download the attachment

**Option B: Cloud Storage**
1. Upload `app-debug.apk` to Google Drive/Dropbox
2. Download on your phone

**Option C: USB Transfer**
1. Connect phone to computer
2. Copy `app-debug.apk` to phone's Downloads folder

### Step 2: Enable Unknown Sources

1. On your phone: **Settings → Security**
2. Find **"Install unknown apps"** or **"Unknown Sources"**
3. Enable it (or enable for the app you'll use to install, like File Manager)

### Step 3: Install APK

1. **Open File Manager** on your phone
2. Navigate to **Downloads** (or where you saved the APK)
3. **Tap the APK file**: `app-debug.apk`
4. Click **"Install"**
5. Wait for installation
6. Click **"Open"** or find "ARClass" app icon

---

## 🔧 Troubleshooting

### Issue: "device unauthorized"

**Solution:**
1. Unplug and replug USB cable
2. Check phone for **"Allow USB debugging?"** popup
3. Click **"Allow"**
4. Run `adb devices` again

### Issue: "adb: command not found"

**Solution:**
```bash
export PATH="$HOME/Library/Android/sdk/platform-tools:$PATH"
```

Or add to `~/.zshrc` permanently:
```bash
echo 'export PATH="$HOME/Library/Android/sdk/platform-tools:$PATH"' >> ~/.zshrc
source ~/.zshrc
```

### Issue: "No devices found" in Android Studio

**Solution:**
1. Check USB cable is connected
2. Enable USB debugging on phone
3. Try different USB port
4. Restart ADB:
   ```bash
   adb kill-server
   adb start-server
   adb devices
   ```

### Issue: "Installation failed"

**Solution:**
1. Uninstall old version if exists:
   ```bash
   adb uninstall com.arclass.app
   ```
2. Try installing again

### Issue: App crashes on launch

**Solution:**
1. Check phone meets requirements (Android 8.0+)
2. Check logcat for errors:
   ```bash
   adb logcat | grep ARClass
   ```
3. Most likely cause: Missing `google-services.json` (see Firebase setup)

---

## 📋 Quick Checklist

Before installing:
- [ ] Android phone with Android 8.0+ (API 28+)
- [ ] USB cable
- [ ] Developer Options enabled
- [ ] USB Debugging enabled
- [ ] Phone connected to computer
- [ ] ADB recognizes device (`adb devices` shows device)

---

## 🎯 What to Expect After Installation

1. **App icon appears** on home screen (camera icon)
2. **Tap to open** → Home screen appears
3. **Three buttons** visible:
   - Scan Textbook Page
   - Quiz Mode  
   - My Progress
4. **Tap any button** → Navigate to that screen
5. **All navigation works** smoothly!

---

## ⚠️ Note About Features

**Works immediately:**
- ✅ App launches
- ✅ All screens display
- ✅ Navigation works
- ✅ UI looks professional

**Needs Firebase setup:**
- ⚠️ Quiz questions (will show empty/loading)
- ⚠️ Progress tracking (will show empty)
- ⚠️ Topic data loading

**This is normal!** The app works, but quiz/progress features need Firebase configuration (5 minutes - see `HOW_TO_RUN.md` Step 2).

---

## 🚀 Quick Commands Reference

```bash
# Check if device connected
adb devices

# Install APK
adb install -r app-debug.apk

# Launch app
adb shell am start -n com.arclass.app/.MainActivity

# View app logs
adb logcat | grep ARClass

# Uninstall app
adb uninstall com.arclass.app

# Reinstall
adb install -r app-debug.apk
```

---

## 💡 Pro Tips

1. **First time setup takes 5 minutes**, but worth it!
2. **Android Studio method is easiest** - handles everything automatically
3. **Keep USB debugging enabled** for easier future installs
4. **Check phone screen** when connecting - permission popups appear there

---

**Need help?** See `HOW_TO_RUN.md` for detailed setup instructions!

