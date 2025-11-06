import express from 'express';
import cors from 'cors';
import dotenv from 'dotenv';
import multer from 'multer';
import path from 'path';
import { fileURLToPath } from 'url';
import { dirname } from 'path';
import { uploadPDF } from './routes/upload.js';
import { jobStatus, updateJobProgress, completeJob, failJob } from './routes/jobs.js';
import { sceneGraph } from './routes/sceneGraph.js';
import { getNextJob } from './routes/queue.js';
import { initializeDatabase } from './db/connection.js';
import { initializeRedis } from './queue/redis.js';
import { initializeS3 } from './storage/s3.js';

dotenv.config();

const __filename = fileURLToPath(import.meta.url);
const __dirname = dirname(__filename);

const app = express();
const PORT = process.env.PORT || 3001;

// Middleware
app.use(cors({
  origin: process.env.FRONTEND_URL || 'http://localhost:5173',
  credentials: true
}));
app.use(express.json());
app.use(express.urlencoded({ extended: true }));

// File upload configuration
const storage = multer.diskStorage({
  destination: (req, file, cb) => {
    cb(null, path.join(__dirname, 'uploads/'));
  },
  filename: (req, file, cb) => {
    const uniqueSuffix = Date.now() + '-' + Math.round(Math.random() * 1E9);
    cb(null, `${uniqueSuffix}-${file.originalname}`);
  }
});

const upload = multer({
  storage: storage,
  limits: { fileSize: 50 * 1024 * 1024 }, // 50MB limit
  fileFilter: (req, file, cb) => {
    if (file.mimetype === 'application/pdf') {
      cb(null, true);
    } else {
      cb(new Error('Only PDF files are allowed'), false);
    }
  }
});

// Initialize services
async function initializeServices() {
  try {
    await initializeDatabase();
    await initializeRedis();
    await initializeS3();
    console.log('✅ All services initialized');
  } catch (error) {
    console.error('❌ Failed to initialize services:', error);
    process.exit(1);
  }
}

// Routes
app.post('/api/upload-pdf', upload.single('pdf'), uploadPDF);
app.get('/api/jobs/:jobId', jobStatus);
app.get('/api/scene-graph/:jobId', sceneGraph);
app.patch('/api/jobs/:jobId/progress', updateJobProgress);
app.post('/api/jobs/:jobId/complete', completeJob);
app.post('/api/jobs/:jobId/fail', failJob);
app.get('/api/queue/pop', getNextJob);

// Health check
app.get('/api/health', (req, res) => {
  res.json({ status: 'ok', timestamp: new Date().toISOString() });
});

// Error handling middleware
app.use((error, req, res, next) => {
  console.error('Error:', error);
  res.status(error.status || 500).json({
    error: error.message || 'Internal server error'
  });
});

// Start server
initializeServices().then(() => {
  app.listen(PORT, () => {
    console.log(`🚀 Server running on http://localhost:${PORT}`);
    console.log(`📁 Upload directory: ${path.join(__dirname, 'uploads/')}`);
  });
}).catch(err => {
  console.error('Failed to start server:', err);
  process.exit(1);
});

