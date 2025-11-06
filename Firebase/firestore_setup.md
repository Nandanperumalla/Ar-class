# Firebase Firestore Setup Guide

## Step 1: Create Firebase Project
1. Go to https://console.firebase.google.com
2. Click "Add Project"
3. Name it "ARClass" (or your preferred name)
4. Enable Google Analytics (optional)

## Step 2: Create Firestore Database
1. In Firebase Console, go to "Firestore Database"
2. Click "Create Database"
3. Start in **Production mode** (or Test mode for development)
4. Select a location for your database

## Step 3: Import Firestore Rules
1. Go to Firestore Database → Rules
2. Copy contents from `firestore.rules` file
3. Paste and click "Publish"

## Step 4: Add Sample Data

### Method 1: Using Firebase Console UI
1. Go to Firestore Database → Data
2. Click "Start Collection"
3. Collection ID: `topics`
4. Add documents with IDs:
   - `solar_system`
   - `human_heart`
   - `atom`

5. For each document, add fields:
   - `title` (string)
   - `description` (string)
   - `model_path` (string)
   - `quiz` (array of maps)

### Method 2: Using Firebase CLI
```bash
# Install Firebase CLI
npm install -g firebase-tools

# Login
firebase login

# Initialize Firestore
firebase init firestore

# Import data
firebase firestore:import sample_data.json
```

## Step 5: Configure Android App
1. In Firebase Console → Project Settings → Your Apps
2. Click "Add App" → Android
3. Package name: `com.arclass.app`
4. Download `google-services.json`
5. Place in `AndroidApp/app/` folder

## Sample Document Structure

### Collection: `topics`
Document: `solar_system`
```json
{
  "title": "Solar System",
  "description": "The solar system consists of...",
  "model_path": "models/solar_system.glb",
  "quiz": [
    {
      "question": "How many planets are in our solar system?",
      "options": ["7", "8", "9", "10"],
      "answer": 1
    }
  ]
}
```

### Collection: `quiz_results`
Documents are auto-generated when students take quizzes:
```json
{
  "topic_id": "solar_system",
  "score": 3,
  "total_questions": 4,
  "percentage": 75,
  "timestamp": 1234567890
}
```

## Security Rules
The provided `firestore.rules` allows:
- Public read access to topics (for demo)
- Authenticated write access to topics
- Public create access to quiz_results
- Authenticated update/delete access to quiz_results

For production, implement proper user authentication!

