package com.rapidphotoflow.controller;

import com.rapidphotoflow.dto.CreatePhotoRequest;
import com.rapidphotoflow.dto.PhotoDTO;
import com.rapidphotoflow.dto.UpdateStatusRequest;
import com.rapidphotoflow.service.PhotoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Photo management endpoints.
 * 
 * Base path: /api/photos
 * 
 * This controller handles:
 * - Creating new photo records (POST)
 * - Listing all photos (GET)
 * - Getting single photo (GET /{id})
 * - Updating photo status (PATCH /{id}/status)
 * 
 * Follows RESTful conventions and proper HTTP status codes.
 */
@RestController
@RequestMapping("/api/photos")
@RequiredArgsConstructor
@Slf4j
public class PhotoController {
    
    private final PhotoService photoService;
    
    /**
     * Create a new photo record.
     * 
     * POST /api/photos
     * 
     * @param request - contains filename and optional fileUrl
     * @return 201 Created with photo DTO
     */
    @PostMapping
    public ResponseEntity<PhotoDTO> createPhoto(@Valid @RequestBody CreatePhotoRequest request) {
        log.info("Creating photo: filename={}", request.getFilename());
        PhotoDTO created = photoService.createPhoto(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    /**
     * Get all photos, ordered by upload time (newest first).
     * 
     * GET /api/photos
     * 
     * @return 200 OK with list of photo DTOs
     */
    @GetMapping
    public ResponseEntity<List<PhotoDTO>> getAllPhotos() {
        log.debug("Fetching all photos");
        List<PhotoDTO> photos = photoService.getAllPhotos();
        return ResponseEntity.ok(photos);
    }
    
    /**
     * Get a single photo by ID.
     * 
     * GET /api/photos/{id}
     * 
     * @param id - photo ID
     * @return 200 OK with photo DTO, or 404 Not Found
     */
    @GetMapping("/{id}")
    public ResponseEntity<PhotoDTO> getPhotoById(@PathVariable Long id) {
        log.debug("Fetching photo: id={}", id);
        PhotoDTO photo = photoService.getPhotoById(id);
        return ResponseEntity.ok(photo);
    }
    
    /**
     * Update photo status (manual override).
     * 
     * PATCH /api/photos/{id}/status
     * 
     * This is primarily for admin/manual interventions.
     * Most status transitions happen automatically via the scheduler.
     * 
     * @param id - photo ID
     * @param request - contains new status and optional error message
     * @return 200 OK with updated photo DTO, or 404 Not Found
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<PhotoDTO> updatePhotoStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateStatusRequest request) {
        
        log.info("Updating photo status: id={}, status={}", id, request.getStatus());
        PhotoDTO updated = photoService.updatePhotoStatus(id, request);
        return ResponseEntity.ok(updated);
    }
}

