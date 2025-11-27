package com.rapidphotoflow.domain;

/**
 * Enumeration of possible photo processing states.
 * 
 * State transition flow:
 * UPLOADED -> QUEUED -> PROCESSING -> COMPLETED or FAILED
 * 
 * Terminal states: COMPLETED, FAILED
 */
public enum PhotoStatus {
    /**
     * Initial state after upload - photo metadata received
     */
    UPLOADED,
    
    /**
     * Photo is waiting in queue for processing
     */
    QUEUED,
    
    /**
     * Photo is currently being processed
     */
    PROCESSING,
    
    /**
     * Photo processing completed successfully (terminal state)
     */
    COMPLETED,
    
    /**
     * Photo processing failed (terminal state)
     */
    FAILED;
    
    /**
     * Check if this status represents a terminal state
     */
    public boolean isTerminal() {
        return this == COMPLETED || this == FAILED;
    }
}

