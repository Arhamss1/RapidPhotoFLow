package com.rapidphotoflow.repository;

import com.rapidphotoflow.domain.Photo;
import com.rapidphotoflow.domain.PhotoStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for Photo entity.
 * 
 * Spring Data JPA automatically provides implementations
 * for standard CRUD operations and custom query methods.
 */
@Repository
public interface PhotoRepository extends JpaRepository<Photo, Long> {
    
    /**
     * Find all photos with a specific status.
     * Used by the processing scheduler to find photos ready for state transitions.
     */
    List<Photo> findByStatus(PhotoStatus status);
    
    /**
     * Find all photos ordered by upload time (newest first).
     * Used for displaying photos in the UI.
     */
    List<Photo> findAllByOrderByUploadTimeDesc();
    
    /**
     * Count photos by status (useful for dashboard/stats).
     */
    long countByStatus(PhotoStatus status);
}

