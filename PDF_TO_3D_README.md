# PDF → Interactive 3D Animation Generator

This document explains how to set up and run the PDF to 3D Animation pipeline for ARClass.

## Overview

The pipeline converts uploaded PDFs into interactive 3D animated scenes with synchronized narration. The system consists of:

1. **Backend API** (Node.js + Express) - Handles PDF uploads, job management, and API endpoints
2. **Python Worker** - Processes PDFs, extracts content, and generates scene graphs using OpenAI
3. **Frontend** (React + Vite) - Web interface for uploading PDFs and viewing 3D scenes
4. **3D Renderer** (React Three Fiber) - Interactive WebGL scene with animations and TTS

## Architecture

```
User Uploads PDF
    ↓
Backend API (/api/upload-pdf)
    ↓
Queue Job
    ↓
Python Worker
    ├─ Extract PDF Structure
    ├─ Call OpenAI API
    ├─ Generate Scene Graph JSON
    └─ Save to Database
    ↓
Frontend Polls Status
    ↓
Load Scene Graph
    ↓
Render 3D Scene with React Three Fiber
```

## Prerequisites

- **Node.js** 18+ and npm
- **Python** 3.9+
- **OpenAI API Key** (for scene graph generation)
- **MongoDB** (optional, uses in-memory fallback if not available)
- **Redis** (optional, uses in-memory queue if not available)
- **S3-compatible storage** (optional, uses local storage if not configured)

## Quick Start

### 1. Backend Setup

```bash
cd backend
npm install
cp .env.example .env
# Edit .env with your configuration
npm start
```

Backend will run on `http://localhost:3001`

### 2. Python Worker Setup

```bash
cd python-worker
pip install -r requirements.txt
cp .env.example .env
# Edit .env and add your OPENAI_API_KEY
python worker_server.py
```

Worker will run on `http://localhost:8000`

### 3. Frontend Setup

```bash
cd frontend
npm install
npm run dev
```

Frontend will run on `http://localhost:5173`

## Environment Variables

### Backend (.env)

```bash
PORT=3001
FRONTEND_URL=http://localhost:5173
MONGODB_URI=mongodb://localhost:27017/arclass  # Optional
REDIS_URL=redis://localhost:6379  # Optional

# S3 Configuration (Optional)
AWS_ACCESS_KEY_ID=your_key
AWS_SECRET_ACCESS_KEY=your_secret
AWS_REGION=us-east-1
S3_BUCKET_NAME=arclass-assets
S3_ENDPOINT=  # For S3-compatible services
```

### Python Worker (.env)

```bash
OPENAI_API_KEY=sk-your-openai-api-key
OPENAI_MODEL=gpt-4-turbo-preview
BACKEND_URL=http://localhost:3001
WORKER_PORT=8000
```

## Usage

### Upload a PDF

1. Open `http://localhost:5173` in your browser
2. Click "Select PDF" and choose a PDF file
3. Click "Upload & Process"
4. Wait for processing (progress shown in UI)
5. Once complete, click "View 3D Scene"

### View 3D Scene

- **Play/Pause**: Control animation playback
- **Step Forward/Backward**: Navigate through animation
- **Progress Slider**: Jump to specific time
- **Show PDF**: Toggle sidebar to view original PDF content
- **View in AR**: Opens AR view (placeholder for Unity integration)

### Checklist Screen

- View all facts/concepts from the PDF
- See which facts are covered in the animation
- Click "View in Scene" to jump to relevant time
- Click "Regenerate" if facts are missing

### Editor Screen

- Edit node positions, rotations, scales
- Edit narration text and timings
- Regenerate individual scenes

## Testing with Sample PDF

### Water Cycle Example

1. Create a PDF with water cycle content (or use the example in `examples/`)
2. Upload the PDF
3. The system should generate a scene with:
   - Sun (top)
   - Ocean (bottom)
   - Water drops rising (evaporation)
   - Cloud forming (condensation)
   - Rain falling (precipitation)
   - Synchronized narration explaining each step

### Expected Output

The scene graph JSON should include:
- **Nodes**: sun, ocean, water_drop, cloud
- **Actions**: show, animate (water rising/falling)
- **Camera Path**: Smooth movement focusing on different stages
- **Narration**: 5-6 narration segments with timings
- **Checklist**: 6+ facts about the water cycle with time anchors

## File Structure

