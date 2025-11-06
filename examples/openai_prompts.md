# OpenAI Prompts for Scene Graph Generation

## Main Prompt Template

```
You are a 3D animation scene director. Convert the following PDF content into an interactive 3D animated scene.

PDF CONTENT:
{PDF_TEXT_CONTENT}

REQUIREMENTS:
1. Create a structured scene graph JSON with:
   - nodes: 3D objects, lights, text labels (use asset names like "water_molecule", "earth_planet", "heart_chamber", etc.)
   - actions: Animations that happen over time (show, hide, transform, highlight)
   - camera: Camera path with position and target at different times
   - narration: Synchronized text-to-speech script with timings
   - duration: Total scene duration in seconds (typically 30-120 seconds)

2. Use appropriate asset names that can be mapped to 3D models:
   - For water cycle: "cloud", "water_drop", "sun", "ground"
   - For biology: "cell", "molecule", "organ", etc.
   - For physics: "atom", "electron", "planet", "wave", etc.

3. Create logical animations that explain the concepts:
   - Objects should appear at appropriate times
   - Use transformations to show processes (e.g., water rising, molecules rotating)
   - Camera should move to focus on important elements

4. Narration should be clear, educational, and synchronized with animations.

5. Duration should be appropriate for the content (30-120 seconds).

6. Also create a checklist of all key facts/concepts from the PDF with time anchors showing when they're explained.

OUTPUT FORMAT (JSON only, no markdown):
{
  "sceneGraph": {
    "nodes": [...],
    "actions": [...],
    "camera": {"path": [...]},
    "narration": [...],
    "duration": 60
  },
  "checklist": [
    {
      "fact": "Fact description",
      "covered": true,
      "timeAnchor": 5.2,
      "nodeId": "node_id_that_shows_this",
      "narrationIndex": 0
    }
  ]
}

Respond ONLY with valid JSON. No explanations, no markdown code blocks, just the JSON object.
```

## Fallback Prompt (Simpler Version)

Use this if the main prompt fails to produce valid JSON:

```
Convert this PDF content into a simple 3D scene JSON.

Content: {PDF_TEXT_CONTENT}

Create a minimal scene with:
- 3-5 nodes (3D objects)
- 3-5 actions (show/hide animations)
- Simple camera path
- Narration text with timings
- Duration: 60 seconds
- Checklist of key facts

Output ONLY valid JSON:
{
  "sceneGraph": {
    "nodes": [{"id": "1", "type": "model", "name": "main_object", "position": [0,0,0], "asset": "object_name"}],
    "actions": [{"id": "a1", "type": "show", "targetNodeId": "1", "startTime": 0, "duration": 1}],
    "camera": {"path": [{"time": 0, "position": [0,0,5], "target": [0,0,0]}]},
    "narration": [{"text": "Introduction", "startTime": 0, "duration": 5}],
    "duration": 60
  },
  "checklist": [{"fact": "Key fact", "covered": true, "timeAnchor": 5}]
}
```

## Example: Water Cycle Prompt

```
You are a 3D animation scene director. Convert the following PDF content about the water cycle into an interactive 3D animated scene.

PDF CONTENT:
The water cycle, also known as the hydrological cycle, describes the continuous movement of water on, above, and below the surface of the Earth.

The cycle begins with evaporation, where the sun's heat causes water from oceans, lakes, and rivers to turn into water vapor and rise into the atmosphere.

As the water vapor rises, it cools and condenses to form clouds through the process of condensation.

When clouds become heavy with water droplets, precipitation occurs in the form of rain, snow, or hail.

The water then flows back to bodies of water through runoff and groundwater, completing the cycle.

REQUIREMENTS:
[Same as main prompt template]

Respond ONLY with valid JSON. No explanations, no markdown code blocks, just the JSON object.
```

## Tips for Better Results

1. **Be specific about asset names**: Use common educational asset names that map to 3D models
2. **Limit content length**: Truncate PDF text to ~8000 characters to avoid token limits
3. **Request structured output**: Always specify JSON format explicitly
4. **Include examples**: Show the exact JSON structure you want
5. **Retry with fallback**: If complex prompt fails, use simpler version
6. **Validate output**: Always validate against JSON schema before using

