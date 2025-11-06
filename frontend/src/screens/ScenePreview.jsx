import { useEffect, useState, useRef } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import axios from 'axios';
import SceneRenderer from '../components/SceneRenderer';
import SceneControls from '../components/SceneControls';
import './ScenePreview.css';

const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:3001';

export default function ScenePreview() {
  const { jobId } = useParams();
  const navigate = useNavigate();
  const [sceneGraph, setSceneGraph] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [isPlaying, setIsPlaying] = useState(false);
  const [currentTime, setCurrentTime] = useState(0);
  const [showSidebar, setShowSidebar] = useState(false);
  const ttsRef = useRef(null);

  useEffect(() => {
    loadSceneGraph();
  }, [jobId]);

  const loadSceneGraph = async () => {
    try {
      const response = await axios.get(`${API_URL}/api/scene-graph/${jobId}`);
      setSceneGraph(response.data.sceneGraph);
      setLoading(false);
    } catch (err) {
      console.error('Failed to load scene graph:', err);
      setError('Failed to load scene. Please try again.');
      setLoading(false);
    }
  };

  const handlePlayPause = () => {
    setIsPlaying(!isPlaying);
  };

  const handleTimeChange = (time) => {
    setCurrentTime(time);
  };

  const handleStepForward = () => {
    if (sceneGraph) {
      const newTime = Math.min(currentTime + 1, sceneGraph.duration);
      setCurrentTime(newTime);
    }
  };

  const handleStepBackward = () => {
    const newTime = Math.max(currentTime - 1, 0);
    setCurrentTime(newTime);
  };

  const handleViewInAR = () => {
    // Placeholder for AR functionality
    alert('AR view will be implemented with Unity integration');
  };

  if (loading) {
    return (
      <div className="scene-preview loading">
        <div className="spinner" />
        <p>Loading 3D scene...</p>
      </div>
    );
  }

  if (error) {
    return (
      <div className="scene-preview error">
        <p>{error}</p>
        <button onClick={() => navigate('/')} className="btn btn-primary">
          Go Back
        </button>
      </div>
    );
  }

  if (!sceneGraph) {
    return (
      <div className="scene-preview error">
        <p>Scene graph not available</p>
        <button onClick={() => navigate('/')} className="btn btn-primary">
          Go Back
        </button>
      </div>
    );
  }

  return (
    <div className="scene-preview">
      <div className="scene-header">
        <button onClick={() => navigate('/')} className="btn-back">
          ← Back
        </button>
        <h2>3D Animation Preview</h2>
        <div className="header-actions">
          <button
            onClick={() => setShowSidebar(!showSidebar)}
            className="btn btn-secondary"
          >
            {showSidebar ? 'Hide' : 'Show'} PDF
          </button>
          <button onClick={handleViewInAR} className="btn btn-primary">
            View in AR
          </button>
        </div>
      </div>

      <div className="scene-content">
        <div className={`scene-viewer ${showSidebar ? 'with-sidebar' : ''}`}>
          <SceneRenderer
            sceneGraph={sceneGraph}
            isPlaying={isPlaying}
            currentTime={currentTime}
            onTimeUpdate={setCurrentTime}
            ttsRef={ttsRef}
          />
          <SceneControls
            isPlaying={isPlaying}
            currentTime={currentTime}
            duration={sceneGraph.duration}
            narration={sceneGraph.narration || []}
            onPlayPause={handlePlayPause}
            onTimeChange={handleTimeChange}
            onStepForward={handleStepForward}
            onStepBackward={handleStepBackward}
          />
        </div>

        {showSidebar && (
          <div className="scene-sidebar">
            <h3>Original PDF Content</h3>
            <div className="pdf-content">
              <p>PDF content will be displayed here with clickable sentences mapped to scene nodes.</p>
              {/* This would be populated from the original PDF text */}
            </div>
          </div>
        )}
      </div>
    </div>
  );
}

