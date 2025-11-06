import mongoose from 'mongoose';

// Job schema
const jobSchema = new mongoose.Schema({
  jobId: { type: String, required: true, unique: true, index: true },
  status: {
    type: String,
    enum: ['queued', 'processing', 'parsing', 'generating', 'completed', 'failed'],
    default: 'queued'
  },
  originalFilename: String,
  pdfPath: String,
  localPath: String,
  progress: {
    stage: String,
    percentage: Number,
    message: String
  },
  sceneGraph: mongoose.Schema.Types.Mixed,
  checklist: mongoose.Schema.Types.Mixed,
  error: String,
  createdAt: { type: Date, default: Date.now },
  completedAt: Date
}, {
  timestamps: true
});

const Job = mongoose.models.Job || mongoose.model('Job', jobSchema);

// In-memory fallback for development
const memoryStore = new Map();

async function createJobRecord(data) {
  if (mongoose.connection.readyState === 1) {
    try {
      const job = new Job(data);
      await job.save();
      return job.toObject();
    } catch (error) {
      console.error('Database error, using memory store:', error.message);
    }
  }
  
  // Fallback to memory store
  const job = { ...data, _id: data.jobId };
  memoryStore.set(data.jobId, job);
  return job;
}

async function getJobRecord(jobId) {
  if (mongoose.connection.readyState === 1) {
    try {
      const job = await Job.findOne({ jobId });
      if (job) return job.toObject();
    } catch (error) {
      console.error('Database error, using memory store:', error.message);
    }
  }
  
  // Fallback to memory store
  return memoryStore.get(jobId) || null;
}

async function updateJobRecord(jobId, updates) {
  if (mongoose.connection.readyState === 1) {
    try {
      const job = await Job.findOneAndUpdate(
        { jobId },
        { $set: updates },
        { new: true }
      );
      if (job) return job.toObject();
    } catch (error) {
      console.error('Database error, using memory store:', error.message);
    }
  }
  
  // Fallback to memory store
  const existing = memoryStore.get(jobId);
  if (existing) {
    const updated = { ...existing, ...updates };
    memoryStore.set(jobId, updated);
    return updated;
  }
  return null;
}

export { createJobRecord, getJobRecord, updateJobRecord, Job };

