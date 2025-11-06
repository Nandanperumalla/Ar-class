# 🚀 How to Run the PDF → 3D Animation System

## ⚠️ Important: Directory Structure

You have **TWO different projects**:

1. **Android App** (`AndroidApp/`) - Kotlin Android app
2. **Frontend Web App** (`frontend/`) - React web app with 3D animations

---

## 📱 For Android App:

```bash
cd AndroidApp
# Build APK
./gradlew assembleDebug

# OR use Android Studio
```

---

## 🌐 For Frontend Web App (PDF to 3D):

### Option 1: Quick Start Script
```bash
cd "/Users/nandanp/Desktop/ar app"
./START_FRONTEND.sh
```

### Option 2: Manual Start
```bash
cd frontend
npm install        # First time only
npm run dev        # Start dev server
```

**Frontend will be at: `http://localhost:5173`**

---

## 🔧 Full System (All 3 Servers):

### Terminal 1 - Frontend:
```bash
cd frontend
npm run dev
# → http://localhost:5173
```

### Terminal 2 - Backend:
```bash
cd backend
npm install  # First time
npm start
# → http://localhost:3001
```

### Terminal 3 - Python Worker:
```bash
cd python-worker
pip install -r requirements.txt  # First time
python worker_server.py
# → http://localhost:8000
```

---

## ✅ Quick Check:

1. **Frontend running?** → Open `http://localhost:5173`
2. **Backend running?** → Check `http://localhost:3001/api/health`
3. **Worker running?** → Check `http://localhost:8000/api/health`

---

## 🎯 What You'll See:

1. **Upload Screen** - Beautiful gradient UI with drag & drop
2. **Processing** - Animated progress with stages
3. **3D Scene** - Interactive viewer with controls
4. **Checklist** - QA coverage display

---

## 🐛 Common Issues:

### "Missing script: dev"
- You're in the wrong directory
- Use `cd frontend` first

### "Port already in use"
- Stop other servers: `pkill -f "vite|node"`
- Or use different port: `npm run dev -- --port 3000`

### "Module not found"
- Run `npm install` in the `frontend` directory

---

**✅ Frontend server is currently RUNNING!**
Visit: http://localhost:5173