```
ar-app/
├── backend/
│   ├── routes/
│   │   ├── upload.js        # PDF upload endpoint
│   │   ├── jobs.js          # Job status and updates
│   │   └── sceneGraph.js    # Scene graph retrieval
│   ├── db/
│   │   ├── connection.js    # MongoDB connection
│   │   └── models.js        # Job data models
│   ├── queue/
│   │   ├── redis.js         # Redis queue setup
│   │   └── jobQueue.js       # Job queue management
│   ├── storage/
│   │   └── s3.js            # S3 file storage
│   └── server.js           # Main server file
│
├── python-worker/
│   ├── process_pdf_job.py  # Main PDF processing logic
│   ├── worker_server.py     # Flask server for worker
│   └── requirements.txt    # Python dependencies
│
├── frontend/
│   ├── src/
│   │   ├── screens/
│   │   │   ├── UploadScreen.jsx
│   │   │   ├── ScenePreview.jsx
│   │   │   ├── ChecklistScreen.jsx
│   │   │   └── EditorScreen.jsx
│   │   ├── components/
│   │   │   ├── SceneRenderer.jsx
│   │   │   ├── SceneManager.jsx
│   │   │   └── SceneControls.jsx
│   │   └── assets/
│   │       └── assetResolver.js  # Asset loading system
│   └── package.json
│
└── examples/
    ├── openai_prompts.md    # Example prompts
    └── sample_scene_graph.json  # Sample output
```

## API Endpoints

### POST /api/upload-pdf
Upload a PDF file for processing.

**Request**: multipart/form-data with `pdf` field

**Response**:
```json
{
  "jobId": "uuid",
  "status": "queued",
  "progress": {
    "stage": "uploaded",
    "percentage": 10,
    "message": "PDF uploaded successfully"
  }
}
```

### GET /api/jobs/:jobId
Get job status and progress.

**Response**:
```json
{
  "jobId": "uuid",
  "status": "processing",
  "progress": {
    "stage": "generating",
    "percentage": 60,
    "message": "Generating 3D scene graph..."
  },
  "sceneGraph": null,
  "checklist": null
}
```

### GET /api/scene-graph/:jobId
Get completed scene graph.

**Response**:
```json
{
  "jobId": "uuid",
  "sceneGraph": { ... },
  "checklist": [ ... ]
}
```

### PATCH /api/jobs/:jobId/progress
Update job progress (called by Python worker).

### POST /api/jobs/:jobId/complete
Mark job as complete (called by Python worker).

### POST /api/jobs/:jobId/fail
Mark job as failed (called by Python worker).

## Scene Graph JSON Schema

See `examples/sample_scene_graph.json` for a complete example.

**Required Fields**:
- `nodes`: Array of 3D objects, lights, text labels
- `actions`: Array of animations (show, hide, animate, transform)
- `camera`: Camera path with position and target over time
- `narration`: Array of narration segments with text and timings
- `duration`: Total scene duration in seconds

## Asset System

The asset resolver maps asset names to 3D models:

- **GLTF Models**: If available in `/assets/models/`
- **Procedural Assets**: Automatically generated if model not found
  - Spheres for drops/balls
  - Clouds (multiple spheres)
  - Planes for ground/water
  - Boxes as fallback

Common asset names:
- `water_drop`, `cloud`, `sun`, `earth_planet`
- `cell`, `molecule`, `atom`, `electron`
- `heart`, `organ`, `planet`, `star`

## Troubleshooting

### PDF Upload Fails
- Check file size (max 50MB)
- Verify file is a valid PDF
- Check backend logs for errors

### Scene Graph Generation Fails
- Verify OpenAI API key is set correctly
- Check API quota/limits
- Review Python worker logs
- Try with simpler PDF content

### 3D Scene Doesn't Render
- Open browser console for errors
- Verify scene graph JSON is valid
- Check asset loading errors
- Ensure WebGL is supported in browser

### Jobs Stay in "Queued" Status
- Verify Python worker is running
- Check worker can connect to backend
- Review job queue (Redis or in-memory)

## Production Deployment

### Replace Development Services

1. **Database**: Use MongoDB Atlas or production MongoDB instance
2. **Queue**: Use Redis Cloud or production Redis
3. **Storage**: Configure AWS S3 or compatible storage
4. **Environment**: Set `NODE_ENV=production` and configure all env variables

### Scaling

- Run multiple Python workers for parallel processing
- Use Redis pub/sub for job distribution
- Store PDFs and assets in S3/CDN
- Use MongoDB indexes on `jobId` for fast lookups

### Security

- Add authentication to API endpoints
- Validate file uploads server-side
- Rate limit upload endpoints
- Sanitize OpenAI responses
- Use HTTPS in production

## Integration with Android App

To integrate with the existing ARClass Android app:

1. Add web view for 3D scene preview
2. Or use Unity WebGL build embedded in Android
3. Or render 3D scene natively using Android graphics APIs
4. Share scene graph JSON between web and Android

## Next Steps

- [ ] Add MP4 export using Blender headless rendering
- [ ] Implement Unity AR view integration
- [ ] Add user authentication
- [ ] Improve asset library with more 3D models
- [ ] Add scene graph validation unit tests
- [ ] Implement PDF text mapping to scene nodes
- [ ] Add scene editing and regeneration features

## Support

For issues or questions:
1. Check logs in backend, Python worker, and browser console
2. Review example prompts and scene graph structure
3. Test with simple PDF first
4. Verify all environment variables are set correctly

