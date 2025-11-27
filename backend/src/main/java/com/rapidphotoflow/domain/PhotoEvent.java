package com.rapidphotoflow.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Domain entity representing an event in the photo processing workflow.
 * 
 * This provides an audit trail and event log for all status transitions
 * and significant actions in the system. Events are immutable once created.
 */
@Entity
@Table(name = "photo_events")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PhotoEvent {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * Reference to the photo this event relates to
     */
    @Column(nullable = false)
    private Long photoId;
    
    /**
     * Denormalized filename for easier display in event log
     * (avoids JOIN queries when displaying events)
     */
    @Column(nullable = false)
    private String photoFilename;
    
    /**
     * Previous status before this event (null for initial upload)
     */
    @Enumerated(EnumType.STRING)
    private PhotoStatus statusBefore;
    
    /**
     * New status after this event
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PhotoStatus statusAfter;
    
    /**
     * When this event occurred
     */
    @Column(nullable = false)
    private LocalDateTime timestamp;
    
    /**
     * Human-readable description of the event
     */
    @Column(nullable = false, length = 500)
    private String message;
    
    /**
     * Lifecycle callback to set timestamp before persisting
     */
    @PrePersist
    protected void onCreate() {
        if (timestamp == null) {
            timestamp = LocalDateTime.now();
        }
    }
}

