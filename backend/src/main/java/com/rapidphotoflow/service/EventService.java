package com.rapidphotoflow.service;

import com.rapidphotoflow.domain.PhotoEvent;
import com.rapidphotoflow.domain.PhotoStatus;
import com.rapidphotoflow.dto.PhotoEventDTO;
import com.rapidphotoflow.repository.PhotoEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for PhotoEvent business logic.
 * 
 * This service handles event logging for the workflow audit trail.
 * PhotoEvents are immutable records that provide visibility into
 * all state transitions and actions in the system.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EventService {
    
    private final PhotoEventRepository eventRepository;
    
    /**
     * Log a photo workflow event.
     * 
     * This creates an immutable audit record of a status transition
     * or significant action in the photo processing workflow.
     */
    @Transactional
    public PhotoEventDTO logPhotoEvent(
            Long photoId,
            String photoFilename,
            PhotoStatus statusBefore,
            PhotoStatus statusAfter,
            String message) {
        
        PhotoEvent event = PhotoEvent.builder()
                .photoId(photoId)
                .photoFilename(photoFilename)
                .statusBefore(statusBefore)
                .statusAfter(statusAfter)
                .timestamp(LocalDateTime.now())
                .message(message)
                .build();
        
        PhotoEvent saved = eventRepository.save(event);
        
        log.debug("Logged event: photoId={}, {} -> {}, message='{}'", 
                  photoId, statusBefore, statusAfter, message);
        
        return toDTO(saved);
    }
    
    /**
     * Get all events, ordered by timestamp (newest first).
     * Limited to most recent 100 for performance.
     */
    @Transactional(readOnly = true)
    public List<PhotoEventDTO> getAllEvents() {
        return eventRepository.findTop100ByOrderByTimestampDesc()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Get all events for a specific photo.
     */
    @Transactional(readOnly = true)
    public List<PhotoEventDTO> getEventsByPhotoId(Long photoId) {
        return eventRepository.findByPhotoIdOrderByTimestampDesc(photoId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Convert entity to DTO.
     */
    private PhotoEventDTO toDTO(PhotoEvent event) {
        return PhotoEventDTO.builder()
                .id(event.getId())
                .photoId(event.getPhotoId())
                .photoFilename(event.getPhotoFilename())
                .statusBefore(event.getStatusBefore())
                .statusAfter(event.getStatusAfter())
                .timestamp(event.getTimestamp())
                .message(event.getMessage())
                .build();
    }
}

