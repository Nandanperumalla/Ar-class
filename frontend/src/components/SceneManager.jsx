import { forwardRef, useImperativeHandle, useEffect, useState, useRef } from 'react';
import { useFrame } from '@react-three/fiber';
import * as THREE from 'three';
import { resolveAsset } from '../assets/assetResolver';

const SceneManager = forwardRef(({ sceneGraph, currentTime }, ref) => {
  const [nodes, setNodes] = useState([]);
  const [actions, setActions] = useState([]);
  const cameraTargetRef = useRef(null);
  const initializedRef = useRef(false);

  useImperativeHandle(ref, () => ({
    setPlaying: (playing) => {
      // Handle play state if needed
    },
    setCurrentTime: (time) => {
      // Time updates are handled via props
    }
  }));

  useEffect(() => {
    initializeScene();
  }, [sceneGraph]);

  const initializeScene = async () => {
    if (!sceneGraph || initializedRef.current) return;

    try {
      // Load all assets
      const assetNames = sceneGraph.nodes
        .filter(n => n.asset)
        .map(n => n.asset);
      
      const loadedAssets = await Promise.all(
        assetNames.map(name => resolveAsset(name))
      );

      // Create node map
      const assetMap = new Map();
      assetNames.forEach((name, idx) => {
        assetMap.set(name, loadedAssets[idx]);
      });

      // Create nodes
      const createdNodes = sceneGraph.nodes.map((nodeData, idx) => {
        const asset = nodeData.asset ? assetMap.get(nodeData.asset) : null;
        
        return {
          ...nodeData,
          mesh: asset || createDefaultMesh(nodeData),
          visible: false,
          position: new THREE.Vector3(...(nodeData.position || [0, 0, 0])),
          rotation: new THREE.Euler(...(nodeData.rotation || [0, 0, 0])),
          scale: new THREE.Vector3(...(nodeData.scale || [1, 1, 1]))
        };
      });

      setNodes(createdNodes);
      setActions(sceneGraph.actions || []);
      initializedRef.current = true;
    } catch (error) {
      console.error('Error initializing scene:', error);
    }
  };

  const createDefaultMesh = (nodeData) => {
    const geometry = new THREE.BoxGeometry(0.5, 0.5, 0.5);
    const material = new THREE.MeshStandardMaterial({
      color: nodeData.color || 0x888888
    });
    return new THREE.Mesh(geometry, material);
  };

  // Update scene based on current time
  useFrame(() => {
    if (!initializedRef.current || !sceneGraph) return;

    // Update node visibility and transformations based on actions
    actions.forEach(action => {
      const node = nodes.find(n => n.id === action.targetNodeId);
      if (!node) return;

      const actionStart = action.startTime || 0;
      const actionEnd = actionStart + (action.duration || 1);
      const actionProgress = (currentTime - actionStart) / (action.duration || 1);

      if (currentTime >= actionStart && currentTime <= actionEnd) {
        switch (action.type) {
          case 'show':
            node.visible = true;
            if (node.mesh) {
              node.mesh.visible = true;
              if (actionProgress < 1) {
                node.mesh.material.opacity = actionProgress;
                node.mesh.material.transparent = true;
              }
            }
            break;
          
          case 'hide':
            if (actionProgress > 0.5) {
              if (node.mesh) {
                node.mesh.material.opacity = 1 - (actionProgress - 0.5) * 2;
              }
            }
            break;
          
          case 'animate':
            if (action.properties) {
              if (action.properties.position && node.mesh) {
                const startPos = new THREE.Vector3(...(action.properties.fromPosition || node.position));
                const endPos = new THREE.Vector3(...(action.properties.toPosition || node.position));
                node.mesh.position.lerpVectors(startPos, endPos, actionProgress);
              }
              if (action.properties.rotation && node.mesh) {
                node.mesh.rotation.y += 0.01 * actionProgress;
              }
            }
            break;
        }
      }
    });

    // Update camera position if camera path is defined
    if (sceneGraph.camera?.path) {
      const cameraPoints = sceneGraph.camera.path;
      for (let i = 0; i < cameraPoints.length - 1; i++) {
        const point1 = cameraPoints[i];
        const point2 = cameraPoints[i + 1];
        
        if (currentTime >= point1.time && currentTime <= point2.time) {
          const t = (currentTime - point1.time) / (point2.time - point1.time);
          const pos = new THREE.Vector3(...point1.position).lerp(
            new THREE.Vector3(...point2.position),
            t
          );
          const target = new THREE.Vector3(...point1.target).lerp(
            new THREE.Vector3(...point2.target),
            t
          );
          
          // Update camera via parent component
          if (cameraTargetRef.current) {
            cameraTargetRef.current.lookAt(target);
          }
        }
      }
    }
  });

  return (
    <>
      {nodes.map((node) => {
        if (!node.visible || !node.mesh) return null;
        
        return (
          <primitive
            key={node.id}
            object={node.mesh}
            position={node.position.toArray()}
            rotation={node.rotation.toArray()}
            scale={node.scale.toArray()}
          />
        );
      })}
    </>
  );
});

SceneManager.displayName = 'SceneManager';

export default SceneManager;

