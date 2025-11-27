/**
 * Custom React hook for managing photo state and polling.
 * 
 * This hook provides:
 * - Automatic polling every 3 seconds
 * - Loading and error states
 * - Photo CRUD operations
 * 
 * Demonstrates clean separation of data fetching logic from UI.
 */

import { useState, useEffect, useCallback } from 'react';
import { Photo, CreatePhotoRequest, PhotoStatus } from '../types';
import { photoApi } from '../services/api';

const POLL_INTERVAL = 3000; // 3 seconds

export const usePhotos = () => {
  const [photos, setPhotos] = useState<Photo[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);

  /**
   * Fetch all photos from the API
   */
  const fetchPhotos = useCallback(async () => {
    try {
      const data = await photoApi.getAllPhotos();
      setPhotos(data);
      setError(null);
    } catch (err) {
      console.error('Error fetching photos:', err);
      setError('Failed to fetch photos');
    } finally {
      setLoading(false);
    }
  }, []);

  /**
   * Create a new photo
   */
  const createPhoto = async (request: CreatePhotoRequest): Promise<Photo> => {
    try {
      const newPhoto = await photoApi.createPhoto(request);
      // Optimistically update local state
      setPhotos(prev => [newPhoto, ...prev]);
      return newPhoto;
    } catch (err) {
      console.error('Error creating photo:', err);
      throw err;
    }
  };

  /**
   * Get photos by status (filtered locally for performance)
   */
  const getPhotosByStatus = useCallback((status: PhotoStatus): Photo[] => {
    return photos.filter(photo => photo.status === status);
  }, [photos]);

  /**
   * Get photos in non-terminal states (for queue view)
   */
  const getActivePhotos = useCallback((): Photo[] => {
    return photos.filter(photo => 
      photo.status === 'UPLOADED' ||
      photo.status === 'QUEUED' ||
      photo.status === 'PROCESSING'
    );
  }, [photos]);

  /**
   * Get completed/failed photos (for review view)
   */
  const getCompletedPhotos = useCallback((): Photo[] => {
    return photos.filter(photo => 
      photo.status === 'COMPLETED' ||
      photo.status === 'FAILED'
    );
  }, [photos]);

  /**
   * Set up polling on mount
   */
  useEffect(() => {
    // Initial fetch
    fetchPhotos();

    // Set up polling interval
    const intervalId = setInterval(fetchPhotos, POLL_INTERVAL);

    // Cleanup on unmount
    return () => clearInterval(intervalId);
  }, [fetchPhotos]);

  return {
    photos,
    loading,
    error,
    createPhoto,
    fetchPhotos,
    getPhotosByStatus,
    getActivePhotos,
    getCompletedPhotos,
  };
};

