import { getJobQueue } from './redis.js';

const inMemoryQueue = [];

export async function addJob(jobData) {
  const queue = getJobQueue();
  
  if (queue) {
    // Use Bull queue if Redis is available
    await queue.add('process-pdf', jobData);
    console.log(`✅ Job ${jobData.jobId} added to queue`);
  } else {
    // Fallback to in-memory queue
    inMemoryQueue.push({
      data: jobData,
      id: jobData.jobId,
      timestamp: Date.now()
    });
    console.log(`✅ Job ${jobData.jobId} added to in-memory queue`);
    console.log('⚠️  Note: Python worker should poll /api/queue/pop endpoint or use Redis for production');
  }
}

export function getInMemoryQueue() {
  return inMemoryQueue;
}

export function removeFromInMemoryQueue(jobId) {
  const index = inMemoryQueue.findIndex(job => job.data.jobId === jobId);
  if (index > -1) {
    inMemoryQueue.splice(index, 1);
    return true;
  }
  return false;
}

