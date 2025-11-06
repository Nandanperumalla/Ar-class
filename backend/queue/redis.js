import { Queue } from 'bull';
import redis from 'redis';

let redisClient = null;
let jobQueue = null;

export async function initializeRedis() {
  const redisUrl = process.env.REDIS_URL || 'redis://localhost:6379';
  
  try {
    redisClient = redis.createClient({ url: redisUrl });
    await redisClient.connect();
    console.log('✅ Redis connected');
    
    jobQueue = new Queue('pdf-processing', {
      redis: { url: redisUrl },
      defaultJobOptions: {
        removeOnComplete: 100,
        removeOnFail: 500,
        attempts: 3,
        backoff: {
          type: 'exponential',
          delay: 2000
        }
      }
    });
    
    console.log('✅ Job queue initialized');
  } catch (error) {
    console.warn('⚠️ Redis connection failed, using in-memory queue:', error.message);
    // In-memory fallback will be handled by jobQueue.js
  }
}

export function getRedisClient() {
  return redisClient;
}

export function getJobQueue() {
  return jobQueue;
}

