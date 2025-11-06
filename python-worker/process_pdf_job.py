#!/usr/bin/env python3
"""
Python worker that processes PDF jobs:
1. Extracts PDF structure (text, images, tables)
2. Calls OpenAI to generate scene graph JSON
3. Validates and saves scene graph + checklist
"""

import os
import sys
import json
import asyncio
from pathlib import Path
from typing import Dict, List, Any
from dotenv import load_dotenv

import pdfplumber
from openai import OpenAI
from jsonschema import validate, ValidationError
import requests

# Load environment variables
load_dotenv()

# OpenAI client
openai_client = OpenAI(api_key=os.getenv("OPENAI_API_KEY"))

# Backend API URL
BACKEND_URL = os.getenv("BACKEND_URL", "http://localhost:3001")

# Scene graph JSON schema for validation
SCENE_GRAPH_SCHEMA = {
    "type": "object",
    "required": ["nodes", "actions", "camera", "narration", "duration"],
    "properties": {
        "nodes": {
            "type": "array",
            "items": {
                "type": "object",
                "required": ["id", "type", "name", "position"],
                "properties": {
                    "id": {"type": "string"},
                    "type": {"type": "string", "enum": ["model", "light", "text", "procedural"]},
                    "name": {"type": "string"},
                    "position": {"type": "array", "items": {"type": "number"}, "minItems": 3, "maxItems": 3},
                    "rotation": {"type": "array", "items": {"type": "number"}, "minItems": 3, "maxItems": 3},
                    "scale": {"type": "array", "items": {"type": "number"}, "minItems": 3, "maxItems": 3},
                    "asset": {"type": "string"},
                    "color": {"type": "string"},
                    "text": {"type": "string"},
                    "properties": {"type": "object"}
                }
            }
        },
        "actions": {
            "type": "array",
            "items": {
                "type": "object",
                "required": ["id", "type", "startTime"],
                "properties": {
                    "id": {"type": "string"},
                    "type": {"type": "string", "enum": ["animate", "show", "hide", "transform", "highlight"]},
                    "targetNodeId": {"type": "string"},
                    "startTime": {"type": "number"},
                    "duration": {"type": "number"},
                    "properties": {"type": "object"}
                }
            }
        },
        "camera": {
            "type": "object",
            "required": ["path"],
            "properties": {
                "path": {
                    "type": "array",
                    "items": {
                        "type": "object",
                        "required": ["time", "position", "target"],
                        "properties": {
                            "time": {"type": "number"},
                            "position": {"type": "array", "items": {"type": "number"}, "minItems": 3},
                            "target": {"type": "array", "items": {"type": "number"}, "minItems": 3}
                        }
                    }
                }
            }
        },
        "narration": {
            "type": "array",
            "items": {
                "type": "object",
                "required": ["text", "startTime", "duration"],
                "properties": {
                    "text": {"type": "string"},
                    "startTime": {"type": "number"},
                    "duration": {"type": "number"},
                    "nodeId": {"type": "string"}
                }
            }
        },
        "duration": {"type": "number"}
    }
}


def extract_pdf_structure(pdf_path: str) -> Dict[str, Any]:
    """Extract text, headings, images, tables, and captions from PDF."""
    structure = {
        "text": [],
        "headings": [],
        "images": [],
        "tables": [],
        "captions": [],
        "full_text": ""
    }
    
    try:
        with pdfplumber.open(pdf_path) as pdf:
            full_text_parts = []
            
            for page_num, page in enumerate(pdf.pages, 1):
                # Extract text
                text = page.extract_text()
                if text:
                    full_text_parts.append(f"\n--- Page {page_num} ---\n{text}")
                    
                    # Simple heading detection (lines with fewer words, possibly bold)
                    lines = text.split('\n')
                    for line in lines:
                        line = line.strip()
                        if line and len(line.split()) <= 8 and line.isupper() or len(line) < 50:
                            structure["headings"].append({
                                "page": page_num,
                                "text": line
                            })
                    
                    structure["text"].append({
                        "page": page_num,
                        "content": text
                    })
                
                # Extract tables
                tables = page.extract_tables()
                for table_num, table in enumerate(tables):
                    if table:
                        structure["tables"].append({
                            "page": page_num,
                            "table_num": table_num,
                            "data": table
                        })
                
                # Extract images (metadata only, actual extraction would require pdf2image or similar)
                images = page.images
                for img_num, img in enumerate(images):
                    structure["images"].append({
                        "page": page_num,
                        "image_num": img_num,
                        "bbox": img.get("bbox", [])
                    })
            
            structure["full_text"] = "\n".join(full_text_parts)
            
    except Exception as e:
        print(f"Error extracting PDF structure: {e}")
        raise
    
    return structure


