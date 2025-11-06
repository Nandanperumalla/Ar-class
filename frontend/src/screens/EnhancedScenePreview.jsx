import { useState, useEffect, useRef } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { Canvas, useFrame } from '@react-three/fiber';
import { OrbitControls, PerspectiveCamera, Text, Box, Sphere, Cylinder } from '@react-three/drei';
import { motion, AnimatePresence } from 'framer-motion';
import './ScenePreview.css';

const BACKEND_URL = import.meta.env.VITE_BACKEND_URL || 'http://localhost:3001';

// 3D Scene Components
function SceneNode({ node, time, playing }) {
  const [visible, setVisible] = useState(false);
  const meshRef = useRef();

  useEffect(() => {
    // Handle show/hide based on actions
    if (node.actions) {
      const relevantActions = node.actions.filter(
        action => action.type === 'show' || action.type === 'hide'
      );
      
      for (const action of relevantActions) {
        if (time >= action.startTime && time < action.startTime + action.duration) {
          if (action.type === 'show') {
            setVisible(true);
          }
        } else if (time >= action.startTime + action.duration && action.type === 'show') {
          // Keep visible after show
        }
      }
    } else {
      setVisible(time >= 0);
    }
  }, [time, node.actions]);

  useFrame(() => {
    if (!meshRef.current || !visible) return;

    // Animate based on actions
    if (node.actions) {
      for (const action of node.actions) {
        if (action.type === 'animate' && action.properties) {
          const progress = Math.max(0, Math.min(1, (time - action.startTime) / action.duration));
          
          if (action.properties.from && action.properties.to) {
            const from = action.properties.from;
            const to = action.properties.to;
            meshRef.current.position.x = from[0] + (to[0] - from[0]) * progress;
            meshRef.current.position.y = from[1] + (to[1] - from[1]) * progress;
            meshRef.current.position.z = from[2] + (to[2] - from[2]) * progress;
          }

          if (action.properties.rotate) {
            meshRef.current.rotation.y += 0.01;
          }
        }
      }
    }
  });

  if (!visible) return null;

  const position = node.position || [0, 0, 0];
  const scale = node.scale || [1, 1, 1];
  const rotation = node.rotation || [0, 0, 0];
  const color = node.color || '#6C5CE7';

  // Render based on node type
  if (node.type === 'text') {
    return (
      <Text
        position={position}
        fontSize={node.properties?.fontSize || 0.5}
        color={color}
        anchorX="center"
        anchorY="middle"
      >
        {node.text || node.name}
      </Text>
    );
  }

  if (node.type === 'primitive') {
    const shape = node.asset || 'box';
    
    if (shape === 'sphere') {
      return (
        <Sphere ref={meshRef} args={[0.5, 32, 32]} position={position} scale={scale}>
          <meshStandardMaterial color={color} />
        </Sphere>
      );
    }
    
    if (shape === 'cylinder') {
      return (
        <Cylinder ref={meshRef} args={[0.5, 0.5, 1, 32]} position={position} scale={scale}>
          <meshStandardMaterial color={color} />
        </Cylinder>
      );
    }
    
    // Default to box
    return (
      <Box ref={meshRef} args={[1, 1, 1]} position={position} scale={scale} rotation={rotation}>
        <meshStandardMaterial color={color} />
      </Box>
    );
  }

  // For model type, try to load GLTF (fallback to box)
  return (
    <Box ref={meshRef} args={[1, 1, 1]} position={position} scale={scale} rotation={rotation}>
      <meshStandardMaterial color={color} />
    </Box>
  );
}

function SceneContent({ sceneGraph, time, playing }) {
  if (!sceneGraph?.nodes) return null;

  return (
    <>
      <ambientLight intensity={0.5} />
      <directionalLight position={[10, 10, 5]} intensity={1} />
      <pointLight position={[-10, -10, -5]} intensity={0.5} />
      
      {sceneGraph.nodes.map((node, index) => (
        <SceneNode key={node.id || index} node={node} time={time} playing={playing} />
      ))}
      
      <Environment preset="sunset" />
    </>
  );
}

