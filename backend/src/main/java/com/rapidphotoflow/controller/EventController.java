package com.rapidphotoflow.controller;

import com.rapidphotoflow.dto.PhotoEventDTO;
import com.rapidphotoflow.service.EventService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for PhotoEvent (workflow log) endpoints.
 * 
 * Base path: /api/events
 * 
 * This controller provides read-only access to the event log,
 * which tracks all status transitions and significant actions.
 */
@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
@Slf4j
public class EventController {
    
    private final EventService eventService;
    
    /**
     * Get all workflow events, ordered by timestamp (newest first).
     * Limited to most recent 100 events for performance.
     * 
     * GET /api/events
     * 
     * @return 200 OK with list of event DTOs
     */
    @GetMapping
    public ResponseEntity<List<PhotoEventDTO>> getAllEvents() {
        log.debug("Fetching all events");
        List<PhotoEventDTO> events = eventService.getAllEvents();
        return ResponseEntity.ok(events);
    }
    
    /**
     * Get all events for a specific photo.
     * 
     * GET /api/events/photo/{photoId}
     * 
     * @param photoId - ID of the photo
     * @return 200 OK with list of event DTOs for that photo
     */
    @GetMapping("/photo/{photoId}")
    public ResponseEntity<List<PhotoEventDTO>> getEventsByPhotoId(@PathVariable Long photoId) {
        log.debug("Fetching events for photo: id={}", photoId);
        List<PhotoEventDTO> events = eventService.getEventsByPhotoId(photoId);
        return ResponseEntity.ok(events);
    }
}

