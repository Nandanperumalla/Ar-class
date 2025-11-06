import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { motion } from 'framer-motion';
import './ChecklistScreen.css';

const BACKEND_URL = import.meta.env.VITE_BACKEND_URL || 'http://localhost:3001';

export default function EnhancedChecklistScreen() {
  const { jobId } = useParams();
  const navigate = useNavigate();
  
  const [checklist, setChecklist] = useState([]);
  const [sceneGraph, setSceneGraph] = useState(null);
  const [loading, setLoading] = useState(true);
  const [filter, setFilter] = useState('all'); // all, covered, missing

  useEffect(() => {
    loadChecklist();
  }, [jobId]);

  const loadChecklist = async () => {
    try {
      const response = await fetch(`${BACKEND_URL}/api/scene-graph/${jobId}`);
      const data = await response.json();
      
      setChecklist(data.checklist || []);
      setSceneGraph(data.sceneGraph);
    } catch (error) {
      console.error('Error loading checklist:', error);
    } finally {
      setLoading(false);
    }
  };

  const filteredChecklist = checklist.filter(item => {
    if (filter === 'covered') return item.covered;
    if (filter === 'missing') return !item.covered;
    return true;
  });

  const coverage = checklist.length > 0
    ? (checklist.filter(item => item.covered).length / checklist.length * 100).toFixed(1)
    : 0;

  if (loading) {
    return (
      <div className="checklist-loading">
        <div className="loading-spinner"></div>
        <p>Loading checklist...</p>
      </div>
    );
  }

  return (
    <div className="checklist-screen">
      <div className="checklist-container">
        {/* Header */}
        <motion.div
          className="checklist-header"
          initial={{ y: -20, opacity: 0 }}
          animate={{ y: 0, opacity: 1 }}
        >
          <div className="header-top">
            <button className="back-btn" onClick={() => navigate(`/scene/${jobId}`)}>
              ← Back to Scene
            </button>
            <h1>📋 Coverage Checklist</h1>
          </div>
          
          <div className="coverage-stats">
            <div className="stat-card">
              <div className="stat-value">{coverage}%</div>
              <div className="stat-label">Coverage</div>
            </div>
            <div className="stat-card">
              <div className="stat-value">{checklist.filter(item => item.covered).length}</div>
              <div className="stat-label">Covered Facts</div>
            </div>
            <div className="stat-card">
              <div className="stat-value">{checklist.filter(item => !item.covered).length}</div>
              <div className="stat-label">Missing Facts</div>
            </div>
            <div className="stat-card">
              <div className="stat-value">{checklist.length}</div>
              <div className="stat-label">Total Facts</div>
            </div>
          </div>

          {/* Filter Tabs */}
          <div className="filter-tabs">
            <button
              className={`filter-tab ${filter === 'all' ? 'active' : ''}`}
              onClick={() => setFilter('all')}
            >
              All ({checklist.length})
            </button>
            <button
              className={`filter-tab ${filter === 'covered' ? 'active' : ''}`}
              onClick={() => setFilter('covered')}
            >
              ✅ Covered ({checklist.filter(item => item.covered).length})
            </button>
            <button
              className={`filter-tab ${filter === 'missing' ? 'active' : ''}`}
              onClick={() => setFilter('missing')}
            >
              ❌ Missing ({checklist.filter(item => !item.covered).length})
            </button>
          </div>
        </motion.div>

        {/* Checklist Items */}
        <div className="checklist-items">
          {filteredChecklist.length === 0 ? (
            <div className="empty-state">
              <p>No items to display</p>
            </div>
          ) : (
            filteredChecklist.map((item, index) => (
              <motion.div
                key={index}
                className={`checklist-item ${item.covered ? 'covered' : 'missing'}`}
                initial={{ x: -20, opacity: 0 }}
                animate={{ x: 0, opacity: 1 }}
                transition={{ delay: index * 0.05 }}
              >
                <div className="item-status">
                  {item.covered ? (
                    <div className="status-icon covered-icon">✅</div>
                  ) : (
                    <div className="status-icon missing-icon">❌</div>
                  )}
                </div>
                
                <div className="item-content">
                  <p className="item-fact">{item.fact}</p>
                  
                  {item.covered && (
                    <div className="item-details">
                      <div className="detail-item">
                        <span className="detail-label">Time:</span>
                        <span className="detail-value">{formatTime(item.timeAnchor || 0)}</span>
                      </div>
                      {item.nodeId && (
                        <div className="detail-item">
                          <span className="detail-label">Visual Element:</span>
                          <span className="detail-value">{item.nodeId}</span>
                        </div>
                      )}
                      {item.importance && (
                        <div className="detail-item">
                          <span className="detail-label">Importance:</span>
                          <span className={`importance-badge ${item.importance}`}>
                            {item.importance}
                          </span>
                        </div>
                      )}
                    </div>
                  )}
                  
                  {!item.covered && (
                    <div className="missing-note">
                      This fact is not yet visualized in the scene. Consider regenerating with enhanced prompts.
                    </div>
                  )}
                </div>
                
                {item.covered && item.timeAnchor !== undefined && (
                  <button
                    className="jump-to-btn"
                    onClick={() => {
                      navigate(`/scene/${jobId}?time=${item.timeAnchor}`);
                    }}
                  >
                    Jump to {formatTime(item.timeAnchor)}
                  </button>
                )}
              </motion.div>
            ))
          )}
        </div>

        {/* Actions */}
        <div className="checklist-actions">
          <button
            className="btn-secondary"
            onClick={() => navigate(`/scene/${jobId}`)}
          >
            View 3D Scene
          </button>
          {checklist.filter(item => !item.covered).length > 0 && (
            <button
              className="btn-primary"
              onClick={() => navigate(`/editor/${jobId}`)}
            >
              Edit Scene
            </button>
          )}
        </div>
      </div>
    </div>
  );
}

function formatTime(seconds) {
  const mins = Math.floor(seconds / 60);
  const secs = Math.floor(seconds % 60);
  return `${mins}:${secs.toString().padStart(2, '0')}`;
}

