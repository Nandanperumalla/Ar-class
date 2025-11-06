# ARClass Android App - Detailed Tech Stack

## 📱 Complete Technology Breakdown

---

## 1. **Core Android Technologies**

### Kotlin
**What it is:** Modern Android programming language (official since 2017)  
**Where used:**
- All application code (`MainActivity.kt`, `QuizActivity.kt`, etc.)
- Null-safe type system prevents crashes
- Extension functions for cleaner code
- Coroutines for async operations (future)

**Files:**
- `MainActivity.kt` - Home screen
- `ARScanActivity.kt` - Camera scanning
- `QuizActivity.kt` - Quiz functionality
- `ProgressActivity.kt` - Progress tracking
- `PDFHelper.kt` - PDF processing
- `OCRHelper.kt` - Text recognition

---

### Android SDK 34
**What it is:** Android development platform API level 34  
**Where used:**
- Target SDK configuration
- Latest Android features access
- Modern API support
- Security and performance optimizations

**Configuration:**
- `compileSdk 34` in `build.gradle`
- `targetSdk 34` for latest features
- `minSdk 28` (Android 9.0+) for compatibility

---

### Material Design 3
**What it is:** Google's latest design system  
**Where used:**
- `MaterialCardView` - Feature buttons on home screen
- `MaterialButton` - Action buttons
- `MaterialToolbar` - App headers
- `LinearProgressIndicator` - Progress bars
- `Chip` - Tags and labels

**Visual Components:**
- Gradient backgrounds
- Ripple effects on buttons
- Card elevation and shadows
- Modern color palette (Purple theme)

**Files:**
- `activity_main.xml` - Home screen layout
- `activity_quiz.xml` - Quiz screen layout
- `activity_progress.xml` - Progress screen layout

---

### ViewBinding
**What it is:** Type-safe view access (replaces findViewById)  
**Where used:**
- All activity layouts
- Type-safe view references
- Compile-time null safety
- Better IDE support

**Configuration:**
```gradle
buildFeatures {
    viewBinding true
}
```

---

## 2. **UI & Animation**

### ObjectAnimator
**What it is:** Android animation framework  
**Where used:**
- Logo fade-in and scale animation
- Button entry animations (staggered)
- Smooth transitions between screens
- Button press feedback (scale animation)

**Example (MainActivity.kt):**
```kotlin
ObjectAnimator.ofFloat(logoContainer, "alpha", 0f, 1f).apply {
    duration = 800
    startDelay = 200
    start()
}
```

**Animations:**
- Alpha fade (0 → 1)
- Scale animations (0.5 → 1.0)
- Translation (slide up from bottom)
- DecelerateInterpolator for smooth motion

---

### ConstraintLayout
**What it is:** Flexible layout manager  
**Where used:**
- All activity layouts
- Responsive design
- Complex UI arrangements
- Better performance than nested layouts

---

## 3. **Camera & Image Processing**

### CameraX
**What it is:** Modern Android camera API  
**Where used:**
- `ARScanActivity.kt` - Live camera preview
- Image capture functionality
- Camera lifecycle management
- Preview display

**Components:**
- `PreviewView` - Camera preview widget
- `ImageCapture` - Capture images
- `CameraSelector` - Front/back camera selection
- `ProcessCameraProvider` - Camera management

**Configuration:**
- Portrait orientation
- Real-time preview
- Image quality optimization

---

### ML Kit Text Recognition
**What it is:** Google's OCR (Optical Character Recognition)  
**Where used:**
- `OCRHelper.kt` - Text extraction from images
- Recognize text from scanned textbook pages
- Extract keywords for topic detection
- Text-to-data conversion

**Features:**
- On-device processing
- Fast and accurate
- Supports multiple languages
- Works offline

**Process:**
1. Capture image from camera
2. ML Kit processes image
3. Extract text and keywords
4. Detect educational topic
5. Trigger AR visualization (future)

---

## 4. **PDF Processing**

### PDFBox-Android
**What it is:** PDF text extraction library  
**Where used:**
- `PDFHelper.kt` - Extract text from PDFs
- Parse PDF structure
- Extract paragraphs, headings, tables
- Text normalization

**Features:**
- Extract text from any PDF
- Handle multi-page documents
- Process tables and structured content
- Error handling for corrupted PDFs

**Process:**
1. User selects PDF file
2. PDFBox loads PDF
3. Extract text content
4. Clean and normalize text
5. Send to AI for question generation

---

### Activity Result API
**What it is:** Modern file picker (replaces deprecated startActivityForResult)  
**Where used:**
- `MainActivity.kt` - PDF file selection
- Modern file picker integration
- URI permission handling
- Persistent file access

**Implementation:**
```kotlin
private val pdfPickerLauncher = registerForActivityResult(
    ActivityResultContracts.StartActivityForResult()
) { result ->
    // Handle selected PDF
}
```

---

## 5. **AI Integration**

