package com.rapidphotoflow.workflow;

import com.rapidphotoflow.domain.Photo;
import com.rapidphotoflow.domain.PhotoStatus;
import com.rapidphotoflow.service.PhotoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Random;

/**
 * Scheduled background processor for photo workflow simulation.
 * 
 * This component demonstrates an event-driven architecture pattern
 * by automatically transitioning photos through processing states:
 * 
 * UPLOADED -> QUEUED -> PROCESSING -> (COMPLETED or FAILED)
 * 
 * Runs every 3 seconds to simulate async processing.
 * In production, this would be replaced by actual message queue consumers
 * (e.g., RabbitMQ, Kafka) or AWS Step Functions.
 * 
 * Design note: Using @Scheduled is simple and effective for hackathon scope,
 * while still demonstrating understanding of async/event-driven patterns.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ProcessingScheduler {
    
    private final PhotoService photoService;
    private final Random random = new Random();
    
    /**
     * Maximum number of photos that can be in PROCESSING state simultaneously.
     * This creates a visible queue and prevents all photos from processing at once.
     */
    private static final int MAX_CONCURRENT_PROCESSING = 2;
    
    /**
     * Main processing loop - runs every 3 seconds.
     * 
     * This method finds photos in various states and transitions them
     * to the next state in the workflow.
     * 
     * IMPORTANT: Process in reverse order (PROCESSING first, then QUEUED, then UPLOADED)
     * to prevent photos from moving through multiple states in a single cycle.
     * This ensures the frontend can observe each state during polling.
     */
    @Scheduled(fixedDelay = 3000, initialDelay = 2000)
    public void processPhotos() {
        try {
            // Step 1: Move PROCESSING photos to COMPLETED or FAILED (process first to free up slots)
            processProcessingPhotos();
            
            // Step 2: Move QUEUED photos to PROCESSING
            processQueuedPhotos();
            
            // Step 3: Move UPLOADED photos to QUEUED
            processUploadedPhotos();
            
        } catch (Exception e) {
            log.error("Error in processing scheduler", e);
        }
    }
    
    /**
     * Transition UPLOADED photos to QUEUED status.
     * This simulates the photo being accepted into the processing queue.
     * Processes photos in batches for gradual, visible progress.
     */
    private void processUploadedPhotos() {
        List<Photo> uploadedPhotos = photoService.findPhotosByStatus(PhotoStatus.UPLOADED);
        
        // Process only first 2 photos for gradual, live progress
        int batchSize = Math.min(2, uploadedPhotos.size());
        List<Photo> batch = uploadedPhotos.subList(0, batchSize);
        
        for (Photo photo : batch) {
            photoService.transitionPhotoStatus(photo, PhotoStatus.QUEUED, null);
        }
        
        if (!batch.isEmpty()) {
            log.info("Queued {} photo(s) for processing ({} remaining)", 
                    batch.size(), uploadedPhotos.size() - batch.size());
        }
    }
    
    /**
     * Transition QUEUED photos to PROCESSING status.
     * This simulates the photo processing starting.
     * Processes photos in batches for gradual, visible progress.
     * Only moves photos to PROCESSING if there are available processing slots.
     */
    private void processQueuedPhotos() {
        // Check how many photos are currently being processed
        List<Photo> currentlyProcessing = photoService.findPhotosByStatus(PhotoStatus.PROCESSING);
        int availableSlots = MAX_CONCURRENT_PROCESSING - currentlyProcessing.size();
        
        if (availableSlots <= 0) {
            log.debug("All processing slots occupied ({} photos processing)", currentlyProcessing.size());
            return;
        }
        
        List<Photo> queuedPhotos = photoService.findPhotosByStatus(PhotoStatus.QUEUED);
        
        // Only move photos if there are available processing slots
        int batchSize = Math.min(availableSlots, Math.min(2, queuedPhotos.size()));
        if (batchSize == 0) {
            return;
        }
        
        List<Photo> batch = queuedPhotos.subList(0, batchSize);
        
        for (Photo photo : batch) {
            photoService.transitionPhotoStatus(photo, PhotoStatus.PROCESSING, null);
        }
        
        log.info("Started processing {} photo(s) ({} remaining in queue, {} processing slots available)", 
                batch.size(), queuedPhotos.size() - batch.size(), availableSlots - batch.size());
    }
    
    /**
     * Transition PROCESSING photos to COMPLETED or FAILED status.
     * 
     * This simulates actual photo processing with a realistic failure rate:
     * - 90% success rate -> COMPLETED
     * - 10% failure rate -> FAILED
     * 
     * Processes photos in batches for gradual, visible progress.
     * In production, this would be actual image processing logic
     * (resize, thumbnail generation, format conversion, etc.)
     */
    private void processProcessingPhotos() {
        List<Photo> processingPhotos = photoService.findPhotosByStatus(PhotoStatus.PROCESSING);
        
        // Process only first 2 photos for gradual, live progress
        int batchSize = Math.min(2, processingPhotos.size());
        List<Photo> batch = processingPhotos.subList(0, batchSize);
        
        int completed = 0;
        int failed = 0;
        
        for (Photo photo : batch) {
            // Simulate processing with 90% success rate
            boolean success = random.nextDouble() < 0.9;
            
            if (success) {
                photoService.transitionPhotoStatus(photo, PhotoStatus.COMPLETED, null);
                completed++;
            } else {
                String errorMessage = generateRandomError();
                photoService.transitionPhotoStatus(photo, PhotoStatus.FAILED, errorMessage);
                failed++;
            }
        }
        
        if (!batch.isEmpty()) {
            log.info("Completed processing: {} succeeded, {} failed ({} still processing)", 
                    completed, failed, processingPhotos.size() - batch.size());
        }
    }
    
    /**
     * Generate a realistic error message for failed processing.
     * This adds variety to the demo and shows how error handling works.
     */
    private String generateRandomError() {
        String[] errors = {
            "Invalid image format",
            "Image file corrupted",
            "Image dimensions too large",
            "Processing timeout exceeded",
            "Insufficient memory",
            "Unsupported color profile"
        };
        
        return errors[random.nextInt(errors.length)];
    }
    
    /**
     * Log scheduler activity on startup.
     */
    @Scheduled(initialDelay = 1000, fixedDelay = Long.MAX_VALUE)
    public void logStartup() {
        log.info("========================================");
        log.info("ProcessingScheduler is active");
        log.info("Running every 3 seconds");
        log.info("Workflow: UPLOADED -> QUEUED -> PROCESSING -> (COMPLETED|FAILED)");
        log.info("========================================");
    }
}

