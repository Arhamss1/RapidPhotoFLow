/**
 * TypeScript type definitions for RapidPhotoFlow frontend.
 * 
 * These mirror the backend DTOs, providing type safety
 * across the entire frontend application.
 */

export enum PhotoStatus {
  UPLOADED = 'UPLOADED',
  QUEUED = 'QUEUED',
  PROCESSING = 'PROCESSING',
  COMPLETED = 'COMPLETED',
  FAILED = 'FAILED'
}

export interface Photo {
  id: number;
  filename: string;
  fileUrl: string | null;
  status: PhotoStatus;
  uploadTime: string;
  updatedAt: string;
  errorMessage: string | null;
}

export interface PhotoEvent {
  id: number;
  photoId: number;
  photoFilename: string;
  statusBefore: PhotoStatus | null;
  statusAfter: PhotoStatus;
  timestamp: string;
  message: string;
}

export interface CreatePhotoRequest {
  filename: string;
  fileUrl?: string;
}

export interface UpdateStatusRequest {
  status: PhotoStatus;
  errorMessage?: string;
}

/**
 * Helper type for file uploads with preview URLs
 */
export interface PhotoFile {
  file: File;
  previewUrl: string;
}

