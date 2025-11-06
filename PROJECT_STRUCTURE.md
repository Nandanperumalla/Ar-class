# ARClass - Project Structure

## Directory Overview

```
ar-app/
│
├── UnityProject/                    # Unity 3D AR Project
│   ├── Assets/
│   │   ├── Scripts/               # C# scripts for AR functionality
│   │   │   ├── ARManager.cs      # Main AR manager (camera, plane detection, model placement)
│   │   │   ├── ARSessionManager.cs # AR session lifecycle management
│   │   │   ├── ModelInteraction.cs # 3D model rotation, zoom, scale gestures
│   │   │   ├── ModelLoader.cs    # Load models from local/Firebase storage
│   │   │   ├── QuizManager.cs    # In-AR quiz functionality (optional)
│   │   │   └── FirebaseManager.cs # Unity Firebase Firestore integration
│   │   ├── Resources/
│   │   │   └── Models/           # Offline 3D model prefabs
│   │   ├── Scenes/               # Unity scenes
│   │   │   └── ARScene.unity     # Main AR scene
│   │   └── Materials/            # Textures and materials
│   ├── ProjectSettings/          # Unity project settings
│   └── Packages/                # Unity package dependencies
│       └── manifest.json        # Package manifest
│
├── AndroidApp/                   # Android Studio Project (Kotlin)
│   ├── app/
│   │   ├── src/main/
│   │   │   ├── java/com/arclass/app/
│   │   │   │   ├── MainActivity.kt          # Home screen
│   │   │   │   ├── ARScanActivity.kt        # AR camera + OCR
│   │   │   │   ├── ARViewerActivity.kt      # Unity AR scene viewer
│   │   │   │   ├── QuizActivity.kt          # Quiz interface
│   │   │   │   ├── ProgressActivity.kt      # Student progress view
│   │   │   │   ├── OCRHelper.kt             # ML Kit text recognition
│   │   │   │   ├── FirestoreHelper.kt       # Firebase Firestore operations
│   │   │   │   ├── TextToSpeechHelper.kt    # TTS narration
│   │   │   │   ├── ARBridge.kt              # Unity-Android bridge
│   │   │   │   ├── DataModels.kt            # Data classes (TopicData, QuizQuestion, etc.)
│   │   │   │   └── ProgressAdapter.kt       # RecyclerView adapter
│   │   │   ├── res/
│   │   │   │   ├── layout/                  # XML layouts
│   │   │   │   │   ├── activity_main.xml
│   │   │   │   │   ├── activity_ar_scan.xml
│   │   │   │   │   ├── activity_ar_viewer.xml
│   │   │   │   │   ├── activity_quiz.xml
│   │   │   │   │   ├── activity_progress.xml
│   │   │   │   │   └── item_progress.xml
│   │   │   │   ├── values/
│   │   │   │   │   ├── strings.xml
│   │   │   │   │   ├── colors.xml
│   │   │   │   │   └── styles.xml
│   │   │   │   └── drawable/
│   │   │   │       └── rounded_background.xml
│   │   │   └── AndroidManifest.xml
│   │   ├── build.gradle          # App-level dependencies
│   │   └── google-services.json  # Firebase config (add after Firebase setup)
│   ├── build.gradle              # Project-level build config
│   └── settings.gradle           # Gradle settings
│
├── Firebase/
│   ├── firestore.rules           # Firestore security rules
│   ├── sample_data.json          # Sample topic and quiz data
│   └── firestore_setup.md        # Firebase setup instructions
│
├── README.md                      # Main project documentation
├── SETUP_INSTRUCTIONS.md          # Detailed setup guide
├── PROJECT_STRUCTURE.md           # This file
└── .gitignore                     # Git ignore rules
```

## Key Components

### Unity AR Components
- **ARManager**: Core AR functionality, handles camera, plane detection, model placement
- **ModelInteraction**: Touch gestures for 3D model manipulation
- **ModelLoader**: Loads 3D models from local storage or Firebase
- **ARSessionManager**: Manages AR session lifecycle

### Android Components
- **MainActivity**: Home screen with navigation
- **ARScanActivity**: Handles OCR and topic detection
- **ARViewerActivity**: Embeds Unity AR scene
- **QuizActivity**: Multiple choice quiz interface
- **ProgressActivity**: Displays student performance

### Firebase Integration
- **FirestoreHelper**: CRUD operations for topics and quiz results
- **Firestore Rules**: Security rules for database access
- **Sample Data**: Pre-populated topics (Solar System, Heart, Atom)

### Communication Bridge
- **ARBridge.kt**: Unity ↔ Android communication
  - Unity sends image → Android OCR → Returns topic
  - Android requests TTS → Unity triggers narration

## Data Flow

```
1. User scans textbook page
   ↓
2. ARScanActivity captures image
   ↓
3. OCRHelper processes text with ML Kit
   ↓
4. Keyword detection → Topic ID
   ↓
5. FirestoreHelper fetches topic data
   ↓
6. ARViewerActivity launches Unity AR scene
   ↓
7. ARManager loads 3D model
   ↓
8. User interacts with model
   ↓
9. Text-to-Speech plays description
   ↓
10. QuizActivity displays questions
   ↓
11. Results saved to Firestore
```

## File Dependencies

### Unity Dependencies
- AR Foundation 5.1.0+
- ARCore XR Plugin 5.1.0+
- Firebase Unity SDK (optional, for direct Firestore access)

### Android Dependencies
- ARCore SDK 1.37.0+
- Firebase Firestore
- Google ML Kit Text Recognition
- Android TTS API

## Integration Points

1. **Unity → Android**: 
   - Image capture → OCR processing
   - Topic detection callback
   - TTS requests

2. **Android → Unity**:
   - Topic data injection
   - Model path specifications
   - Quiz results callback

3. **Both → Firebase**:
   - Topic metadata
   - Quiz questions
   - Student progress tracking

