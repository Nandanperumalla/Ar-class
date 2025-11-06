import './SceneControls.css';

export default function SceneControls({
  isPlaying,
  currentTime,
  duration,
  narration,
  onPlayPause,
  onTimeChange,
  onStepForward,
  onStepBackward
}) {
  const formatTime = (seconds) => {
    const mins = Math.floor(seconds / 60);
    const secs = Math.floor(seconds % 60);
    return `${mins}:${secs.toString().padStart(2, '0')}`;
  };

  const getCurrentNarration = () => {
    if (!narration) return null;
    return narration.find(
      (n) => currentTime >= n.startTime && currentTime <= n.startTime + n.duration
    );
  };

  const currentNarration = getCurrentNarration();
  const progress = duration > 0 ? (currentTime / duration) * 100 : 0;

  return (
    <div className="scene-controls">
      <div className="controls-main">
        <button onClick={onStepBackward} className="control-btn">
          ⏮
        </button>
        <button onClick={onPlayPause} className="control-btn play-pause">
          {isPlaying ? '⏸' : '▶'}
        </button>
        <button onClick={onStepForward} className="control-btn">
          ⏭
        </button>
        
        <div className="time-display">
          <span>{formatTime(currentTime)}</span>
          <span className="time-separator">/</span>
          <span>{formatTime(duration)}</span>
        </div>
      </div>

      <div className="progress-container">
        <input
          type="range"
          min="0"
          max={duration}
          value={currentTime}
          onChange={(e) => onTimeChange(parseFloat(e.target.value))}
          className="progress-slider"
          style={{
            background: `linear-gradient(to right, var(--purple-primary) 0%, var(--purple-primary) ${progress}%, var(--border-color) ${progress}%, var(--border-color) 100%)`
          }}
        />
      </div>

      {currentNarration && (
        <div className="narration-display">
          <p>{currentNarration.text}</p>
        </div>
      )}
    </div>
  );
}

