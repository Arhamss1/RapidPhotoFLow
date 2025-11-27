/**
 * Processing Queue page - displays photos currently being processed.
 * 
 * Shows photos in UPLOADED, QUEUED, and PROCESSING states
 * with real-time status updates via polling.
 */

import React from 'react';
import { usePhotos } from '../hooks/usePhotos';
import { Card } from '../components/ui/Card';
import { StatusBadge } from '../components/ui/StatusBadge';
import { ProgressBar } from '../components/ui/ProgressBar';
import { EventLog } from '../components/EventLog';
import { PhotoStatus } from '../types';
import './QueuePage.css';

export const QueuePage: React.FC = () => {
  const { photos, getActivePhotos, loading } = usePhotos();
  const activePhotos = getActivePhotos();
  
  // Calculate processing progress
  const totalPhotos = photos.length;
  const processedPhotos = photos.filter(
    p => p.status === 'COMPLETED' || p.status === 'FAILED'
  ).length;
  const processingPhotos = photos.filter(p => p.status === 'PROCESSING').length;
  const queuedPhotos = photos.filter(p => p.status === 'QUEUED').length;
  const uploadedPhotos = photos.filter(p => p.status === 'UPLOADED').length;

  if (loading) {
    return (
      <div className="queue-page">
        <h1>Processing Queue</h1>
        <div className="queue-page-loading">
          <span className="spinner" />
          <span>Loading queue...</span>
        </div>
      </div>
    );
  }

  return (
    <div className="queue-page">
      <h1>Processing Queue</h1>
      <p className="text-muted mb-4">
        Photos currently being uploaded, queued, or processed. 
        Updates automatically every 3 seconds.
      </p>

      <div className="queue-page-content">
        <div className="queue-page-main">
          {/* Live Progress Indicator */}
          {totalPhotos > 0 && (
            <Card className="queue-page-progress">
              <ProgressBar
                current={processedPhotos}
                total={totalPhotos}
                label="Overall Processing Progress"
                showPercentage={true}
                showCounts={true}
                variant={processedPhotos === totalPhotos ? 'success' : 'primary'}
              />
              <div className="queue-page-progress-details">
                <div className="queue-progress-stat">
                  <span className="queue-progress-stat-icon">📤</span>
                  <span className="queue-progress-stat-value">{uploadedPhotos}</span>
                  <span className="queue-progress-stat-label">Uploaded</span>
                </div>
                <div className="queue-progress-stat">
                  <span className="queue-progress-stat-icon">⏳</span>
                  <span className="queue-progress-stat-value">{queuedPhotos}</span>
                  <span className="queue-progress-stat-label">Queued</span>
                </div>
                <div className="queue-progress-stat">
                  <span className="queue-progress-stat-icon">⚙️</span>
                  <span className="queue-progress-stat-value">{processingPhotos}</span>
                  <span className="queue-progress-stat-label">Processing</span>
                </div>
                <div className="queue-progress-stat">
                  <span className="queue-progress-stat-icon">✅</span>
                  <span className="queue-progress-stat-value">{processedPhotos}</span>
                  <span className="queue-progress-stat-label">Completed</span>
                </div>
              </div>
            </Card>
          )}

          {activePhotos.length === 0 ? (
            <Card>
              <div className="queue-page-empty">
                <svg
                  className="queue-page-empty-icon"
                  fill="none"
                  stroke="currentColor"
                  viewBox="0 0 24 24"
                >
                  <path
                    strokeLinecap="round"
                    strokeLinejoin="round"
                    strokeWidth={2}
                    d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z"
                  />
                </svg>
                <h3>Queue is empty</h3>
                <p>All photos have been processed. Upload more photos to see them here.</p>
              </div>
            </Card>
          ) : (
            <div className="queue-page-list">
              {activePhotos.map((photo) => (
                <Card key={photo.id} className="queue-item">
                  <div className="queue-item-content">
                    {photo.fileUrl && (
                      <img
                        src={photo.fileUrl}
                        alt={photo.filename}
                        className="queue-item-image"
                      />
                    )}
                    <div className="queue-item-info">
                      <h3 className="queue-item-filename">{photo.filename}</h3>
                      <div className="queue-item-meta">
                        <span className="queue-item-time">
                          Uploaded {new Date(photo.uploadTime).toLocaleTimeString()}
                        </span>
                        {photo.updatedAt !== photo.uploadTime && (
                          <span className="queue-item-time">
                            Updated {new Date(photo.updatedAt).toLocaleTimeString()}
                          </span>
                        )}
                      </div>
                    </div>
                    <div className="queue-item-status">
                      <StatusBadge status={photo.status} />
                    </div>
                  </div>
                </Card>
              ))}
            </div>
          )}

          <div className="queue-page-stats">
            <Card>
              <h3>Queue Statistics</h3>
              <div className="queue-stats-grid">
                <div className="queue-stat">
                  <span className="queue-stat-value">{activePhotos.length}</span>
                  <span className="queue-stat-label">Active Photos</span>
                </div>
                <div className="queue-stat">
                  <span className="queue-stat-value">
                    {activePhotos.filter(p => p.status === 'PROCESSING').length}
                  </span>
                  <span className="queue-stat-label">Currently Processing</span>
                </div>
                <div className="queue-stat">
                  <span className="queue-stat-value">
                    {activePhotos.filter(p => p.status === 'QUEUED').length}
                  </span>
                  <span className="queue-stat-label">In Queue</span>
                </div>
              </div>
            </Card>
          </div>
        </div>

        <div className="queue-page-sidebar">
          <EventLog limit={40} />
        </div>
      </div>
    </div>
  );
};

