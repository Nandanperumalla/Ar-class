/**
 * Asset Resolver - Maps scene graph asset names to 3D models or procedural shapes
 */

// Available educational 3D assets (GLTF/GLB models)
const ASSET_LIBRARY = {
  // Water Cycle
  'water_drop': 'models/water_drop.gltf',
  'cloud': 'models/cloud.gltf',
  'sun': 'models/sun.gltf',
  'ocean': 'models/ocean.gltf',
  
  // Biology
  'cell': 'models/cell.gltf',
  'molecule': 'models/molecule.gltf',
  'heart': 'models/heart.gltf',
  'brain': 'models/brain.gltf',
  'leaf': 'models/leaf.gltf',
  'organ': 'models/organ.gltf',
  
  // Chemistry/Physics
  'atom': 'models/atom.gltf',
  'electron': 'models/electron.gltf',
  'planet': 'models/planet.gltf',
  'wave': 'models/wave.gltf',
  
  // Geography
  'mountain': 'models/mountain.gltf',
  'river': 'models/river.gltf',
  'earth': 'models/earth.gltf',
};

/**
 * Resolve asset name to actual asset path or procedural type
 */
export async function resolveAsset(assetName) {
  if (!assetName) return null;
  
  const normalizedName = assetName.toLowerCase().replace(/[^a-z0-9_]/g, '_');
  
  // Check if it's a known asset
  if (ASSET_LIBRARY[normalizedName]) {
    // In production, this would load the actual GLTF
    // For now, return metadata
    return {
      type: 'gltf',
      path: ASSET_LIBRARY[normalizedName],
      name: normalizedName,
      loaded: false // Would be true after actual load
    };
  }
  
  // Check if it's a procedural shape
  const proceduralShapes = ['box', 'sphere', 'cylinder', 'cone', 'plane', 'arrow'];
  if (proceduralShapes.includes(normalizedName)) {
    return {
      type: 'procedural',
      shape: normalizedName,
      name: normalizedName
    };
  }
  
  // Default to box if unknown
  console.warn(`Unknown asset: ${assetName}, using default box`);
  return {
    type: 'procedural',
    shape: 'box',
    name: 'default_box'
  };
}

/**
 * Get asset metadata without loading
 */
export function getAssetMetadata(assetName) {
  const normalizedName = assetName.toLowerCase().replace(/[^a-z0-9_]/g, '_');
  
  if (ASSET_LIBRARY[normalizedName]) {
    return {
      type: 'gltf',
      path: ASSET_LIBRARY[normalizedName],
      name: normalizedName
    };
  }
  
  return {
    type: 'procedural',
    shape: normalizedName,
    name: normalizedName
  };
}
