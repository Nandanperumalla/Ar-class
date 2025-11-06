import { getJobRecord } from '../db/models.js';

/**
 * Get scene graph for a completed job
 */
export async function sceneGraph(req, res, next) {
  try {
    const { jobId } = req.params;
    
    const job = await getJobRecord(jobId);
    
    if (!job) {
      return res.status(404).json({ error: 'Job not found' });
    }
    
    if (!job.sceneGraph) {
      return res.status(404).json({ error: 'Scene graph not available yet' });
    }
    
    res.json({
      sceneGraph: job.sceneGraph,
      checklist: job.checklist || [],
      status: job.status,
      jobId: job.jobId
    });
  } catch (error) {
    console.error('Error fetching scene graph:', error);
    next(error);
  }
}
