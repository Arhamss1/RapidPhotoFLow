package com.rapidphotoflow.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for creating a new photo record.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreatePhotoRequest {
    
    @NotBlank(message = "Filename is required")
    private String filename;
    
    /**
     * Optional client-side blob URL
     * (for frontend preview, not server-side storage)
     */
    private String fileUrl;
}

