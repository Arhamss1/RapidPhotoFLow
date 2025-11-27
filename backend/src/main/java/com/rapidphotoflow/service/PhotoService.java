package com.rapidphotoflow.service;

import com.rapidphotoflow.domain.Photo;
import com.rapidphotoflow.domain.PhotoStatus;
import com.rapidphotoflow.dto.CreatePhotoRequest;
import com.rapidphotoflow.dto.PhotoDTO;
import com.rapidphotoflow.dto.UpdateStatusRequest;
import com.rapidphotoflow.repository.PhotoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for Photo business logic.
 * 
 * This service handles all photo-related operations including:
 * - Creating new photo records
 * - Retrieving photos
 * - Updating photo status
 * - Converting between entities and DTOs
 * 
 * Applies Single Responsibility Principle - only photo domain logic here.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PhotoService {
    
    private final PhotoRepository photoRepository;
    private final EventService eventService;
    
    /**
     * Create a new photo record from upload request.
     * Initial status is UPLOADED.
     */
    @Transactional
    public PhotoDTO createPhoto(CreatePhotoRequest request) {
        Photo photo = Photo.builder()
                .filename(request.getFilename())
                .fileUrl(request.getFileUrl())
                .status(PhotoStatus.UPLOADED)
                .uploadTime(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        
        Photo saved = photoRepository.save(photo);
        
        // Log the upload event
        eventService.logPhotoEvent(
            saved.getId(),
            saved.getFilename(),
            null,
            PhotoStatus.UPLOADED,
            String.format("Photo '%s' uploaded", saved.getFilename())
        );
        
        log.info("Created new photo: id={}, filename={}", saved.getId(), saved.getFilename());
        
        return toDTO(saved);
    }
    
    /**
     * Get all photos, ordered by upload time (newest first).
     */
    @Transactional(readOnly = true)
    public List<PhotoDTO> getAllPhotos() {
        return photoRepository.findAllByOrderByUploadTimeDesc()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Get a single photo by ID.
     * 
     * @throws PhotoNotFoundException if photo doesn't exist
     */
    @Transactional(readOnly = true)
    public PhotoDTO getPhotoById(Long id) {
        Photo photo = photoRepository.findById(id)
                .orElseThrow(() -> new PhotoNotFoundException("Photo not found with id: " + id));
        return toDTO(photo);
    }
    
    /**
     * Update photo status (manual override).
     * This is primarily used for manual interventions; most transitions
     * happen automatically via the ProcessingScheduler.
     */
    @Transactional
    public PhotoDTO updatePhotoStatus(Long id, UpdateStatusRequest request) {
        Photo photo = photoRepository.findById(id)
                .orElseThrow(() -> new PhotoNotFoundException("Photo not found with id: " + id));
        
        PhotoStatus oldStatus = photo.getStatus();
        photo.updateStatus(request.getStatus(), request.getErrorMessage());
        
        Photo updated = photoRepository.save(photo);
        
        // Log the status change event
        eventService.logPhotoEvent(
            updated.getId(),
            updated.getFilename(),
            oldStatus,
            updated.getStatus(),
            String.format("Status manually changed from %s to %s", oldStatus, updated.getStatus())
        );
        
        log.info("Updated photo status: id={}, {} -> {}", id, oldStatus, updated.getStatus());
        
        return toDTO(updated);
    }
    
    /**
     * Find all photos with a specific status.
     * Used internally by the scheduler.
     */
    @Transactional(readOnly = true)
    public List<Photo> findPhotosByStatus(PhotoStatus status) {
        return photoRepository.findByStatus(status);
    }
    
    /**
     * Internal method to transition a photo to a new status.
     * Used by ProcessingScheduler.
     */
    @Transactional
    public void transitionPhotoStatus(Photo photo, PhotoStatus newStatus, String errorMessage) {
        PhotoStatus oldStatus = photo.getStatus();
        photo.updateStatus(newStatus, errorMessage);
        
        photoRepository.save(photo);
        
        // Log the transition event
        String message = buildTransitionMessage(photo.getFilename(), oldStatus, newStatus, errorMessage);
        eventService.logPhotoEvent(
            photo.getId(),
            photo.getFilename(),
            oldStatus,
            newStatus,
            message
        );
        
        log.info("Photo transition: id={}, filename={}, {} -> {}", 
                 photo.getId(), photo.getFilename(), oldStatus, newStatus);
    }
    
    /**
     * Convert entity to DTO.
     */
    private PhotoDTO toDTO(Photo photo) {
        return PhotoDTO.builder()
                .id(photo.getId())
                .filename(photo.getFilename())
                .fileUrl(photo.getFileUrl())
                .status(photo.getStatus())
                .uploadTime(photo.getUploadTime())
                .updatedAt(photo.getUpdatedAt())
                .errorMessage(photo.getErrorMessage())
                .build();
    }
    
    /**
     * Build human-readable transition message.
     */
    private String buildTransitionMessage(String filename, PhotoStatus from, PhotoStatus to, String errorMessage) {
        switch (to) {
            case QUEUED:
                return String.format("Photo '%s' queued for processing", filename);
            case PROCESSING:
                return String.format("Started processing photo '%s'", filename);
            case COMPLETED:
                return String.format("Photo '%s' completed successfully", filename);
            case FAILED:
                return String.format("Photo '%s' failed: %s", filename, 
                                   errorMessage != null ? errorMessage : "Unknown error");
            default:
                return String.format("Photo '%s' status changed: %s -> %s", filename, from, to);
        }
    }
    
    /**
     * Custom exception for photo not found scenarios.
     */
    public static class PhotoNotFoundException extends RuntimeException {
        public PhotoNotFoundException(String message) {
            super(message);
        }
    }
}

