package com.rapidphotoflow.repository;

import com.rapidphotoflow.domain.PhotoEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for PhotoEvent entity.
 * 
 * PhotoEvents are immutable audit records of workflow transitions.
 */
@Repository
public interface PhotoEventRepository extends JpaRepository<PhotoEvent, Long> {
    
    /**
     * Find all events for a specific photo, ordered by timestamp.
     */
    List<PhotoEvent> findByPhotoIdOrderByTimestampDesc(Long photoId);
    
    /**
     * Find all events ordered by timestamp (newest first).
     * Used for displaying the global event log.
     */
    List<PhotoEvent> findAllByOrderByTimestampDesc();
    
    /**
     * Find recent events (limited to N records).
     * Note: This is a simple approach; in production would use Pageable.
     */
    List<PhotoEvent> findTop100ByOrderByTimestampDesc();
}

