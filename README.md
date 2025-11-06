# ARClass - AR Learning for Government Schools

An Augmented Reality educational app that transforms textbook images into interactive 3D visualizations to enhance student learning.

## 📱 Project Overview

ARClass uses ARCore to scan textbook pages, detect topics via OCR, and display interactive 3D models with narration and quizzes.

## 🏗️ Project Structure

```
ar-app/
├── UnityProject/          # Unity 3D project with AR Foundation
├── AndroidApp/            # Android Studio project (Kotlin)
├── Firebase/              # Firestore rules and data structure
└── README.md             # This file
```

## 🚀 Setup Instructions

### Prerequisites
- Unity Hub + Unity 2021.3 LTS or later
- Android Studio (latest version)
- Android SDK (API Level 28+)
- Firebase account
- Android device with ARCore support

### 1. Unity Setup

1. Open Unity Hub and create a new 3D project
2. Install AR Foundation package:
   - Window → Package Manager
   - Unity Registry → Search "AR Foundation" → Install
   - Search "ARCore XR Plugin" → Install

3. Replace project files with this UnityProject folder
4. Open `Scenes/ARScene.unity`
5. Configure Android build:
   - File → Build Settings → Android
   - Player Settings → Minimum API Level: 28
   - Player Settings → ARCore Supported: Enabled
   - Player Settings → Graphics API: OpenGLES3 or Vulkan

6. Build APK or export to Android Studio:
   - Build Settings → Build → Select output folder

### 2. Android Studio Setup

1. Open `AndroidApp/` folder in Android Studio
2. Sync Gradle files
3. Update `google-services.json` from Firebase Console
4. Update `res/values/strings.xml` with your Firebase config
5. Build and run on ARCore-supported device

### 3. Firebase Setup

1. Create a new Firebase project
2. Enable Firestore Database
3. Add Android app to Firebase (package: `com.arclass.app`)
4. Download `google-services.json` → Place in `app/` folder
5. Import Firestore rules from `Firebase/firestore.rules`
6. Import sample data from `Firebase/sample_data.json`

### 4. Sample Data Setup

Run the following in Firebase Console or use the provided script:

**Collection: `topics`**
- Document: `solar_system`
- Document: `human_heart`
- Document: `atom`

See `Firebase/sample_data.json` for structure.

## 📦 Dependencies

### Unity Packages
- AR Foundation (3.1.0+)
- ARCore XR Plugin (5.0.0+)
- Firebase Unity SDK (latest)

### Android Dependencies
- ARCore SDK
- Firebase Firestore
- Google ML Kit (Text Recognition)
- Android TTS (Text-to-Speech)

## 🎮 Features

1. **Home Screen**: Navigate to Scan, Quiz, or Progress
2. **AR Scan**: Scan textbook pages using ARCore camera
3. **OCR Detection**: ML Kit identifies topic from page text
4. **3D Model Viewer**: Interactive AR models with rotation/zoom
5. **Text-to-Speech**: Narrated descriptions of topics
6. **Quiz Mode**: Topic-based multiple choice questions
7. **Progress Tracking**: Student performance analytics
8. **Teacher Dashboard**: View class engagement stats

## 🔧 Development Workflow

1. Develop AR features in Unity
2. Export Unity scene to Android module
3. Integrate with Android UI in Android Studio
4. Connect Firebase services
5. Test on physical ARCore device (emulator not supported)

## 📝 Build & Deploy

### Unity Build
```bash
cd UnityProject
# Open in Unity → Build Settings → Build APK
```

### Android Build
```bash
cd AndroidApp
./gradlew assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk
```

## 🧪 Testing

1. Install APK on ARCore-supported device
2. Test AR scanning with printed textbook pages
3. Verify 3D model loading and interaction
4. Test quiz functionality
5. Check Firebase data sync

## 📚 Demo Topics (Offline Mode)

- Solar System (with planets)
- Human Heart (anatomical structure)
- Atom (Bohr model)

These are preloaded for offline testing.

## 🤝 Contributing

This is a prototype. For production:
- Add user authentication
- Implement caching strategy
- Add analytics
- Optimize 3D models for performance
- Add more topics and quiz questions

## 📄 License

MIT License - Educational Use

# Ar-class
# AR-Class