### OpenAI API (GPT-4)
**What it is:** Large language model for AI content generation  
**Where used:**
- `AIQuestionGenerator.kt` - Generate quiz questions
- Convert PDF text → quiz questions
- Universal topic support
- Intelligent question generation

**Process:**
1. Extract text from PDF
2. Send to OpenAI API with prompt
3. Receive generated questions in JSON format
4. Validate and store questions
5. Fallback to local generation if API fails

**Features:**
- Generates 3-5 multiple-choice questions
- Creates relevant distractors
- Works with ANY educational topic
- Handles retry logic and error cases

**Security:**
- API key stored in `local.properties`
- Accessed via `BuildConfig`
- Not committed to git
- `ApiKeyManager.kt` for secure access

---

## 6. **Database & Storage**

### Firebase Firestore
**What it is:** Google's cloud NoSQL database  
**Where used:**
- `FirestoreHelper.kt` - Database operations
- Store quiz questions
- Save quiz results
- Track user progress
- Store learning history

**Collections:**
- `topics` - Educational topics and content
- `quizzes` - Generated quiz questions
- `results` - User quiz scores
- `progress` - Learning statistics

**Features:**
- Real-time synchronization
- Offline support
- Automatic scaling
- Secure data access

---

### Firebase Storage (Future)
**What it is:** Cloud file storage  
**Where used:**
- Store uploaded PDFs (future)
- Cache 3D model assets (future)
- User-generated content (future)

---

## 7. **AR & 3D Visualization**

### ARCore SDK
**What it is:** Google's AR framework  
**Where used:**
- `ARViewerActivity.kt` - AR scene rendering
- Plane detection (future)
- 3D model placement (future)
- Motion tracking (future)

**Configuration:**
```xml
<meta-data
    android:name="com.google.ar.core"
    android:value="required" />
```

**Features:**
- Real-world tracking
- Environmental understanding
- Light estimation
- Plane detection

---

### Unity Integration (Planned)
**What it is:** Game engine for AR visualization  
**Where used:**
- `ARBridge.kt` - Unity-Android bridge (prepared)
- 3D model rendering
- AR visualization of educational content
- Interactive 3D model manipulation

**Status:** Foundation prepared, full integration pending

---

## 8. **Supporting Libraries**

### AndroidX Libraries
**What they are:** Android extension libraries  
**Where used:**
- `androidx.core:core-ktx` - Kotlin extensions
- `androidx.appcompat:appcompat` - App compatibility
- `androidx.activity:activity-ktx` - Activity extensions
- `androidx.constraintlayout` - Layout manager

---

### Text-to-Speech Helper (Future)
**What it is:** Voice narration  
**Where used:**
- `TextToSpeechHelper.kt` (prepared)
- Narrate quiz questions
- Read educational content aloud
- Accessibility features

---

## 📋 Technology Usage Map

| Technology | Primary Use | File Location |
|------------|-------------|---------------|
| **Kotlin** | All app code | All `.kt` files |
| **Material Design 3** | UI components | All layout XML files |
| **CameraX** | Camera preview | `ARScanActivity.kt` |
| **ML Kit** | OCR text recognition | `OCRHelper.kt` |
| **PDFBox** | PDF text extraction | `PDFHelper.kt` |
| **OpenAI API** | Quiz generation | `AIQuestionGenerator.kt` |
| **Firebase Firestore** | Data storage | `FirestoreHelper.kt` |
| **ARCore** | AR visualization | `ARViewerActivity.kt` |
| **ObjectAnimator** | UI animations | `MainActivity.kt` |
| **ViewBinding** | View access | All activities |

---

## 🎯 Key Architecture Points

### Component Structure:
```
Activities:
├── MainActivity (Home)
├── ARScanActivity (Camera + OCR)
├── QuizActivity (Quiz Mode)
├── ProgressActivity (Progress Tracking)
└── ARViewerActivity (AR Visualization)

Helpers:
├── PDFHelper (PDF Processing)
├── OCRHelper (Text Recognition)
├── AIQuestionGenerator (AI Questions)
├── FirestoreHelper (Database)
└── ApiKeyManager (Security)
```

### Data Flow:
1. **PDF Upload** → PDFBox → OpenAI → Firestore → QuizActivity
2. **Camera Scan** → CameraX → ML Kit → OCRHelper → Topic Detection
3. **Quiz** → Firestore → QuizActivity → Results → Firestore
4. **Progress** → Firestore → ProgressActivity → Display Stats

---

## 🎨 UI/UX Features

### Modern Design:
- Gradient backgrounds
- Material Design 3 components
- Smooth animations
- Ripple effects
- Card-based layouts
- Purple theme throughout

### User Experience:
- Intuitive navigation
- Clear visual feedback
- Loading states
- Error handling
- Smooth transitions
- Responsive design

---

**This comprehensive tech stack enables ARClass to deliver a powerful, modern educational Android app!** 🚀

