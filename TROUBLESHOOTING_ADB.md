# 🔧 Troubleshooting: "adb: no devices/emulators found"

## Quick Fix Steps

### Step 1: Check USB Connection

1. **Verify USB cable is connected**
   - Try a different USB cable
   - Try a different USB port
   - Make sure cable supports data transfer (not just charging)

2. **Check USB connection mode on phone:**
   - Pull down notification shade
   - Look for "USB" or "Charging" notification
   - Tap it → Select **"File Transfer"** or **"MTP"**
   - NOT "Charging only"

---

### Step 2: Enable USB Debugging

1. **Enable Developer Options:**
   - Settings → **About Phone**
   - Tap **"Build Number"** 7 times
   - You'll see "You are now a developer!"

2. **Enable USB Debugging:**
   - Go back to Settings
   - **Developer Options** (usually under System or Advanced)
   - Toggle **"USB Debugging"** ON
   - Tap **"OK"** on the warning

3. **Additional settings to check:**
   - ✅ **"Stay Awake"** (keeps screen on while charging)
   - ✅ **"USB Debugging"** (must be ON)
   - ⚠️ **"Revoke USB debugging authorizations"** (tap if device was authorized before)

---

### Step 3: Authorize Computer

1. **Connect phone via USB**
2. **On your phone**, you should see a popup:
   - "Allow USB debugging?"
   - Check **"Always allow from this computer"**
   - Tap **"OK"** or **"Allow"**

3. **If popup doesn't appear:**
   - Disconnect and reconnect USB cable
   - Revoke USB debugging authorizations and try again

---

### Step 4: Verify ADB Can See Device

Run this command:
```bash
adb devices
```

**Expected output:**
```
List of devices attached
XXXXXXXXX    device
```

**If you see "unauthorized":**
- Check the popup on your phone
- Tap "Allow" or "OK"
- Run `adb devices` again

**If you see "offline":**
- Disconnect and reconnect USB
- Restart ADB: `adb kill-server && adb start-server`
- Run `adb devices` again

---

### Step 5: Restart ADB (If Still Not Working)

```bash
# Kill ADB server
adb kill-server

# Wait 2 seconds
sleep 2

# Start ADB server
adb start-server

# Check devices again
adb devices
```

---

### Step 6: Try Different Connection Methods

#### Option A: Wireless Debugging (Android 11+)
1. On phone: **Settings** → **Developer Options** → **Wireless debugging**
2. Turn ON **Wireless debugging**
3. Tap **"Pair device with pairing code"**
4. Run on computer:
   ```bash
   adb pair <IP>:<PORT>
   ```
5. Enter pairing code when prompted
6. Then connect:
   ```bash
   adb connect <IP>:<PORT>
   ```

#### Option B: Use Android Studio
1. Open Android Studio
2. File → Open → Select project
3. Connect phone via USB
4. Android Studio will automatically detect device
5. Use Android Studio's install button

#### Option C: Manual APK Transfer
Skip ADB entirely - transfer APK manually:
1. Copy APK to phone (email, Drive, USB file transfer)
2. Install directly on phone

---

## Common Issues & Solutions

### Issue: "device not found" but phone is connected
**Solution:**
- Check USB connection mode (must be File Transfer/MTP)
- Revoke USB debugging authorizations on phone
- Try different USB cable/port
- Restart ADB: `adb kill-server && adb start-server`

### Issue: "unauthorized" in adb devices
**Solution:**
- Look for popup on phone: "Allow USB debugging?"
- Check "Always allow from this computer"
- Tap "Allow" or "OK"

### Issue: ADB not in PATH
**Solution:**
```bash
# Add ADB to PATH (Mac/Linux)
export PATH="$PATH:$HOME/Library/Android/sdk/platform-tools"

# Or use full path
"$HOME/Library/Android/sdk/platform-tools/adb" devices
```

### Issue: Phone doesn't show Developer Options
**Solution:**
- Make sure you tapped "Build Number" 7 times in About Phone
- Some phones hide Developer Options - search in Settings
- Try: Settings → System → Developer Options

### Issue: USB debugging greyed out
**Solution:**
- You may need to log in to your phone first
- Some phones require screen unlock
- Some phones disable it for security

---

## Quick Diagnostic Commands

```bash
# Check if ADB is installed
which adb

# Check ADB version
adb version

# List all devices
adb devices -l

# Check device info (if connected)
adb shell getprop ro.product.model
adb shell getprop ro.build.version.release

# Restart ADB
adb kill-server && adb start-server && adb devices
```

---

## Alternative: Install Without ADB

If ADB keeps failing, use manual installation:

1. **Get APK:**
   ```bash
   cd "/Users/nandanp/Desktop/ar app/AndroidApp"
   ls -lh app/build/outputs/apk/debug/app-debug.apk
   ```

2. **Transfer APK to phone:**
   - Email to yourself
   - Google Drive
   - USB file transfer (MTP mode)
   - AirDrop (Mac)

3. **Install on phone:**
   - Open Files app
   - Find APK
   - Tap → Install
   - Allow "Install from Unknown Sources"

---

## Still Not Working?

### Check These:

1. ✅ Phone is unlocked
2. ✅ USB Debugging is enabled
3. ✅ USB connection mode is "File Transfer" or "MTP"
4. ✅ Authorized computer on phone (popup accepted)
5. ✅ ADB server is running
6. ✅ Correct USB cable (data transfer capable)
7. ✅ Tried different USB port

### Get Help:

Check ADB logs:
```bash
adb devices -l
adb kill-server
adb start-server
adb devices
```

Check system logs:
```bash
# Mac
log show --predicate 'process == "adb"' --last 1m

# Linux
journalctl -u adb
```

---

## Success Indicators

✅ **Device connected if:**
```bash
$ adb devices
List of devices attached
ABC123XYZ    device    # ← This means SUCCESS!
```

Then you can install:
```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

🚀 **Installation successful if:**
```
Performing Streamed Install
Success
```

---

**Try these steps and let me know which step works!** 

