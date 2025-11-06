import { getInMemoryQueue, removeFromInMemoryQueue } from '../queue/jobQueue.js';
import { getJobQueue } from '../queue/redis.js';

export async function getNextJob(req, res, next) {
  try {
    const queue = getJobQueue();
    
    if (queue) {
      // Use Bull queue if Redis is available
      // Note: For Bull queue, jobs are processed automatically by workers
      // This endpoint is mainly for in-memory queue polling
      res.status(204).json({ message: 'Use Bull queue workers instead' });
      return;
    }
    
    // Fallback to in-memory queue
    const inMemoryQueue = getInMemoryQueue();
    if (inMemoryQueue.length > 0) {
      const job = inMemoryQueue[0];
      const jobData = {
        jobId: job.data.jobId,
        pdfPath: job.data.pdfPath,
        originalFilename: job.data.originalFilename || 'document.pdf'
      };
      removeFromInMemoryQueue(job.data.jobId);
      return res.json(jobData);
    }
    
    res.status(204).json({ message: 'No jobs available' });
  } catch (error) {
    console.error('Get next job error:', error);
    next(error);
  }
}

