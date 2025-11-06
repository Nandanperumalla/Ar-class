import { v4 as uuidv4 } from 'uuid';
import { addJob } from '../queue/jobQueue.js';
import { uploadToS3 } from '../storage/s3.js';
import { createJobRecord } from '../db/models.js';
import path from 'path';
import fs from 'fs/promises';

export async function uploadPDF(req, res, next) {
  try {
    if (!req.file) {
      return res.status(400).json({ error: 'No PDF file uploaded' });
    }

    const jobId = uuidv4();
    const pdfPath = req.file.path;
    const originalFilename = req.file.originalname;

    // Upload PDF to S3
    let s3Url;
    try {
      s3Url = await uploadToS3(pdfPath, `pdfs/${jobId}/${originalFilename}`);
      console.log(`✅ PDF uploaded to S3: ${s3Url}`);
    } catch (s3Error) {
      console.warn('⚠️ S3 upload failed, using local storage:', s3Error.message);
      s3Url = `/uploads/${path.basename(pdfPath)}`;
    }

    // Create job record in database
    const jobRecord = await createJobRecord({
      jobId,
      status: 'queued',
      originalFilename,
      pdfPath: s3Url,
      localPath: pdfPath,
      createdAt: new Date(),
      progress: {
        stage: 'uploaded',
        percentage: 10,
        message: 'PDF uploaded successfully'
      }
    });

    // Add job to processing queue
    await addJob({
      jobId,
      pdfPath: pdfPath,
      s3Url: s3Url,
      originalFilename
    });

    // Trigger Python worker if available (optional, worker can also poll)
    const workerUrl = process.env.PYTHON_WORKER_URL || 'http://localhost:8000';
    try {
      await fetch(`${workerUrl}/api/process-job`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          jobId,
          pdfPath: pdfPath,
          originalFilename
        })
      }).catch(() => {
        // Worker might not be running, that's okay - polling will handle it
        console.log('Python worker not available, will use polling');
      });
    } catch (error) {
      // Worker might not be running, that's okay
      console.log('Python worker not available, will use polling');
    }

    // Emit job creation event via Socket.IO if available
    if (req.app.get('io')) {
      req.app.get('io').emit('job-created', {
        jobId,
        status: 'queued',
        progress: jobRecord.progress
      });
    }

    res.status(202).json({
      jobId,
      status: 'queued',
      message: 'PDF uploaded and queued for processing',
      progress: jobRecord.progress
    });
  } catch (error) {
    console.error('Upload error:', error);
    next(error);
  }
}

