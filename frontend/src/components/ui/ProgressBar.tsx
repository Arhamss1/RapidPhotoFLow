/**
 * ProgressBar component for showing processing progress.
 * 
 * Displays a visual progress bar with percentage and status information.
 */

import React from 'react';
import './ProgressBar.css';

interface ProgressBarProps {
  current: number;
  total: number;
  label?: string;
  showPercentage?: boolean;
  showCounts?: boolean;
  variant?: 'primary' | 'success' | 'warning';
}

export const ProgressBar: React.FC<ProgressBarProps> = ({
  current,
  total,
  label = 'Progress',
  showPercentage = true,
  showCounts = true,
  variant = 'primary',
}) => {
  const percentage = total > 0 ? Math.round((current / total) * 100) : 0;
  const isComplete = current === total && total > 0;

  return (
    <div className="progress-bar-container">
      <div className="progress-bar-header">
        <span className="progress-bar-label">{label}</span>
        <div className="progress-bar-stats">
          {showCounts && (
            <span className="progress-bar-counts">
              {current} / {total}
            </span>
          )}
          {showPercentage && (
            <span className={`progress-bar-percentage ${isComplete ? 'complete' : ''}`}>
              {percentage}%
            </span>
          )}
        </div>
      </div>
      <div className="progress-bar-track">
        <div
          className={`progress-bar-fill progress-bar-fill-${variant} ${isComplete ? 'complete' : ''}`}
          style={{ width: `${percentage}%` }}
        >
          {percentage > 10 && (
            <span className="progress-bar-fill-text">{percentage}%</span>
          )}
        </div>
      </div>
      {isComplete && total > 0 && (
        <div className="progress-bar-complete-message">
          ✓ All photos processed
        </div>
      )}
    </div>
  );
};

