import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import axios from 'axios';
import './UploadScreen.css';

const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:3001';

export default function UploadScreen() {
  const [file, setFile] = useState(null);
  const [uploading, setUploading] = useState(false);
  const [progress, setProgress] = useState({ stage: '', percentage: 0, message: '' });
  const [jobId, setJobId] = useState(null);
  const navigate = useNavigate();

  const handleFileChange = (e) => {
    const selectedFile = e.target.files[0];
    if (selectedFile && selectedFile.type === 'application/pdf') {
      setFile(selectedFile);
    } else {
      alert('Please select a PDF file');
    }
  };

  const handleUpload = async () => {
    if (!file) {
      alert('Please select a PDF file');
      return;
    }

    setUploading(true);
    setProgress({ stage: 'uploaded', percentage: 10, message: 'Uploading PDF...' });

    const formData = new FormData();
    formData.append('pdf', file);

    try {
      const response = await axios.post(`${API_URL}/api/upload-pdf`, formData, {
        headers: { 'Content-Type': 'multipart/form-data' },
        onUploadProgress: (progressEvent) => {
          const percentCompleted = Math.round(
            (progressEvent.loaded * 90) / progressEvent.total
          );
          setProgress({
            stage: 'uploading',
            percentage: percentCompleted,
            message: `Uploading... ${percentCompleted}%`
          });
        }
      });

      const { jobId: newJobId } = response.data;
      setJobId(newJobId);
      setProgress(response.data.progress || { stage: 'queued', percentage: 10, message: 'Queued for processing' });

      // Poll for job status
      pollJobStatus(newJobId);
    } catch (error) {
      console.error('Upload error:', error);
      alert('Failed to upload PDF: ' + (error.response?.data?.error || error.message));
      setUploading(false);
    }
  };

  const pollJobStatus = async (id) => {
    const pollInterval = setInterval(async () => {
      try {
        const response = await axios.get(`${API_URL}/api/jobs/${id}`);
        const { status, progress: jobProgress } = response.data;

        setProgress(jobProgress || { stage: status, percentage: 50, message: status });

        if (status === 'completed') {
          clearInterval(pollInterval);
          setUploading(false);
          navigate(`/scene/${id}`);
        } else if (status === 'failed') {
          clearInterval(pollInterval);
          setUploading(false);
          alert('Processing failed. Please try again.');
        }
      } catch (error) {
        console.error('Status poll error:', error);
      }
    }, 2000); // Poll every 2 seconds

    // Stop polling after 5 minutes
    setTimeout(() => clearInterval(pollInterval), 5 * 60 * 1000);
  };

  const getStageIcon = (stage) => {
    switch (stage) {
      case 'uploaded': return '📤';
      case 'parsing': return '📄';
      case 'generating': return '🎬';
      case 'completed': return '✅';
      default: return '⏳';
    }
  };

  return (
    <div className="upload-screen">
      <div className="upload-container">
        <div className="upload-header">
          <h1>ARClass</h1>
          <p className="subtitle">Transform PDFs into Interactive 3D Animations</p>
        </div>

        {!jobId ? (
          <div className="upload-section">
            <div className="file-upload-area">
              <input
                type="file"
                id="pdf-upload"
                accept=".pdf"
                onChange={handleFileChange}
                className="file-input"
              />
              <label htmlFor="pdf-upload" className="file-label">
                {file ? (
                  <>
                    <span className="file-icon">📄</span>
                    <span className="file-name">{file.name}</span>
                    <span className="file-size">{(file.size / 1024 / 1024).toFixed(2)} MB</span>
                  </>
                ) : (
                  <>
                    <span className="file-icon">📁</span>
                    <span>Click to select PDF or drag and drop</span>
                    <span className="file-hint">Maximum file size: 50MB</span>
                  </>
                )}
              </label>
            </div>

            <button
              onClick={handleUpload}
              disabled={!file || uploading}
              className="btn btn-primary upload-btn"
            >
              {uploading ? 'Uploading...' : 'Upload & Process'}
            </button>
          </div>
        ) : (
          <div className="progress-section">
            <div className="progress-card">
              <div className="progress-icon">{getStageIcon(progress.stage)}</div>
              <h2>{progress.message || 'Processing...'}</h2>
              <div className="progress-bar">
                <div
                  className="progress-fill"
                  style={{ width: `${progress.percentage}%` }}
                />
              </div>
              <p className="progress-percentage">{progress.percentage}%</p>
            </div>

            {progress.stage === 'completed' && (
              <div className="action-buttons">
                <button
                  onClick={() => navigate(`/scene/${jobId}`)}
                  className="btn btn-primary"
                >
                  View 3D Scene
                </button>
                <button
                  onClick={() => navigate(`/checklist/${jobId}`)}
                  className="btn btn-secondary"
                >
                  View Checklist
                </button>
              </div>
            )}
          </div>
        )}
      </div>
    </div>
  );
}

