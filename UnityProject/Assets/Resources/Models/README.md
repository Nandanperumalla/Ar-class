# 3D Models Directory

Place your 3D model prefabs here for offline mode.

## Model Requirements
- Format: Unity Prefab (.prefab) or GLB/GLTF
- Optimized for mobile (low polygon count)
- Texture size: 512x512 or 1024x1024 max

## Required Models (Offline Mode)
1. **Solar System** (`solar_system.prefab` or `solar_system.glb`)
2. **Human Heart** (`human_heart.prefab` or `human_heart.glb`)
3. **Atom** (`atom.prefab` or `atom.glb`)

## Where to Get Models
- [Unity Asset Store](https://assetstore.unity.com) - Search "educational 3D models"
- [Sketchfab](https://sketchfab.com) - Download free educational models
- [Free3D](https://free3d.com) - Free 3D models
- [Poly Haven](https://polyhaven.com) - High-quality free models

## Recommended Assets (Unity Asset Store)
- "Educational 3D Models Pack"
- "Anatomy 3D Models"
- "Science Classroom Assets"

## Importing Models
1. Download GLB/GLTF files
2. Import to Unity: Assets → Import New Asset
3. For GLB files, install GLTF importer package:
   - Window → Package Manager → Unity Registry → Search "glTFast"
4. Drag model to scene and create prefab
5. Place prefab in this Resources/Models folder
6. Update `ARManager.cs` modelPrefabs array in Unity Inspector

## Model Optimization Tips
- Reduce polygon count (target: <5000 triangles)
- Compress textures
- Use LOD (Level of Detail) groups for complex models
- Remove unused materials and textures

