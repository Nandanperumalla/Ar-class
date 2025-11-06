#!/usr/bin/env python3
"""
Enhanced Scene Graph Generator with improved OpenAI prompts
for hackathon-quality 3D animation generation
"""

import os
import json
from typing import Dict, List, Any
from openai import OpenAI

openai_client = OpenAI(api_key=os.getenv("OPENAI_API_KEY"))

SYSTEM_PROMPT = """You are an expert 3D animation director and educational content creator. Your task is to convert educational PDF content into engaging, interactive 3D animated scenes.

CRITICAL REQUIREMENTS:
1. Generate ONLY valid JSON - no markdown, no explanations
2. Every fact from the PDF must appear in the checklist
3. Animations must be smooth and educational
4. Narration should be clear and synchronized
5. Use appropriate 3D assets (primitive shapes or GLTF model names)

OUTPUT FORMAT - Return ONLY this JSON structure:
{
  "sceneGraph": {
    "nodes": [
      {
        "id": "unique_id",
        "type": "model|primitive|light|text",
        "name": "Display Name",
        "position": [x, y, z],
        "rotation": [rx, ry, rz],
        "scale": [sx, sy, sz],
        "asset": "asset_name_or_shape",
        "color": "#hexcolor",
        "text": "Text content if type is text",
        "properties": {}
      }
    ],
    "actions": [
      {
        "id": "action_id",
        "type": "animate|show|hide|transform|highlight",
        "targetNodeId": "node_id",
        "startTime": 0.0,
        "duration": 2.0,
        "properties": {
          "from": [x, y, z],
          "to": [x, y, z],
          "easing": "easeInOut"
        }
      }
    ],
    "camera": {
      "path": [
        {
          "time": 0.0,
          "position": [x, y, z],
          "target": [x, y, z],
          "fov": 50
        }
      ]
    },
    "narration": [
      {
        "text": "Narration text here",
        "startTime": 0.0,
        "duration": 5.0,
        "nodeId": "relevant_node_id"
      }
    ],
    "duration": 60.0
  },
  "checklist": [
    {
      "fact": "Specific fact from PDF",
      "covered": true,
      "timeAnchor": 5.2,
      "nodeId": "node_that_shows_this",
      "narrationIndex": 0,
      "importance": "high|medium|low"
    }
  ]
}

ASSET MAPPING GUIDE:
- Use primitive shapes: "box", "sphere", "cylinder", "cone", "plane", "arrow"
- Use educational assets: "water_molecule", "atom", "cell", "planet", "heart", "brain", "leaf", "sun", "cloud", "mountain"
- Colors: Use hex format like "#3498db" (blue), "#e74c3c" (red), "#2ecc71" (green)

ANIMATION BEST PRACTICES:
- Start simple: objects appear (fade in)
- Build complexity: objects move, rotate, scale
- Show relationships: arrows connecting concepts
- End with summary: all elements visible"""


def generate_user_prompt(pdf_structure: Dict[str, Any]) -> str:
    """Generate detailed user prompt for OpenAI"""
    
    text_preview = pdf_structure['full_text'][:12000]  # Limit tokens
    images_info = "\n".join([f"Image {i+1} on page {img['page']}: {img.get('caption', 'No caption')}" 
                            for i, img in enumerate(pdf_structure['images'][:5])])
    headings_list = "\n".join([f"Page {h['page']}: {h['text']}" 
                               for h in pdf_structure['headings'][:10]])
    
    prompt = f"""Convert this educational PDF content into an interactive 3D animated scene.

PDF TEXT CONTENT:
{text_preview}

HEADINGS DETECTED:
{headings_list}

IMAGES/CAPTIONS:
{images_info}

TABLES:
{len(pdf_structure['tables'])} tables found in PDF

REQUIREMENTS:
1. Create a comprehensive 3D scene that visualizes EVERY key concept
2. Use appropriate 3D objects (primitives or educational asset names)
3. Create smooth animations that explain the process/concept
4. Synchronize narration with animations
5. Camera should move to highlight important elements
6. Ensure EVERY fact in the checklist has a time anchor and visual representation

SCENE REQUIREMENTS:
- Duration: 45-120 seconds (based on content complexity)
- Nodes: 5-15 objects (appropriate to content)
- Actions: 8-20 animations (show relationships and processes)
- Narration: 4-10 segments (clear, educational, synchronized)
- Camera: 3-8 keyframe positions

CHECKLIST REQUIREMENTS:
- List EVERY important fact/concept from the PDF
- Mark which ones are covered in the scene
- Provide time anchors for when each fact is explained
- If any fact cannot be visualized, mark covered:false and note why

Return ONLY the JSON object as specified. No markdown, no explanations."""

    return prompt


