import { getJobRecord, updateJobRecord } from '../db/models.js';

export async function jobStatus(req, res, next) {
  try {
    const { jobId } = req.params;
    
    const job = await getJobRecord(jobId);
    
    if (!job) {
      return res.status(404).json({ error: 'Job not found' });
    }

    res.json({
      jobId: job.jobId,
      status: job.status,
      progress: job.progress,
      sceneGraph: job.sceneGraph || null,
      checklist: job.checklist || null,
      error: job.error || null,
      createdAt: job.createdAt,
      completedAt: job.completedAt
    });
  } catch (error) {
    console.error('Job status error:', error);
    next(error);
  }
}

export async function updateJobProgress(req, res, next) {
  try {
    const { jobId } = req.params;
    const { stage, percentage, message } = req.body;

    const updated = await updateJobRecord(jobId, {
      progress: { stage, percentage, message },
      status: stage === 'completed' ? 'completed' : stage === 'failed' ? 'failed' : 'processing'
    });

    if (!updated) {
      return res.status(404).json({ error: 'Job not found' });
    }

    // Emit progress update via Socket.IO if available
    if (req.app.get('io')) {
      req.app.get('io').emit('job-progress', {
        jobId,
        progress: updated.progress
      });
    }

    res.json({ success: true, progress: updated.progress });
  } catch (error) {
    console.error('Update progress error:', error);
    next(error);
  }
}

export async function completeJob(req, res, next) {
  try {
    const { jobId } = req.params;
    const { sceneGraph, checklist, status } = req.body;

    const updated = await updateJobRecord(jobId, {
      sceneGraph,
      checklist,
      status: status || 'completed',
      progress: {
        stage: 'completed',
        percentage: 100,
        message: 'Processing complete!'
      },
      completedAt: new Date()
    });

    if (!updated) {
      return res.status(404).json({ error: 'Job not found' });
    }

    // Emit completion event
    if (req.app.get('io')) {
      req.app.get('io').emit('job-completed', {
        jobId,
        status: 'completed'
      });
    }

    res.json({ success: true, jobId, status: 'completed' });
  } catch (error) {
    console.error('Complete job error:', error);
    next(error);
  }
}

export async function failJob(req, res, next) {
  try {
    const { jobId } = req.params;
    const { error: errorMessage } = req.body;

    const updated = await updateJobRecord(jobId, {
      status: 'failed',
      error: errorMessage,
      progress: {
        stage: 'failed',
        percentage: 0,
        message: `Processing failed: ${errorMessage}`
      }
    });

    if (!updated) {
      return res.status(404).json({ error: 'Job not found' });
    }

    // Emit failure event
    if (req.app.get('io')) {
      req.app.get('io').emit('job-failed', {
        jobId,
        error: errorMessage
      });
    }

    res.json({ success: true, jobId, status: 'failed' });
  } catch (error) {
    console.error('Fail job error:', error);
    next(error);
  }
}

