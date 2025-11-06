import { useEffect, useRef } from 'react';
import { Canvas } from '@react-three/fiber';
import { OrbitControls, PerspectiveCamera, Text } from '@react-three/drei';
import * as THREE from 'three';
import { resolveAsset } from '../assets/assetResolver';
import SceneManager from './SceneManager';
import './SceneRenderer.css';

export default function SceneRenderer({
  sceneGraph,
  isPlaying,
  currentTime,
  onTimeUpdate,
  ttsRef
}) {
  const sceneManagerRef = useRef(null);

  useEffect(() => {
    if (sceneManagerRef.current) {
      sceneManagerRef.current.setPlaying(isPlaying);
    }
  }, [isPlaying]);

  useEffect(() => {
    if (sceneManagerRef.current) {
      sceneManagerRef.current.setCurrentTime(currentTime);
    }
  }, [currentTime]);

  // Animation loop
  useEffect(() => {
    let animationFrame;
    const startTime = Date.now();
    let lastTime = currentTime;

    const animate = () => {
      if (isPlaying && sceneGraph) {
        const elapsed = (Date.now() - startTime) / 1000;
        const newTime = lastTime + elapsed;
        
        if (newTime >= sceneGraph.duration) {
          onTimeUpdate(sceneGraph.duration);
          if (sceneManagerRef.current) {
            sceneManagerRef.current.setPlaying(false);
          }
          return;
        }

        onTimeUpdate(newTime);
        lastTime = newTime;
      }

      animationFrame = requestAnimationFrame(animate);
    };

    if (isPlaying) {
      animationFrame = requestAnimationFrame(animate);
    }

    return () => {
      if (animationFrame) {
        cancelAnimationFrame(animationFrame);
      }
    };
  }, [isPlaying, sceneGraph, onTimeUpdate]);

  // Handle TTS narration
  useEffect(() => {
    if (!sceneGraph?.narration || !ttsRef.current) return;

    const currentNarration = sceneGraph.narration.find(
      (n) => currentTime >= n.startTime && currentTime <= n.startTime + n.duration
    );

    if (currentNarration && !ttsRef.current.isPlaying) {
      // Use Web Speech API for TTS
      if ('speechSynthesis' in window) {
        const utterance = new SpeechSynthesisUtterance(currentNarration.text);
        utterance.rate = 0.9;
        utterance.pitch = 1;
        utterance.volume = 1;
        
        ttsRef.current.isPlaying = true;
        speechSynthesis.speak(utterance);

        utterance.onend = () => {
          ttsRef.current.isPlaying = false;
        };
      }
    }
  }, [currentTime, sceneGraph, ttsRef]);

  if (!sceneGraph) {
    return <div className="scene-error">No scene graph available</div>;
  }

  return (
    <div className="scene-renderer">
      <Canvas gl={{ antialias: true }}>
        <PerspectiveCamera
          makeDefault
          position={[0, 0, 5]}
          fov={75}
        />
        <ambientLight intensity={0.5} />
        <directionalLight position={[10, 10, 5]} intensity={1} />
        <pointLight position={[-10, -10, -5]} intensity={0.5} />
        
        <SceneManager
          ref={sceneManagerRef}
          sceneGraph={sceneGraph}
          currentTime={currentTime}
        />
        
        <OrbitControls
          enablePan={true}
          enableZoom={true}
          enableRotate={true}
        />
      </Canvas>
    </div>
  );
}