def generate_scene_graph(pdf_structure: Dict[str, Any], retry_count: int = 3) -> Dict[str, Any]:
    """Generate scene graph using OpenAI with retry logic"""
    
    system_message = SYSTEM_PROMPT
    user_message = generate_user_prompt(pdf_structure)
    
    for attempt in range(retry_count):
        try:
            print(f"OpenAI API call (attempt {attempt + 1}/{retry_count})...")
            
            response = openai_client.chat.completions.create(
                model=os.getenv("OPENAI_MODEL", "gpt-4-turbo-preview"),
                messages=[
                    {"role": "system", "content": system_message},
                    {"role": "user", "content": user_message}
                ],
                temperature=0.7,
                max_tokens=6000,
                response_format={"type": "json_object"}
            )
            
            content = response.choices[0].message.content.strip()
            
            # Clean JSON (remove markdown if present)
            if content.startswith("```"):
                lines = content.split("\n")
                content = "\n".join(lines[1:-1])
            if content.startswith("json"):
                content = content[4:].strip()
            
            # Parse JSON
            result = json.loads(content)
            
            # Validate structure
            if "sceneGraph" not in result:
                # If sceneGraph is at root, wrap it
                if "nodes" in result:
                    result = {"sceneGraph": result, "checklist": result.get("checklist", [])}
            
            # Ensure checklist exists
            if "checklist" not in result:
                result["checklist"] = []
            
            # Validate scene graph
            validate_scene_graph(result["sceneGraph"])
            
            print(f"✅ Scene graph generated successfully!")
            print(f"   - {len(result['sceneGraph'].get('nodes', []))} nodes")
            print(f"   - {len(result['sceneGraph'].get('actions', []))} actions")
            print(f"   - {len(result['sceneGraph'].get('narration', []))} narration segments")
            print(f"   - {len(result['checklist'])} checklist items")
            
            return result
            
        except json.JSONDecodeError as e:
            print(f"❌ JSON decode error (attempt {attempt + 1}): {e}")
            if attempt < retry_count - 1:
                # Fallback to simpler prompt
                user_message = f"""Create a simple 3D scene from this content: {pdf_structure['full_text'][:4000]}

Return ONLY JSON with sceneGraph and checklist."""
                continue
            else:
                raise Exception(f"Failed to parse JSON after {retry_count} attempts")
        
        except Exception as e:
            print(f"❌ Error (attempt {attempt + 1}): {e}")
            if attempt < retry_count - 1:
                import time
                time.sleep(2)
                continue
            else:
                raise
    
    raise Exception("Failed to generate scene graph")


def validate_scene_graph(scene_graph: Dict[str, Any]):
    """Basic validation of scene graph structure"""
    required_keys = ["nodes", "actions", "camera", "narration", "duration"]
    for key in required_keys:
        if key not in scene_graph:
            raise ValueError(f"Missing required key: {key}")
    
    if not isinstance(scene_graph["duration"], (int, float)) or scene_graph["duration"] <= 0:
        raise ValueError("Duration must be a positive number")
    
    if not isinstance(scene_graph["nodes"], list):
        raise ValueError("Nodes must be a list")
    
    if not isinstance(scene_graph["actions"], list):
        raise ValueError("Actions must be a list")


if __name__ == "__main__":
    # Test with sample PDF structure
    test_structure = {
        "full_text": "The water cycle is the process by which water moves through Earth's systems. Water evaporates from oceans, forms clouds, precipitates as rain, and flows back to oceans.",
        "headings": [{"page": 1, "text": "The Water Cycle"}],
        "images": [],
        "tables": [],
        "text": [{"page": 1, "content": "The water cycle..."}]
    }
    
    result = generate_scene_graph(test_structure)
    print("\n" + "="*50)
    print("GENERATED SCENE GRAPH:")
    print("="*50)
    print(json.dumps(result, indent=2))

