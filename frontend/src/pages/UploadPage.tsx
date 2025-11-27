/**
 * Upload Photos page - allows users to select and upload multiple photos.
 * 
 * Features:
 * - Multiple file selection
 * - Preview of selected files
 * - Upload to backend
 * - Event log display
 */

import React, { useState, useRef } from 'react';
import { usePhotos } from '../hooks/usePhotos';
import { Button } from '../components/ui/Button';
import { Card } from '../components/ui/Card';
import { EventLog } from '../components/EventLog';
import { PhotoFile } from '../types';
import './UploadPage.css';

export const UploadPage: React.FC = () => {
  const { createPhoto } = usePhotos();
  const [selectedFiles, setSelectedFiles] = useState<PhotoFile[]>([]);
  const [uploading, setUploading] = useState(false);
  const fileInputRef = useRef<HTMLInputElement>(null);

  const handleFileSelect = async (event: React.ChangeEvent<HTMLInputElement>) => {
    const files = event.target.files;
    if (!files) return;

    const newFiles: PhotoFile[] = await Promise.all(
      Array.from(files).map(async (file) => ({
        file,
        previewUrl: await fileToDataURL(file),
      }))
    );

    setSelectedFiles(prev => [...prev, ...newFiles]);
  };

  const handleRemoveFile = (index: number) => {
    setSelectedFiles(prev => {
      const updated = [...prev];
      updated.splice(index, 1);
      return updated;
    });
  };

  /**
   * Convert a File to a base64 data URL with optional resizing
   * Resizes large images to max 1200px width to keep file sizes reasonable
   */
  const fileToDataURL = (file: File): Promise<string> => {
    return new Promise((resolve, reject) => {
      const reader = new FileReader();
      reader.onload = (e) => {
        const img = new Image();
        img.onload = () => {
          // Resize if image is too large
          const maxWidth = 1200;
          const maxHeight = 1200;
          let width = img.width;
          let height = img.height;

          if (width > maxWidth || height > maxHeight) {
            if (width > height) {
              height = (height * maxWidth) / width;
              width = maxWidth;
            } else {
              width = (width * maxHeight) / height;
              height = maxHeight;
            }
          }

          // Create canvas and resize
          const canvas = document.createElement('canvas');
          canvas.width = width;
          canvas.height = height;
          const ctx = canvas.getContext('2d');
          
          if (!ctx) {
            reject(new Error('Failed to get canvas context'));
            return;
          }

          ctx.drawImage(img, 0, 0, width, height);
          
          // Convert to base64 with JPEG compression for smaller size
          const dataURL = canvas.toDataURL('image/jpeg', 0.85);
          resolve(dataURL);
        };
        img.onerror = reject;
        img.src = e.target?.result as string;
      };
      reader.onerror = reject;
      reader.readAsDataURL(file);
    });
  };

  const handleUpload = async () => {
    if (selectedFiles.length === 0) return;

    setUploading(true);

    try {
      // Upload all files concurrently
      const results = await Promise.allSettled(
        selectedFiles.map(photoFile =>
          createPhoto({
            filename: photoFile.file.name,
            fileUrl: photoFile.previewUrl, // Now a base64 data URL
          })
        )
      );

      // Check for failures
      const failures = results.filter(r => r.status === 'rejected');
      const successes = results.filter(r => r.status === 'fulfilled');

      if (failures.length > 0) {
        console.error('Some uploads failed:', failures);
        alert(`Successfully uploaded ${successes.length} of ${selectedFiles.length} photos. ${failures.length} failed.`);
      }

      // Clear selected files after upload attempt
      setSelectedFiles([]);

      // Reset file input
      if (fileInputRef.current) {
        fileInputRef.current.value = '';
      }
    } catch (error) {
      console.error('Upload failed:', error);
      alert('Failed to upload photos. Please try again.');
    } finally {
      setUploading(false);
    }
  };

  const handleDragOver = (e: React.DragEvent) => {
    e.preventDefault();
    e.stopPropagation();
  };

  const handleDrop = async (e: React.DragEvent) => {
    e.preventDefault();
    e.stopPropagation();

    const files = e.dataTransfer.files;
    if (!files) return;

    const imageFiles = Array.from(files).filter(file => file.type.startsWith('image/'));
    
    const newFiles: PhotoFile[] = await Promise.all(
      imageFiles.map(async (file) => ({
        file,
        previewUrl: await fileToDataURL(file),
      }))
    );

    setSelectedFiles(prev => [...prev, ...newFiles]);
  };

  return (
    <div className="upload-page">
      <h1>Upload Photos</h1>
      <p className="text-muted mb-4">
        Select multiple photos to upload. They will be automatically queued for processing.
      </p>

      <div className="upload-page-content">
        <div className="upload-page-main">
          <Card>
            <div
              className="upload-dropzone"
              onDragOver={handleDragOver}
              onDrop={handleDrop}
              onClick={() => fileInputRef.current?.click()}
            >
              <svg
                className="upload-dropzone-icon"
                fill="none"
                stroke="currentColor"
                viewBox="0 0 24 24"
              >
                <path
                  strokeLinecap="round"
                  strokeLinejoin="round"
                  strokeWidth={2}
                  d="M7 16a4 4 0 01-.88-7.903A5 5 0 1115.9 6L16 6a5 5 0 011 9.9M15 13l-3-3m0 0l-3 3m3-3v12"
                />
              </svg>
              <h3>Drag & drop photos here</h3>
              <p>or click to browse files</p>
              <Button variant="secondary" size="lg" type="button">
                Select Files
              </Button>
              <input
                ref={fileInputRef}
                type="file"
                accept="image/*"
                multiple
                onChange={handleFileSelect}
                style={{ display: 'none' }}
              />
            </div>
          </Card>

          {selectedFiles.length > 0 && (
            <Card className="upload-preview">
              <h3>Selected Photos ({selectedFiles.length})</h3>
              <div className="upload-preview-grid">
                {selectedFiles.map((photoFile, index) => (
                  <div key={index} className="upload-preview-item">
                    <img
                      src={photoFile.previewUrl}
                      alt={photoFile.file.name}
                      className="upload-preview-image"
                    />
                    <div className="upload-preview-info">
                      <p className="upload-preview-filename">
                        {photoFile.file.name}
                      </p>
                      <button
                        className="upload-preview-remove"
                        onClick={() => handleRemoveFile(index)}
                      >
                        Remove
                      </button>
                    </div>
                  </div>
                ))}
              </div>
              <div className="upload-preview-actions">
                <Button
                  variant="primary"
                  size="lg"
                  fullWidth
                  onClick={handleUpload}
                  loading={uploading}
                  disabled={uploading || selectedFiles.length === 0}
                >
                  Upload {selectedFiles.length} Photo{selectedFiles.length !== 1 ? 's' : ''}
                </Button>
              </div>
            </Card>
          )}
        </div>

        <div className="upload-page-sidebar">
          <EventLog limit={40} />
        </div>
      </div>
    </div>
  );
};

