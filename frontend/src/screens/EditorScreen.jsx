import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { motion } from 'framer-motion';
import './EditorScreen.css';

const BACKEND_URL = import.meta.env.VITE_BACKEND_URL || 'http://localhost:3001';

export default function EditorScreen() {
  const { jobId } = useParams();
  const navigate = useNavigate();
  
  const [sceneGraph, setSceneGraph] = useState(null);
  const [loading, setLoading] = useState(true);
  const [editingNode, setEditingNode] = useState(null);

  useEffect(() => {
    loadSceneGraph();
  }, [jobId]);

  const loadSceneGraph = async () => {
    try {
      const response = await fetch(`${BACKEND_URL}/api/scene-graph/${jobId}`);
      const data = await response.json();
      setSceneGraph(data.sceneGraph);
    } catch (error) {
      console.error('Error loading scene:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleSave = () => {
    // Save edited scene graph
    alert('Scene editing and regeneration feature coming soon!');
  };

  if (loading) {
    return <div className="loading">Loading editor...</div>;
  }

  return (
    <div className="editor-screen">
      <div className="editor-container">
        <div className="editor-header">
          <h1>✏️ Scene Editor</h1>
          <button className="btn-secondary" onClick={() => navigate(`/scene/${jobId}`)}>
            ← Back to Scene
          </button>
        </div>

        <div className="editor-content">
          <div className="editor-sidebar">
            <h3>Scene Nodes</h3>
            <div className="node-list">
              {sceneGraph?.nodes?.map((node, index) => (
                <div
                  key={node.id || index}
                  className={`node-item ${editingNode?.id === node.id ? 'active' : ''}`}
                  onClick={() => setEditingNode(node)}
                >
                  <div className="node-icon">
                    {node.type === 'model' ? '🎯' : node.type === 'primitive' ? '📦' : '💡'}
                  </div>
                  <div className="node-info">
                    <div className="node-name">{node.name || node.id}</div>
                    <div className="node-type">{node.type}</div>
                  </div>
                </div>
              ))}
            </div>
          </div>

          <div className="editor-main">
            {editingNode ? (
              <motion.div
                className="editor-panel"
                initial={{ opacity: 0, y: 20 }}
                animate={{ opacity: 1, y: 0 }}
              >
                <h3>Edit Node: {editingNode.name}</h3>
                <div className="editor-form">
                  <div className="form-group">
                    <label>Position X</label>
                    <input type="number" value={editingNode.position?.[0] || 0} readOnly />
                  </div>
                  <div className="form-group">
                    <label>Position Y</label>
                    <input type="number" value={editingNode.position?.[1] || 0} readOnly />
                  </div>
                  <div className="form-group">
                    <label>Position Z</label>
                    <input type="number" value={editingNode.position?.[2] || 0} readOnly />
                  </div>
                  <p className="editor-note">
                    ⚠️ Full editing capabilities will be available in the next version.
                    For now, you can regenerate the scene with different prompts.
                  </p>
                </div>
              </motion.div>
            ) : (
              <div className="editor-placeholder">
                <p>Select a node to edit</p>
              </div>
            )}
          </div>
        </div>

        <div className="editor-actions">
          <button className="btn-secondary" onClick={() => navigate(`/scene/${jobId}`)}>
            Cancel
          </button>
          <button className="btn-primary" onClick={handleSave}>
            Save Changes
          </button>
        </div>
      </div>
    </div>
  );
}
