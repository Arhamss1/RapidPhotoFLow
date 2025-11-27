package com.rapidphotoflow.dto;

import com.rapidphotoflow.domain.PhotoStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Data Transfer Object for Photo entity.
 * 
 * This DTO is used for API responses, keeping the API layer
 * decoupled from the domain entities (allowing independent evolution).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PhotoDTO {
    
    private Long id;
    private String filename;
    private String fileUrl;
    private PhotoStatus status;
    private LocalDateTime uploadTime;
    private LocalDateTime updatedAt;
    private String errorMessage;
}

