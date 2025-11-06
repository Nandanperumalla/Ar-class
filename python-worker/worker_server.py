#!/usr/bin/env python3
"""
Flask server that polls for jobs and processes them.
Can also be called directly by backend.
"""

from flask import Flask, request, jsonify
from flask_cors import CORS
import os
from dotenv import load_dotenv
from process_pdf_job import process_pdf_job
import threading

load_dotenv()

app = Flask(__name__)
CORS(app)

@app.route('/api/process-job', methods=['POST'])
def handle_process_job():
    """Endpoint to process a job directly."""
    data = request.json
    job_id = data.get('jobId')
    pdf_path = data.get('pdfPath')
    original_filename = data.get('originalFilename', 'document.pdf')
    
    if not job_id or not pdf_path:
        return jsonify({"error": "Missing jobId or pdfPath"}), 400
    
    # Process in background thread
    thread = threading.Thread(
        target=process_pdf_job,
        args=(job_id, pdf_path, original_filename)
    )
    thread.start()
    
    return jsonify({
        "status": "processing",
        "jobId": job_id,
        "message": "Job processing started"
    }), 202

@app.route('/api/health', methods=['GET'])
def health():
    return jsonify({"status": "ok"}), 200

if __name__ == '__main__':
    port = int(os.getenv('WORKER_PORT', 8000))
    app.run(host='0.0.0.0', port=port, debug=True)

