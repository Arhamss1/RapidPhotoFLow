package com.rapidphotoflow.dto;

import com.rapidphotoflow.domain.PhotoStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Data Transfer Object for PhotoEvent entity.
 * 
 * Used for API responses in the event log endpoint.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PhotoEventDTO {
    
    private Long id;
    private Long photoId;
    private String photoFilename;
    private PhotoStatus statusBefore;
    private PhotoStatus statusAfter;
    private LocalDateTime timestamp;
    private String message;
}

