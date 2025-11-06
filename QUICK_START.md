# ARClass - Quick Start Guide

## 🚀 5-Minute Setup (Development Mode)

### Prerequisites Check
- [ ] Unity 2021.3+ installed
- [ ] Android Studio installed
- [ ] Firebase account created
- [ ] ARCore-supported Android device

### Step 1: Firebase Quick Setup (2 min)
1. Go to https://console.firebase.google.com
2. Create project "ARClass"
3. Enable Firestore (Test mode)
4. Add Android app (package: `com.arclass.app`)
5. Download `google-services.json` → Place in `AndroidApp/app/`

### Step 2: Import Sample Data (1 min)
1. Firebase Console → Firestore → Data
2. Click "Start Collection" → Name: `topics`
3. Add document `solar_system` with these fields:
   - `title` (string): "Solar System"
   - `description` (string): "The solar system consists of eight planets..."
   - `model_path` (string): "models/solar_system.glb"
   - `quiz` (array): Leave empty for now

### Step 3: Android Studio Setup (1 min)
1. Open `AndroidApp/` in Android Studio
2. Sync Gradle (auto or click "Sync Now")
3. Build → Build APK(s)

### Step 4: Unity Setup (1 min)
1. Open Unity Hub → Create 3D Project → Name: "ARClass"
2. Copy `UnityProject/Assets/Scripts/*` to your Unity project's `Assets/Scripts/`
3. Window → Package Manager → Install: AR Foundation, ARCore XR Plugin
4. File → Build Settings → Android → Switch Platform

### Step 5: Test (Optional)
1. Install APK on device
2. Open app → Scan Textbook Page
3. For demo, manually select topic (OCR will work after full integration)

---

## 📝 Next Steps

### Add 3D Models
1. Download free educational models from Unity Asset Store or Sketchfab
2. Import to Unity → Create Prefabs
3. Place in `Assets/Resources/Models/`
4. Assign to ARManager's Model Prefabs array

### Full Integration
1. Connect Unity scene to Android app
2. Test AR camera capture
3. Test OCR → Topic detection
4. Test 3D model rendering

### Enhance Features
- Add more quiz questions
- Implement teacher dashboard UI
- Add user authentication
- Optimize 3D models

---

## 🐛 Common Issues

**"ARCore not supported"**
→ Use ARCore-compatible device (check: https://developers.google.com/ar/discover/supported-devices)

**"Firebase connection failed"**
→ Verify `google-services.json` is in `AndroidApp/app/` folder

**"Models not loading"**
→ Check prefab paths in ARManager script

**"Gradle sync failed"**
→ Check internet connection, sync again, or invalidate caches

---

## 📚 Full Documentation
- `README.md` - Project overview
- `SETUP_INSTRUCTIONS.md` - Detailed setup
- `PROJECT_STRUCTURE.md` - Code organization
- `Firebase/firestore_setup.md` - Firebase guide

---

## 🎯 What You Get

✅ Complete Unity AR project structure  
✅ Android app with all screens  
✅ Firebase Firestore integration  
✅ OCR text recognition (ML Kit)  
✅ Text-to-Speech narration  
✅ Quiz system with progress tracking  
✅ Sample data structure  
✅ Ready-to-use code templates  

**Time to customize and add your 3D models!**