export default function EnhancedScenePreview() {
  const { jobId } = useParams();
  const navigate = useNavigate();
  
  const [sceneGraph, setSceneGraph] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [playing, setPlaying] = useState(false);
  const [currentTime, setCurrentTime] = useState(0);
  const [duration, setDuration] = useState(0);
  const [currentNarration, setCurrentNarration] = useState(null);
  const [showControls, setShowControls] = useState(true);
  const [speed, setSpeed] = useState(1);
  
  const animationRef = useRef();

  useEffect(() => {
    loadSceneGraph();
  }, [jobId]);

  useEffect(() => {
    if (playing && duration > 0) {
      animationRef.current = requestAnimationFrame(() => {
        const newTime = currentTime + (0.016 * speed); // ~60fps
        if (newTime >= duration) {
          setPlaying(false);
          setCurrentTime(duration);
        } else {
          setCurrentTime(newTime);
        }
      });
      
      return () => cancelAnimationFrame(animationRef.current);
    }
  }, [playing, currentTime, duration, speed]);

  // Update narration based on current time
  useEffect(() => {
    if (sceneGraph?.narration) {
      const activeNarration = sceneGraph.narration.find(
        n => currentTime >= n.startTime && currentTime < n.startTime + n.duration
      );
      setCurrentNarration(activeNarration || null);
    }
  }, [currentTime, sceneGraph]);

  const loadSceneGraph = async () => {
    try {
      setLoading(true);
      const response = await fetch(`${BACKEND_URL}/api/scene-graph/${jobId}`);
      if (!response.ok) throw new Error('Failed to load scene');
      
      const data = await response.json();
      setSceneGraph(data.sceneGraph);
      setDuration(data.sceneGraph?.duration || 60);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const togglePlay = () => {
    setPlaying(!playing);
  };

  const handleSeek = (newTime) => {
    setCurrentTime(Math.max(0, Math.min(duration, newTime)));
  };

  const handleSpeedChange = (newSpeed) => {
    setSpeed(newSpeed);
  };

  const progress = duration > 0 ? (currentTime / duration) * 100 : 0;

  if (loading) {
    return (
      <div className="scene-preview-loading">
        <div className="loading-spinner"></div>
        <p>Loading 3D scene...</p>
      </div>
    );
  }

  if (error) {
    return (
      <div className="scene-preview-error">
        <h2>Error loading scene</h2>
        <p>{error}</p>
        <button onClick={() => navigate('/')}>Go Back</button>
      </div>
    );
  }

  return (
    <div className="scene-preview-container">
      {/* 3D Canvas */}
      <div className="scene-canvas-wrapper">
        <Canvas shadows camera={{ position: [0, 0, 5], fov: 50 }}>
          {sceneGraph && (
            <SceneContent sceneGraph={sceneGraph} time={currentTime} playing={playing} />
          )}
          <OrbitControls enableZoom={true} enablePan={true} enableRotate={true} />
          <PerspectiveCamera makeDefault position={[0, 0, 5]} />
        </Canvas>
      </div>

      {/* Interactive Controls */}
      <AnimatePresence>
        {showControls && (
          <motion.div
            className="scene-controls"
            initial={{ y: 100 }}
            animate={{ y: 0 }}
            exit={{ y: 100 }}
            transition={{ type: 'spring', damping: 20 }}
          >
            {/* Playback Controls */}
            <div className="playback-controls">
              <button className="control-btn" onClick={() => handleSeek(Math.max(0, currentTime - 5))}>
                ⏪ -5s
              </button>
              <button className="control-btn play-btn" onClick={togglePlay}>
                {playing ? '⏸' : '▶'}
              </button>
              <button className="control-btn" onClick={() => handleSeek(Math.min(duration, currentTime + 5))}>
                +5s ⏩
              </button>
              
              <div className="speed-control">
                <label>Speed:</label>
                <select value={speed} onChange={(e) => handleSpeedChange(parseFloat(e.target.value))}>
                  <option value={0.5}>0.5x</option>
                  <option value={1}>1x</option>
                  <option value={1.5}>1.5x</option>
                  <option value={2}>2x</option>
                </select>
              </div>
            </div>

            {/* Progress Bar */}
            <div className="progress-bar-container">
              <input
                type="range"
                min={0}
                max={duration}
                value={currentTime}
                onChange={(e) => handleSeek(parseFloat(e.target.value))}
                className="progress-slider"
              />
              <div className="time-display">
                <span>{formatTime(currentTime)}</span>
                <span>{formatTime(duration)}</span>
              </div>
            </div>

            {/* Narration Display */}
            {currentNarration && (
              <motion.div
                className="narration-display"
                initial={{ opacity: 0, y: 10 }}
                animate={{ opacity: 1, y: 0 }}
                key={currentNarration.text}
              >
                <div className="narration-icon">🎙️</div>
                <p>{currentNarration.text}</p>
              </motion.div>
            )}
          </motion.div>
        )}
      </AnimatePresence>

      {/* Sidebar with PDF Text */}
      <motion.div
        className="scene-sidebar"
        initial={{ x: 300 }}
        animate={{ x: 0 }}
        transition={{ type: 'spring', damping: 25 }}
      >
        <div className="sidebar-header">
          <h3>📄 Original Content</h3>
          <button className="close-btn" onClick={() => navigate('/')}>×</button>
        </div>
        <div className="sidebar-content">
          <div className="checklist-preview">
            <h4>Coverage Checklist</h4>
            <button
              className="btn-primary"
              onClick={() => navigate(`/checklist/${jobId}`)}
            >
              View Full Checklist →
            </button>
          </div>
          <div className="scene-info">
            <h4>Scene Info</h4>
            <p>Nodes: {sceneGraph?.nodes?.length || 0}</p>
            <p>Animations: {sceneGraph?.actions?.length || 0}</p>
            <p>Duration: {formatTime(duration)}</p>
          </div>
        </div>
      </motion.div>

      {/* Toggle Controls Button */}
      <button
        className="toggle-controls-btn"
        onClick={() => setShowControls(!showControls)}
      >
        {showControls ? '↓' : '↑'}
      </button>
    </div>
  );
}

function formatTime(seconds) {
  const mins = Math.floor(seconds / 60);
  const secs = Math.floor(seconds % 60);
  return `${mins}:${secs.toString().padStart(2, '0')}`;
}

