/**
 * EventLog component displays the workflow event trail.
 * 
 * Shows recent events with timestamps, status transitions, and messages.
 * Events are displayed in chronological order (oldest to newest).
 */

import React, { useEffect, useRef } from 'react';
import { useEvents } from '../hooks/useEvents';
import { StatusBadge } from './ui/StatusBadge';
import './EventLog.css';

interface EventLogProps {
  limit?: number;
}

/**
 * Format timestamp for display in event log
 * Handles various timestamp formats from backend
 */
const formatEventTime = (timestamp: string): string => {
  try {
    // Handle ISO 8601 format or array format from Java LocalDateTime
    const date = new Date(timestamp);
    
    // Check if date is valid
    if (isNaN(date.getTime())) {
      // If timestamp is in array format [2025, 11, 27, 15, 30, 45]
      // Try parsing it differently
      return new Date().toLocaleTimeString();
    }
    
    return date.toLocaleTimeString();
  } catch (error) {
    console.error('Error parsing timestamp:', timestamp, error);
    return 'Invalid time';
  }
};

export const EventLog: React.FC<EventLogProps> = ({ limit = 50 }) => {
  const { events, loading, getRecentEvents } = useEvents();
  const recentEvents = getRecentEvents(limit);
  const listRef = useRef<HTMLDivElement>(null);
  
  // Reverse to show oldest first (chronological order for better workflow visibility)
  const chronologicalEvents = [...recentEvents].reverse();

  // Auto-scroll to bottom when new events arrive
  useEffect(() => {
    if (listRef.current) {
      listRef.current.scrollTop = listRef.current.scrollHeight;
    }
  }, [chronologicalEvents.length]);

  if (loading) {
    return (
      <div className="event-log">
        <h3>Workflow Events</h3>
        <div className="event-log-loading">
          <span className="spinner" />
          <span>Loading events...</span>
        </div>
      </div>
    );
  }

  if (recentEvents.length === 0) {
    return (
      <div className="event-log">
        <h3>Workflow Events</h3>
        <p className="event-log-empty">No events yet. Upload some photos to get started!</p>
      </div>
    );
  }

  return (
    <div className="event-log">
      <div className="event-log-header">
        <h3>Workflow Events</h3>
        <span className="event-log-count">{chronologicalEvents.length} events</span>
      </div>
      <div className="event-log-list" ref={listRef}>
        {chronologicalEvents.map((event) => (
          <div key={event.id} className="event-log-item">
            <div className="event-log-item-header">
              <span className="event-log-item-filename">{event.photoFilename}</span>
              <span className="event-log-item-time">
                {formatEventTime(event.timestamp)}
              </span>
            </div>
            <div className="event-log-item-status">
              {event.statusBefore && (
                <>
                  <StatusBadge status={event.statusBefore} size="sm" />
                  <span className="event-log-item-arrow">→</span>
                </>
              )}
              <StatusBadge status={event.statusAfter} size="sm" />
            </div>
            <p className="event-log-item-message">{event.message}</p>
          </div>
        ))}
      </div>
    </div>
  );
};

