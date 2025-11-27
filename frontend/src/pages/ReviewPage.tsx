/**
 * Review Photos page - displays completed and failed photos.
 * 
 * Shows photos in terminal states (COMPLETED, FAILED)
 * with gallery view and status information.
 */

import React, { useState } from 'react';
import { usePhotos } from '../hooks/usePhotos';
import { Card } from '../components/ui/Card';
import { StatusBadge } from '../components/ui/StatusBadge';
import { EventLog } from '../components/EventLog';
import { PhotoStatus } from '../types';
import './ReviewPage.css';

type FilterType = 'all' | 'completed' | 'failed';

export const ReviewPage: React.FC = () => {
  const { getCompletedPhotos, loading } = usePhotos();
  const [filter, setFilter] = useState<FilterType>('all');
  
  const completedPhotos = getCompletedPhotos();
  
  const filteredPhotos = completedPhotos.filter(photo => {
    if (filter === 'all') return true;
    if (filter === 'completed') return photo.status === 'COMPLETED';
    if (filter === 'failed') return photo.status === 'FAILED';
    return true;
  });

  const completedCount = completedPhotos.filter(p => p.status === 'COMPLETED').length;
  const failedCount = completedPhotos.filter(p => p.status === 'FAILED').length;

  if (loading) {
    return (
      <div className="review-page">
        <h1>Review Photos</h1>
        <div className="review-page-loading">
          <span className="spinner" />
          <span>Loading photos...</span>
        </div>
      </div>
    );
  }

  return (
    <div className="review-page">
      <h1>Review Photos</h1>
      <p className="text-muted mb-4">
        View all processed photos. Filter by status to see successful or failed processing results.
      </p>

      <div className="review-page-content">
        <div className="review-page-main">
          <Card className="review-page-filters">
            <div className="review-filter-buttons">
              <button
                className={`review-filter-button ${filter === 'all' ? 'active' : ''}`}
                onClick={() => setFilter('all')}
              >
                All ({completedPhotos.length})
              </button>
              <button
                className={`review-filter-button ${filter === 'completed' ? 'active' : ''}`}
                onClick={() => setFilter('completed')}
              >
                Completed ({completedCount})
              </button>
              <button
                className={`review-filter-button ${filter === 'failed' ? 'active' : ''}`}
                onClick={() => setFilter('failed')}
              >
                Failed ({failedCount})
              </button>
            </div>
          </Card>

          {filteredPhotos.length === 0 ? (
            <Card>
              <div className="review-page-empty">
                <svg
                  className="review-page-empty-icon"
                  fill="none"
                  stroke="currentColor"
                  viewBox="0 0 24 24"
                >
                  <path
                    strokeLinecap="round"
                    strokeLinejoin="round"
                    strokeWidth={2}
                    d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z"
                  />
                </svg>
                <h3>No photos yet</h3>
                <p>
                  {filter === 'all' 
                    ? 'Upload photos to see them here after processing.'
                    : `No ${filter} photos yet.`
                  }
                </p>
              </div>
            </Card>
          ) : (
            <div className="review-page-gallery">
              {filteredPhotos.map((photo) => (
                <Card key={photo.id} className="review-photo-card">
                  {photo.fileUrl && (
                    <div className="review-photo-image-wrapper">
                      <img
                        src={photo.fileUrl}
                        alt={photo.filename}
                        className="review-photo-image"
                      />
                      <div className="review-photo-overlay">
                        <StatusBadge status={photo.status} />
                      </div>
                    </div>
                  )}
                  <div className="review-photo-info">
                    <h4 className="review-photo-filename">{photo.filename}</h4>
                    <div className="review-photo-meta">
                      <span className="review-photo-time">
                        {new Date(photo.updatedAt).toLocaleString()}
                      </span>
                      {photo.status === 'FAILED' && photo.errorMessage && (
                        <span className="review-photo-error">
                          Error: {photo.errorMessage}
                        </span>
                      )}
                    </div>
                  </div>
                </Card>
              ))}
            </div>
          )}

          <Card className="review-page-summary">
            <h3>Summary</h3>
            <div className="review-summary-grid">
              <div className="review-summary-item">
                <span className="review-summary-value">{completedPhotos.length}</span>
                <span className="review-summary-label">Total Processed</span>
              </div>
              <div className="review-summary-item">
                <span className="review-summary-value review-summary-value-success">
                  {completedCount}
                </span>
                <span className="review-summary-label">Successful</span>
              </div>
              <div className="review-summary-item">
                <span className="review-summary-value review-summary-value-danger">
                  {failedCount}
                </span>
                <span className="review-summary-label">Failed</span>
              </div>
              <div className="review-summary-item">
                <span className="review-summary-value">
                  {completedPhotos.length > 0 
                    ? Math.round((completedCount / completedPhotos.length) * 100)
                    : 0}%
                </span>
                <span className="review-summary-label">Success Rate</span>
              </div>
            </div>
          </Card>
        </div>

        <div className="review-page-sidebar">
          <EventLog limit={40} />
        </div>
      </div>
    </div>
  );
};

