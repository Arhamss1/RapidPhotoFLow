/**
 * API client for communicating with RapidPhotoFlow backend.
 * 
 * Uses Axios for HTTP requests with proper error handling
 * and type safety via TypeScript interfaces.
 */

import axios from 'axios';
import { Photo, PhotoEvent, CreatePhotoRequest, UpdateStatusRequest } from '../types';

const API_BASE_URL = 'http://localhost:8080/api';

// Configure axios instance with base URL
const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Photo API endpoints
export const photoApi = {
  /**
   * Get all photos
   */
  getAllPhotos: async (): Promise<Photo[]> => {
    const response = await apiClient.get<Photo[]>('/photos');
    return response.data;
  },

  /**
   * Get a single photo by ID
   */
  getPhotoById: async (id: number): Promise<Photo> => {
    const response = await apiClient.get<Photo>(`/photos/${id}`);
    return response.data;
  },

  /**
   * Create a new photo record
   */
  createPhoto: async (request: CreatePhotoRequest): Promise<Photo> => {
    const response = await apiClient.post<Photo>('/photos', request);
    return response.data;
  },

  /**
   * Update photo status (manual override)
   */
  updatePhotoStatus: async (id: number, request: UpdateStatusRequest): Promise<Photo> => {
    const response = await apiClient.patch<Photo>(`/photos/${id}/status`, request);
    return response.data;
  },
};

// Event API endpoints
export const eventApi = {
  /**
   * Get all workflow events (limited to recent 100)
   */
  getAllEvents: async (): Promise<PhotoEvent[]> => {
    const response = await apiClient.get<PhotoEvent[]>('/events');
    return response.data;
  },

  /**
   * Get events for a specific photo
   */
  getEventsByPhotoId: async (photoId: number): Promise<PhotoEvent[]> => {
    const response = await apiClient.get<PhotoEvent[]>(`/events/photo/${photoId}`);
    return response.data;
  },
};

export default apiClient;

