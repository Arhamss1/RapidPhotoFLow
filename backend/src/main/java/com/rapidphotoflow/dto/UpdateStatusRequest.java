package com.rapidphotoflow.dto;

import com.rapidphotoflow.domain.PhotoStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for manually updating photo status.
 * 
 * This is primarily for admin/manual overrides, as most
 * status transitions happen automatically via the scheduler.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateStatusRequest {
    
    @NotNull(message = "Status is required")
    private PhotoStatus status;
    
    /**
     * Optional error message (used when status = FAILED)
     */
    private String errorMessage;
}

