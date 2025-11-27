/**
 * Custom React hook for managing event log state and polling.
 * 
 * This hook provides:
 * - Automatic polling every 3 seconds
 * - Loading and error states
 * - Event retrieval operations
 */

import { useState, useEffect, useCallback } from 'react';
import { PhotoEvent } from '../types';
import { eventApi } from '../services/api';

const POLL_INTERVAL = 3000; // 3 seconds

export const useEvents = () => {
  const [events, setEvents] = useState<PhotoEvent[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);

  /**
   * Fetch all events from the API
   */
  const fetchEvents = useCallback(async () => {
    try {
      const data = await eventApi.getAllEvents();
      setEvents(data);
      setError(null);
    } catch (err) {
      console.error('Error fetching events:', err);
      setError('Failed to fetch events');
    } finally {
      setLoading(false);
    }
  }, []);

  /**
   * Get recent events (limited to N)
   */
  const getRecentEvents = useCallback((limit: number = 20): PhotoEvent[] => {
    return events.slice(0, limit);
  }, [events]);

  /**
   * Set up polling on mount
   */
  useEffect(() => {
    // Initial fetch
    fetchEvents();

    // Set up polling interval
    const intervalId = setInterval(fetchEvents, POLL_INTERVAL);

    // Cleanup on unmount
    return () => clearInterval(intervalId);
  }, [fetchEvents]);

  return {
    events,
    loading,
    error,
    fetchEvents,
    getRecentEvents,
  };
};