def generate_openai_prompt(pdf_structure: Dict[str, Any]) -> str:
    """Generate OpenAI prompt for scene graph generation."""
    prompt = f"""You are a 3D animation scene director. Convert the following PDF content into an interactive 3D animated scene.

PDF CONTENT:
{pdf_structure['full_text'][:8000]}  # Limit to avoid token limits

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
{{
  "sceneGraph": {{
    "nodes": [...],
    "actions": [...],
    "camera": {{"path": [...]}},
    "narration": [...],
    "duration": 60
  }},
  "checklist": [
    {{
      "fact": "Fact description",
      "covered": true,
      "timeAnchor": 5.2,
      "nodeId": "node_id_that_shows_this",
      "narrationIndex": 0
    }}
  ]
}}

Respond ONLY with valid JSON. No explanations, no markdown code blocks, just the JSON object."""

    return prompt


def call_openai_for_scene_graph(pdf_structure: Dict[str, Any], retry_count: int = 2) -> Dict[str, Any]:
    """Call OpenAI API to generate scene graph. Retries with fallback prompt if invalid JSON."""
    # Use enhanced scene generator for better results
    try:
        from enhanced_scene_generator import generate_scene_graph
        return generate_scene_graph(pdf_structure, retry_count)
    except ImportError:
        print("Using fallback scene generator")
        pass
    
    prompt = generate_openai_prompt(pdf_structure)
    
    for attempt in range(retry_count + 1):
        try:
            response = openai_client.chat.completions.create(
                model=os.getenv("OPENAI_MODEL", "gpt-4-turbo-preview"),
                messages=[
                    {"role": "system", "content": "You are an expert 3D animation director. Generate only valid JSON output."},
                    {"role": "user", "content": prompt}
                ],
                temperature=0.7,
                max_tokens=4000,
                response_format={"type": "json_object"}
            )
            
            content = response.choices[0].message.content.strip()
            
            # Remove markdown code blocks if present
            if content.startswith("```"):
                content = content.split("```")[1]
                if content.startswith("json"):
                    content = content[4:]
                content = content.strip()
            
            # Parse JSON
            result = json.loads(content)
            
            # Validate scene graph
            if "sceneGraph" in result:
                validate(instance=result["sceneGraph"], schema=SCENE_GRAPH_SCHEMA)
            else:
                # If sceneGraph is at root level
                validate(instance=result, schema=SCENE_GRAPH_SCHEMA)
                result = {"sceneGraph": result, "checklist": result.get("checklist", [])}
            
            return result
            
        except json.JSONDecodeError as e:
            print(f"JSON decode error (attempt {attempt + 1}/{retry_count + 1}): {e}")
            if attempt < retry_count:
                # Use simpler fallback prompt
                prompt = f"""Convert this PDF content into a simple 3D scene JSON.

Content: {pdf_structure['full_text'][:4000]}

Create a minimal scene with:
- 3-5 nodes (3D objects)
- 3-5 actions (show/hide animations)
- Simple camera path
- Narration text with timings
- Duration: 60 seconds
- Checklist of key facts

Output ONLY valid JSON:
{{
  "sceneGraph": {{
    "nodes": [{{"id": "1", "type": "model", "name": "main_object", "position": [0,0,0], "asset": "object_name"}}],
    "actions": [{{"id": "a1", "type": "show", "targetNodeId": "1", "startTime": 0, "duration": 1}}],
    "camera": {{"path": [{{"time": 0, "position": [0,0,5], "target": [0,0,0]}}]}},
    "narration": [{{"text": "Introduction", "startTime": 0, "duration": 5}}],
    "duration": 60
  }},
  "checklist": [{{"fact": "Key fact", "covered": true, "timeAnchor": 5}}]
}}"""
                continue
            else:
                raise
        
        except ValidationError as e:
            print(f"Validation error (attempt {attempt + 1}/{retry_count + 1}): {e}")
            if attempt < retry_count:
                continue
            else:
                raise
        
        except Exception as e:
            print(f"OpenAI API error: {e}")
            if attempt < retry_count:
                import time
                time.sleep(2)
                continue
            else:
                raise
    
    raise Exception("Failed to generate valid scene graph after retries")


