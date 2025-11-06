# 🚨 Quick Fix - Where Am I?

## Problem
You're in your home directory (`~`) but the `run.sh` script is in the project folder.

## Solution

### Navigate to Project First:
```bash
cd "/Users/nandanp/Desktop/ar app"
./run.sh
```

### Or Use Full Path:
```bash
"/Users/nandanp/Desktop/ar app/run.sh"
```

### Or Build Directly:
```bash
cd "/Users/nandanp/Desktop/ar app/AndroidApp"
./gradlew assembleDebug
```

---

## 📍 Current Directory Check

Check where you are:
```bash
pwd
```

If it shows `/Users/nandanp` or `~`, you need to navigate:
```bash
cd "/Users/nandanp/Desktop/ar app"
```

Then you can run:
```bash
./run.sh
```

---

## 🎯 One-Line Commands

**From anywhere:**
```bash
cd "/Users/nandanp/Desktop/ar app" && ./run.sh
```

**Or just build:**
```bash
cd "/Users/nandanp/Desktop/ar app/AndroidApp" && ./gradlew assembleDebug
```

**Install APK:**
```bash
cd "/Users/nandanp/Desktop/ar app/AndroidApp" && adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

## 💡 Pro Tip

Add an alias to your `~/.zshrc`:
```bash
alias arclass='cd "/Users/nandanp/Desktop/ar app"'
```

Then just type:
```bash
arclass
./run.sh
```

