#!/usr/bin/env python3
"""
Worker that polls backend for jobs and processes them.
Run this in a separate process to continuously process PDF jobs.
"""

import requests
import time
import os
from dotenv import load_dotenv
from process_pdf_job import process_pdf_job

load_dotenv()

BACKEND_URL = os.getenv("BACKEND_URL", "http://localhost:3001")
POLL_INTERVAL = int(os.getenv("POLL_INTERVAL", 5))  # seconds

def poll_for_jobs():
    """Continuously poll backend for new jobs."""
    print(f"🔍 Polling backend at {BACKEND_URL} for jobs...")
    print(f"⏱️  Poll interval: {POLL_INTERVAL} seconds")
    
    while True:
        try:
            response = requests.get(f"{BACKEND_URL}/api/queue/pop", timeout=10)
            
            if response.status_code == 200:
                job = response.json()
                print(f"📄 Processing job: {job['jobId']}")
                
                # Process job (blocking)
                process_pdf_job(
                    job['jobId'],
                    job['pdfPath'],
                    job.get('originalFilename', 'document.pdf')
                )
                
                print(f"✅ Job {job['jobId']} completed")
            elif response.status_code == 204:
                # No jobs available
                pass
            else:
                print(f"⚠️  Unexpected response: {response.status_code}")
                
        except requests.exceptions.RequestException as e:
            print(f"❌ Error polling backend: {e}")
        except KeyboardInterrupt:
            print("\n🛑 Stopping worker...")
            break
        except Exception as e:
            print(f"❌ Unexpected error: {e}")
        
        time.sleep(POLL_INTERVAL)

if __name__ == '__main__':
    poll_for_jobs()

