# 🎯 START HERE - How to Run ARClass

## Step-by-Step Run Instructions

### ⚡ Fastest Way to Run (5 minutes)

#### Step 1: Open in Android Studio
```bash
1. Launch Android Studio
2. Click "Open" or File → Open
3. Navigate to: "/Users/nandanp/Desktop/ar app/AndroidApp"
4. Click "OK"
5. Wait for Gradle sync (may take 2-3 minutes first time)
```

#### Step 2: Setup Firebase (Required)
```bash
1. Go to: https://console.firebase.google.com
2. Click "Add Project" → Name: "ARClass"
3. Enable Firestore: Database → Create Database → Test mode
4. Add Android App:
   - Click "Add App" → Android icon
   - Package name: com.arclass.app
   - Download google-services.json
5. Replace file: "AndroidApp/app/google-services.json" with downloaded file
```

#### Step 3: Add Sample Data
```bash
1. Firebase Console → Firestore → Data
2. Click "Start Collection"
3. Collection ID: topics
4. Add document with ID: solar_system
5. Add fields:
   - title (string): "Solar System"
   - description (string): "The solar system consists of eight planets..."
   - model_path (string): "models/solar_system.glb"
   - quiz (array): []
```

#### Step 4: Connect Device & Run
```bash
1. Connect Android phone via USB
2. Enable USB debugging (Settings → Developer Options)
3. In Android Studio, select your device from dropdown
4. Click green "Run" button ▶️
5. App will build, install, and launch automatically!
```

---

## 🎮 What You'll See

### Home Screen
- 3 buttons: "Scan Textbook Page", "Quiz Mode", "My Progress"
- All buttons should work and navigate

### Quiz Mode
- Should show quiz interface (needs Firebase data)
- Can test UI even without questions

### Progress Screen
- Shows quiz history
- Empty at first, will populate after taking quizzes

---

## ⚠️ Current Status

### ✅ Ready to Run:
- Android app code complete
- UI layouts complete
- Navigation working
- Firebase integration code ready

### ⏳ Needs Setup:
- Firebase project (5 min)
- google-services.json (2 min)
- Sample Firestore data (3 min)

### 🚧 Future Work:
- Unity AR scene integration
- 3D model assets
- Full OCR functionality

---

## 🚀 Alternative: Build APK Manually

If you prefer command line:

```bash
# 1. Open Android Studio first to generate Gradle wrapper
# 2. Then in terminal:

cd "/Users/nandanp/Desktop/ar app/AndroidApp"

# Generate wrapper (first time)
gradle wrapper --gradle-version=7.5

# Build
./gradlew assembleDebug

# Install (if device connected)
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

## 📋 Checklist Before Running

- [ ] Android Studio installed
- [ ] Android device connected (or emulator)
- [ ] Firebase project created
- [ ] google-services.json downloaded and placed in app/
- [ ] Firestore enabled with sample data
- [ ] USB debugging enabled on device

---

## 🆘 Troubleshooting

**"Gradle sync failed"**
→ Check internet connection → File → Invalidate Caches → Restart

**"google-services.json missing"**
→ Download from Firebase Console → Place in `AndroidApp/app/`

**"No devices found"**
→ Connect phone → Enable USB debugging → Run `adb devices` in terminal

**"App crashes on launch"**
→ Check logcat in Android Studio → Look for Firebase errors

---

## 📚 Next Steps After Running

1. ✅ Test basic navigation
2. ✅ Verify Firebase connection works
3. ✅ Add more quiz questions to Firestore
4. ✅ Build Unity AR scene
5. ✅ Integrate Unity with Android
6. ✅ Add 3D models

---

**Ready?** Open Android Studio and follow Step 1 above! 🚀

