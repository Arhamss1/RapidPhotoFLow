/**
 * StatusBadge component for displaying photo status with appropriate styling.
 * 
 * Maps PhotoStatus enum to visual indicators with colors and animations.
 */

import React from 'react';
import { PhotoStatus } from '../../types';
import './StatusBadge.css';

interface StatusBadgeProps {
  status: PhotoStatus;
  size?: 'sm' | 'md';
}

export const StatusBadge: React.FC<StatusBadgeProps> = ({ 
  status, 
  size = 'md' 
}) => {
  const getStatusConfig = () => {
    switch (status) {
      case PhotoStatus.UPLOADED:
        return { label: 'Uploaded', variant: 'gray' };
      case PhotoStatus.QUEUED:
        return { label: 'Queued', variant: 'blue' };
      case PhotoStatus.PROCESSING:
        return { label: 'Processing', variant: 'amber', animated: true };
      case PhotoStatus.COMPLETED:
        return { label: 'Completed', variant: 'green' };
      case PhotoStatus.FAILED:
        return { label: 'Failed', variant: 'red' };
      default:
        return { label: status, variant: 'gray' };
    }
  };

  const config = getStatusConfig();
  const classes = [
    'status-badge',
    `status-badge-${size}`,
    `status-badge-${config.variant}`,
    config.animated ? 'status-badge-animated' : '',
  ].filter(Boolean).join(' ');

  return (
    <span className={classes}>
      {config.animated && <span className="status-badge-dot pulse" />}
      {config.label}
    </span>
  );
};

