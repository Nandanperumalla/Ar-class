# ARClass - Step-by-Step Setup Instructions

## Prerequisites Checklist
- [ ] Unity Hub installed (Unity 2021.3 LTS or later)
- [ ] Android Studio installed (latest version)
- [ ] Android SDK (API Level 28+)
- [ ] Firebase account
- [ ] Android device with ARCore support (check: https://developers.google.com/ar/discover/supported-devices)

---

## Part 1: Unity Project Setup

### Step 1: Create Unity Project
1. Open Unity Hub
2. Click "New Project"
3. Select "3D" template
4. Name: "ARClass"
5. Location: Choose your workspace folder
6. Click "Create Project"

### Step 2: Install AR Packages
1. In Unity, go to **Window → Package Manager**
2. Click dropdown: **Unity Registry**
3. Search and install:
   - **AR Foundation** (latest)
   - **ARCore XR Plugin** (latest)
   - **XR Plugin Management** (if not auto-installed)

### Step 3: Copy Project Files
1. Copy all files from `UnityProject/Assets/Scripts/` to your Unity project's `Assets/Scripts/` folder
2. Copy `UnityProject/Packages/manifest.json` to replace your Unity project's `Packages/manifest.json`

### Step 4: Create AR Scene
1. File → New Scene → Basic (built-in)
2. Delete default Main Camera
3. Add GameObject → XR → AR Session Origin
4. Add GameObject → XR → AR Session
5. Add GameObject → XR → AR Camera (child of AR Session Origin)

### Step 5: Setup AR Manager
1. Create empty GameObject named "ARManager"
2. Add Component → ARManager script
3. Assign references:
   - Session Origin: AR Session Origin
   - Camera Manager: AR Camera's ARCameraManager
   - Plane Manager: Add ARPlaneManager to Session Origin
   - Raycast Manager: Add ARRaycastManager to Session Origin

### Step 6: Configure Android Build
1. File → Build Settings
2. Select **Android** platform
3. Click **Switch Platform**
4. Player Settings:
   - Minimum API Level: **28**
   - Target API Level: **33**
   - Scripting Backend: **IL2CPP**
   - ARM64: **Checked**
   - ARCore Supported: **Enabled**
   - Graphics API: **OpenGLES3** or **Vulkan**

### Step 7: Export to Android Studio (Optional)
1. Build Settings → Build
2. Choose output folder
3. Or: Export Project → Creates Android Studio project

---

## Part 2: Android Studio Setup

### Step 1: Import Project
1. Open Android Studio
2. File → Open → Select `AndroidApp/` folder
3. Wait for Gradle sync

### Step 2: Configure Gradle
- Sync should auto-detect dependencies
- If errors, click "Sync Now"

### Step 3: Add google-services.json
1. Go to Firebase Console → Project Settings
2. Add Android app (package: `com.arclass.app`)
3. Download `google-services.json`
4. Place in `app/` folder (same level as `build.gradle`)

---

## Part 3: Firebase Setup

### Step 1: Create Firebase Project
1. Go to https://console.firebase.google.com
2. Create new project: "ARClass"
3. Enable Google Analytics (optional)

### Step 2: Enable Firestore
1. Firestore Database → Create Database
2. Start in **Test mode** (for development)
3. Choose location (e.g., `us-central1`)

### Step 3: Import Security Rules
1. Firestore → Rules tab
2. Copy contents from `Firebase/firestore.rules`
3. Paste and **Publish**

### Step 4: Add Sample Data
**Option A: Manual (UI)**
1. Firestore → Data tab
2. Start Collection: `topics`
3. Add documents:
   - Document ID: `solar_system`
   - Fields:
     - `title` (string): "Solar System"
     - `description` (string): "The solar system consists of..."
     - `model_path` (string): "models/solar_system.glb"
     - `quiz` (array):
       - Map 1:
         - `question`: "How many planets?"
         - `options`: ["7", "8", "9", "10"]
         - `answer`: 1

**Option B: Firebase CLI**
```bash
firebase init firestore
firebase firestore:import Firebase/sample_data.json
```

---

## Part 4: Add 3D Models (Offline Mode)

### Step 1: Download Models
Get free educational models from:
- Unity Asset Store
- Sketchfab (free educational)
- Free3D.com

### Step 2: Import to Unity
1. Assets → Import New Asset
2. Or drag files into Project window
3. For GLB files, install **glTFast** package

### Step 3: Create Prefabs
1. Drag model into Scene
2. Scale/position as needed
3. Drag from Scene to Project to create Prefab
4. Place in `Assets/Resources/Models/`

### Step 4: Assign to ARManager
1. Select ARManager GameObject
2. Inspector → Model Prefabs array
3. Drag prefabs into array slots (0=Solar System, 1=Heart, 2=Atom)

---

## Part 5: Testing

### Step 1: Build APK
**Option A: Unity Build**
- Build Settings → Build → Generate APK

**Option B: Android Studio Build**
- Build → Build Bundle(s) / APK(s) → Build APK(s)

### Step 2: Install on Device
```bash
adb install app-debug.apk
```

### Step 3: Test AR Scanning
1. Open app
2. Click "Scan Textbook Page"
3. Point camera at printed page with "Solar System" text
4. Tap "Capture & Process"
5. Should detect topic and show 3D model

### Step 4: Test Quiz
1. Home → Quiz Mode
2. Select topic
3. Answer questions
4. Check Progress tab for results

---

## Troubleshooting

### AR Not Working?
- Check device supports ARCore: https://developers.google.com/ar/discover/supported-devices
- Ensure camera permission granted
- Check ARCore app installed on device

### Firebase Connection Failed?
- Verify `google-services.json` in `app/` folder
- Check internet connection
- Verify Firestore rules allow reads

### Models Not Loading?
- Check prefab paths in ARManager
- Verify Resources/Models folder structure
- Check model format (should be Unity-compatible)

### Build Errors?
- Sync Gradle in Android Studio
- Clean Project → Rebuild
- Check Android SDK versions match

---

## Next Steps (Optional Enhancements)
- [ ] Add user authentication
- [ ] Implement teacher dashboard UI
- [ ] Add more topics and quiz questions
- [ ] Optimize 3D models for performance
- [ ] Add AI chatbot using Gemini API
- [ ] Implement analytics tracking

---

## Support Resources
- ARCore Docs: https://developers.google.com/ar
- AR Foundation: https://docs.unity3d.com/Packages/com.unity.xr.arfoundation@latest
- Firebase: https://firebase.google.com/docs
- ML Kit: https://developers.google.com/ml-kit

