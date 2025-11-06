import { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import axios from 'axios';
import './ChecklistScreen.css';

const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:3001';

export default function ChecklistScreen() {
  const { jobId } = useParams();
  const navigate = useNavigate();
  const [checklist, setChecklist] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    loadChecklist();
  }, [jobId]);

  const loadChecklist = async () => {
    try {
      const response = await axios.get(`${API_URL}/api/scene-graph/${jobId}`);
      setChecklist(response.data.checklist || []);
      setLoading(false);
    } catch (err) {
      console.error('Failed to load checklist:', err);
      setError('Failed to load checklist.');
      setLoading(false);
    }
  };

  const handleRegenerate = () => {
    // Placeholder for regeneration functionality
    alert('Regeneration will be implemented to re-run scene graph generation');
  };

  if (loading) {
    return (
      <div className="checklist-screen loading">
        <div className="spinner" />
        <p>Loading checklist...</p>
      </div>
    );
  }

  if (error) {
    return (
      <div className="checklist-screen error">
        <p>{error}</p>
        <button onClick={() => navigate('/')} className="btn btn-primary">
          Go Back
        </button>
      </div>
    );
  }

  const coveredCount = checklist.filter(item => item.covered).length;
  const totalCount = checklist.length;
  const coveragePercentage = totalCount > 0 ? Math.round((coveredCount / totalCount) * 100) : 0;

  return (
    <div className="checklist-screen">
      <div className="checklist-header">
        <button onClick={() => navigate(-1)} className="btn-back">
          ← Back
        </button>
        <h1>QA Checklist</h1>
        <div className="coverage-stats">
          <span className="coverage-badge">
            {coveragePercentage}% Coverage
          </span>
        </div>
      </div>

      <div className="checklist-content">
        <div className="checklist-summary">
          <p>
            {coveredCount} of {totalCount} facts are covered in the 3D animation.
          </p>
          {coveragePercentage < 100 && (
            <button onClick={handleRegenerate} className="btn btn-primary">
              Regenerate to Include Missing Facts
            </button>
          )}
        </div>

        <div className="checklist-items">
          {checklist.length === 0 ? (
            <div className="empty-state">
              <p>No checklist items available. The scene graph may not include a checklist.</p>
            </div>
          ) : (
            checklist.map((item, index) => (
              <div
                key={index}
                className={`checklist-item ${item.covered ? 'covered' : 'missing'}`}
              >
                <div className="checklist-item-header">
                  <span className="checklist-icon">
                    {item.covered ? '✅' : '❌'}
                  </span>
                  <span className="checklist-fact">{item.fact}</span>
                </div>
                {item.covered && (
                  <div className="checklist-details">
                    <span className="time-anchor">
                      Time: {item.timeAnchor?.toFixed(1)}s
                    </span>
                    {item.nodeId && (
                      <span className="node-id">Node: {item.nodeId}</span>
                    )}
                    {item.narrationIndex !== undefined && (
                      <button
                        onClick={() => navigate(`/scene/${jobId}?time=${item.timeAnchor}`)}
                        className="btn-link"
                      >
                        View in Scene
                      </button>
                    )}
                  </div>
                )}
              </div>
            ))
          )}
        </div>
      </div>
    </div>
  );
}

