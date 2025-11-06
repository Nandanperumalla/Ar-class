import { useState, useRef } from 'react';
import { useNavigate } from 'react-router-dom';
import './UploadScreen.css';

const BACKEND_URL = import.meta.env.VITE_BACKEND_URL || 'http://localhost:3001';

export default function EnhancedUploadScreen() {
  const [uploading, setUploading] = useState(false);
  const [progress, setProgress] = useState(0);
  const [status, setStatus] = useState('');
  const [jobId, setJobId] = useState(null);
  const [dragActive, setDragActive] = useState(false);
  const fileInputRef = useRef(null);
  const navigate = useNavigate();

  const handleFileSelect = async (file) => {
    if (!file || file.type !== 'application/pdf') {
      alert('Please select a PDF file');
      return;
    }

    setUploading(true);
    setProgress(0);
    setStatus('Uploading PDF...');

    const formData = new FormData();
    formData.append('pdf', file);

    try {
      // Upload PDF
      const uploadResponse = await fetch(`${BACKEND_URL}/api/upload-pdf`, {
        method: 'POST',
        body: formData
      });

      if (!uploadResponse.ok) {
        throw new Error('Upload failed');
      }

      const { jobId: newJobId } = await uploadResponse.json();
      setJobId(newJobId);
      setStatus('Processing PDF...');
      setProgress(10);

      // Poll for job status
      pollJobStatus(newJobId);
    } catch (error) {
      console.error('Upload error:', error);
      setStatus('Upload failed. Please try again.');
      setUploading(false);
    }
  };

  const pollJobStatus = async (id) => {
    const pollInterval = setInterval(async () => {
      try {
        const response = await fetch(`${BACKEND_URL}/api/jobs/${id}`);
        const job = await response.json();

        setProgress(job.progress?.percentage || 0);
        setStatus(job.progress?.message || 'Processing...');

        if (job.status === 'completed') {
          clearInterval(pollInterval);
          setStatus('Processing complete!');
          setProgress(100);
          setTimeout(() => {
            navigate(`/scene/${id}`);
          }, 1500);
        } else if (job.status === 'failed') {
          clearInterval(pollInterval);
          setStatus(`Processing failed: ${job.error || 'Unknown error'}`);
          setUploading(false);
        }
      } catch (error) {
        console.error('Polling error:', error);
        clearInterval(pollInterval);
        setStatus('Error checking status');
        setUploading(false);
      }
    }, 2000); // Poll every 2 seconds
  };

  const handleDrag = (e) => {
    e.preventDefault();
    e.stopPropagation();
    if (e.type === 'dragenter' || e.type === 'dragover') {
      setDragActive(true);
    } else if (e.type === 'dragleave') {
      setDragActive(false);
    }
  };

  const handleDrop = (e) => {
    e.preventDefault();
    e.stopPropagation();
    setDragActive(false);

    if (e.dataTransfer.files && e.dataTransfer.files[0]) {
      handleFileSelect(e.dataTransfer.files[0]);
    }
  };

  return (
    <div className="upload-screen">
      <div className="upload-container">
        <div className="upload-header">
          <div className="logo-animation">
            <div className="logo-circle">
              <span className="logo-icon">📚</span>
            </div>
          </div>
          <h1 className="upload-title">Upload PDF</h1>
          <p className="upload-subtitle">
            Transform your educational PDF into an interactive 3D animated scene
          </p>
        </div>

        <div
          className={`upload-zone ${dragActive ? 'drag-active' : ''} ${uploading ? 'uploading' : ''}`}
          onDragEnter={handleDrag}
          onDragLeave={handleDrag}
          onDragOver={handleDrag}
          onDrop={handleDrop}
          onClick={() => !uploading && fileInputRef.current?.click()}
        >
          <input
            ref={fileInputRef}
            type="file"
            accept=".pdf"
            onChange={(e) => handleFileSelect(e.target.files?.[0])}
            style={{ display: 'none' }}
            disabled={uploading}
          />

          {!uploading ? (
            <>
              <div className="upload-icon">📄</div>
              <h2 className="upload-zone-title">
                Drop PDF here or click to browse
              </h2>
              <p className="upload-zone-subtitle">
                Supports educational PDFs with text content
              </p>
              <div className="upload-features">
                <div className="feature-item">
                  <span className="feature-icon">✨</span>
                  <span>AI-Powered</span>
                </div>
                <div className="feature-item">
                  <span className="feature-icon">🎬</span>
                  <span>3D Animation</span>
                </div>
                <div className="feature-item">
                  <span className="feature-icon">🎯</span>
                  <span>Interactive</span>
                </div>
              </div>
            </>
          ) : (
            <div className="upload-progress">
              <div className="progress-circle">
                <svg className="progress-ring" viewBox="0 0 120 120">
                  <circle
                    className="progress-ring-background"
                    cx="60"
                    cy="60"
                    r="54"
                    fill="none"
                    stroke="#e0e0e0"
                    strokeWidth="12"
                  />
                  <circle
                    className="progress-ring-foreground"
                    cx="60"
                    cy="60"
                    r="54"
                    fill="none"
                    stroke="#6C5CE7"
                    strokeWidth="12"
                    strokeDasharray={`${2 * Math.PI * 54}`}
                    strokeDashoffset={`${2 * Math.PI * 54 * (1 - progress / 100)}`}
                    transform="rotate(-90 60 60)"
                  />
                </svg>
                <div className="progress-text">{progress}%</div>
              </div>
              <p className="progress-status">{status}</p>
              <div className="progress-stages">
                <div className={`stage ${progress >= 10 ? 'active' : ''}`}>📤 Upload</div>
                <div className={`stage ${progress >= 30 ? 'active' : ''}`}>🔍 Parse</div>
                <div className={`stage ${progress >= 60 ? 'active' : ''}`}>🤖 AI Generate</div>
                <div className={`stage ${progress >= 90 ? 'active' : ''}`}>🎨 Render</div>
              </div>
            </div>
          )}
        </div>

        {jobId && (
          <div className="job-info">
            <p>Job ID: <code>{jobId}</code></p>
            <button
              className="btn-secondary"
              onClick={() => navigate(`/checklist/${jobId}`)}
              disabled={progress < 100}
            >
              View Checklist
            </button>
          </div>
        )}

        <div className="upload-examples">
          <h3>Example PDFs that work great:</h3>
          <ul>
            <li>🌊 Water Cycle & Environmental Science</li>
            <li>🧬 Biology: Cells, Organs, Ecosystems</li>
            <li>⚛️ Chemistry: Atoms, Molecules, Reactions</li>
            <li>🌍 Geography: Earth Systems, Landforms</li>
            <li>📐 Physics: Motion, Energy, Forces</li>
          </ul>
        </div>
      </div>
    </div>
  );
}

