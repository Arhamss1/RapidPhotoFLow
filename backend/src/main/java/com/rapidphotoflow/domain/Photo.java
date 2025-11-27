package com.rapidphotoflow.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Domain entity representing a photo in the RapidPhotoFlow system.
 * 
 * This entity stores metadata about uploaded photos and tracks their
 * processing status through the workflow lifecycle.
 * 
 * Note: We don't actually store image bytes - only metadata and a 
 * client-side URL reference for demo purposes.
 */
@Entity
@Table(name = "photos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Photo {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * Original filename of the uploaded photo
     */
    @Column(nullable = false)
    private String filename;
    
    /**
     * Base64 data URL or client-side reference
     * This is for demo purposes only - in production would be S3/storage URL
     * Using TEXT type to support base64 encoded images
     */
    @Column(columnDefinition = "TEXT")
    private String fileUrl;
    
    /**
     * Current processing status of the photo
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PhotoStatus status;
    
    /**
     * Timestamp when photo was initially uploaded
     */
    @Column(nullable = false)
    private LocalDateTime uploadTime;
    
    /**
     * Timestamp of last status update
     */
    @Column(nullable = false)
    private LocalDateTime updatedAt;
    
    /**
     * Error message if processing failed
     * Only populated when status = FAILED
     */
    @Column(length = 500)
    private String errorMessage;
    
    /**
     * Lifecycle callback to set timestamps before persisting
     */
    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (uploadTime == null) {
            uploadTime = now;
        }
        if (updatedAt == null) {
            updatedAt = now;
        }
    }
    
    /**
     * Update status and refresh updatedAt timestamp
     */
    public void updateStatus(PhotoStatus newStatus, String errorMessage) {
        this.status = newStatus;
        this.updatedAt = LocalDateTime.now();
        this.errorMessage = errorMessage;
    }
}