def update_job_progress(job_id: str, stage: str, percentage: int, message: str):
    """Update job progress in backend."""
    try:
        requests.patch(
            f"{BACKEND_URL}/api/jobs/{job_id}/progress",
            json={
                "stage": stage,
                "percentage": percentage,
                "message": message
            },
            timeout=5
        )
    except Exception as e:
        print(f"Warning: Could not update job progress: {e}")


def save_job_result(job_id: str, scene_graph: Dict, checklist: List[Dict]):
    """Save final job result to backend."""
    try:
        requests.post(
            f"{BACKEND_URL}/api/jobs/{job_id}/complete",
            json={
                "sceneGraph": scene_graph,
                "checklist": checklist,
                "status": "completed"
            },
            timeout=10
        )
    except Exception as e:
        print(f"Error saving job result: {e}")
        raise


def process_pdf_job(job_id: str, pdf_path: str, original_filename: str):
    """Main function to process a PDF job."""
    print(f"Processing job {job_id}: {pdf_path}")
    
    try:
        # Stage 1: Parsing
        update_job_progress(job_id, "parsing", 20, "Extracting PDF structure...")
        pdf_structure = extract_pdf_structure(pdf_path)
        print(f"Extracted {len(pdf_structure['text'])} pages, {len(pdf_structure['headings'])} headings")
        
        # Stage 2: Scene graph generation
        update_job_progress(job_id, "generating", 40, "Generating 3D scene graph with AI...")
        result = call_openai_for_scene_graph(pdf_structure)
        
        scene_graph = result.get("sceneGraph", result)
        checklist = result.get("checklist", [])
        
        # Stage 3: Asset fetching preparation
        update_job_progress(job_id, "generating", 80, "Preparing assets...")
        
        # Stage 4: Save results
        update_job_progress(job_id, "generating", 90, "Saving results...")
        save_job_result(job_id, scene_graph, checklist)
        
        update_job_progress(job_id, "completed", 100, "Processing complete!")
        print(f"✅ Job {job_id} completed successfully")
        
        return {
            "success": True,
            "sceneGraph": scene_graph,
            "checklist": checklist
        }
        
    except Exception as e:
        print(f"❌ Error processing job {job_id}: {e}")
        
        # Update job with error
        try:
            requests.post(
                f"{BACKEND_URL}/api/jobs/{job_id}/fail",
                json={"error": str(e)},
                timeout=5
            )
        except:
            pass
        
        return {
            "success": False,
            "error": str(e)
        }


if __name__ == "__main__":
    # Command-line interface for testing
    if len(sys.argv) < 3:
        print("Usage: python process_pdf_job.py <job_id> <pdf_path>")
        sys.exit(1)
    
    job_id = sys.argv[1]
    pdf_path = sys.argv[2]
    
    result = process_pdf_job(job_id, pdf_path, os.path.basename(pdf_path))
    print(json.dumps(result, indent=2))

