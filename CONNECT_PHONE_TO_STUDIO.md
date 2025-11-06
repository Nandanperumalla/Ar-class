# 📱 How to Connect Your Phone to Android Studio

## Step-by-Step Guide

---

## Step 1: Prepare Your Phone

### Enable Developer Options:

1. **Open Settings** on your Android phone
2. Scroll down to **"About Phone"** (or **"About Device"**)
3. Find **"Build Number"**
4. **Tap "Build Number" 7 times** (keep tapping)
5. You'll see: **"You are now a developer!"** ✅

### Enable USB Debugging:

1. Go back to **Settings**
2. Find **"Developer Options"** (usually under System, Advanced, or Settings)
3. **Turn ON "Developer Options"** (toggle at top)
4. Scroll down and find **"USB Debugging"**
5. **Toggle "USB Debugging" ON**
6. Tap **"OK"** on the warning message

---

## Step 2: Connect Phone to Computer

### Physical Connection:

1. **Use a USB cable** that supports data transfer (not just charging)
2. **Connect phone to computer** via USB port
3. **Unlock your phone** (keep it unlocked)

### Set USB Connection Mode:

1. **Pull down notification shade** on your phone
2. Look for notification: **"USB"** or **"Charging this device via USB"**
3. **Tap the notification**
4. **Select "File Transfer"** or **"MTP"** (Media Transfer Protocol)
   - ❌ NOT "Charging only"
   - ❌ NOT "PTP" (unless File Transfer not available)

---

## Step 3: Authorize Computer

### First Time Connection:

1. **On your phone**, you'll see a popup:
   - **"Allow USB debugging?"**
   - Shows computer's RSA key fingerprint
2. **Check the box:** ☑️ **"Always allow from this computer"**
3. **Tap "OK"** or **"Allow"**

**If popup doesn't appear:**
- Disconnect and reconnect USB cable
- Or go to Developer Options → **"Revoke USB debugging authorizations"** → Try again

---

## Step 4: Open Android Studio

1. **Launch Android Studio**
2. If project is not open:
   - **File** → **Open**
   - Navigate to: `/Users/nandanp/Desktop/ar app/AndroidApp`
   - Click **"OK"**

---

## Step 5: Verify Device is Detected

### In Android Studio:

1. Look at the **top toolbar** area
2. You should see a device dropdown next to the Run button
3. **Your phone model should appear** in the list (e.g., "Samsung Galaxy", "Pixel 5", etc.)

### If Device Not Showing:

1. **Check USB connection** - Try different USB port/cable
2. **Check USB mode** - Must be "File Transfer"
3. **Restart ADB:**
   - Click **Tools** → **SDK Manager**
   - Or run in Terminal: `adb kill-server && adb start-server`
4. **Reconnect phone** - Unplug and plug back in

---

## Step 6: Run the App

1. **Click the green Run button** (▶️) in Android Studio
   - Or press `Shift + F10` (Mac) / `Shift + F10` (Windows/Linux)

2. **Select your device** from the device chooser dialog
   - You'll see your phone name/model
   - Click **"OK"**

3. **Wait for installation:**
   - Android Studio will:
     - Build the APK
     - Install it on your phone
     - Launch the app automatically

4. **Done!** ✅ App should open on your phone!

---

## Visual Indicators

### ✅ Phone is Connected If:
- Device name appears in Android Studio toolbar
- Android Studio shows "Connected" status
- You can see device in device dropdown

### ❌ Phone Not Connected If:
- No device shown in Android Studio
- Device dropdown is empty
- Error message appears

---

## Troubleshooting

### Issue: Device Not Showing in Android Studio

**Solution 1: Check ADB Connection**
1. In Android Studio: **Tools** → **SDK Manager** → **SDK Tools** tab
2. Ensure **"Android SDK Platform-Tools"** is installed
3. Open Terminal in Android Studio: **View** → **Tool Windows** → **Terminal**
4. Run: `adb devices`
5. Should show your device

**Solution 2: Enable PTP Mode**
- If File Transfer doesn't work, try **PTP** (Picture Transfer Protocol)
- Some phones work better with PTP

**Solution 3: Install USB Drivers**
- For Windows: Install device-specific USB drivers
- For Mac/Linux: Usually works automatically
- Google: "[Your Phone Model] USB drivers"

### Issue: "USB Debugging Authorization" Keeps Appearing

**Solution:**
1. Go to **Developer Options**
2. Tap **"Revoke USB debugging authorizations"**
3. Reconnect phone
4. Tap **"Allow"** on popup
5. Check **"Always allow from this computer"**

### Issue: Phone Shows "Connected as Charging Only"

**Solution:**
1. Pull down notification shade
2. Tap USB notification
3. Change to **"File Transfer"** or **"MTP"**

### Issue: Android Studio Shows "Offline" Device

**Solution:**
1. Disconnect phone
2. Restart ADB: `adb kill-server && adb start-server`
3. Reconnect phone
4. Reauthorize if needed

---

## Quick Checklist

Before clicking Run in Android Studio:

- ✅ Phone is unlocked
- ✅ USB Debugging enabled (Developer Options)
- ✅ USB mode is "File Transfer" or "MTP"
- ✅ Computer authorized on phone (popup accepted)
- ✅ USB cable supports data transfer
- ✅ Phone is charging (indicates USB connection working)
- ✅ Device appears in Android Studio toolbar

---

## Alternative: Wireless Debugging (Android 11+)

If USB keeps disconnecting:

1. **On Phone:** Settings → Developer Options → **Wireless debugging**
2. **Enable "Wireless debugging"**
3. **Tap "Pair device with pairing code"**
4. **In Android Studio Terminal:**
   ```bash
   adb pair <IP>:<PORT>
   ```
5. Enter pairing code
6. Then connect:
   ```bash
   adb connect <IP>:<PORT>
   ```

Now device shows as wireless in Android Studio!

---

## Success! 🎉

When everything works:
- ✅ Device name appears in Android Studio
- ✅ Click Run (▶️)
- ✅ App builds and installs
- ✅ App launches on your phone automatically
- ✅ You can debug and test!

**The app should now be running on your phone!** 🚀

---

## Still Having Issues?

### Try This:
1. **Different USB cable** - Some cables are charge-only
2. **Different USB port** - Try ports directly on computer (not hub)
3. **Restart both devices** - Phone and computer
4. **Update Android Studio** - Latest version has better device support
5. **Check phone manufacturer drivers** - Some brands need specific drivers

### Last Resort:
Use **manual APK installation** (no USB Debugging needed):
- Copy APK to phone
- Install directly
- See `INSTALLATION_GUIDE.md` for details

---

**Follow these steps and your phone should connect to Android Studio!** ✅

