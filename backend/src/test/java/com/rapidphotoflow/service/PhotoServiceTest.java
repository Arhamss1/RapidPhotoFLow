package com.rapidphotoflow.service;

import com.rapidphotoflow.domain.Photo;
import com.rapidphotoflow.domain.PhotoStatus;
import com.rapidphotoflow.dto.CreatePhotoRequest;
import com.rapidphotoflow.dto.PhotoDTO;
import com.rapidphotoflow.repository.PhotoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for PhotoService.
 * 
 * Demonstrates clean testing practices:
 * - Mocking dependencies
 * - Testing business logic in isolation
 * - Verifying expected behaviors
 */
@ExtendWith(MockitoExtension.class)
class PhotoServiceTest {
    
    @Mock
    private PhotoRepository photoRepository;
    
    @Mock
    private EventService eventService;
    
    @InjectMocks
    private PhotoService photoService;
    
    private Photo testPhoto;
    
    @BeforeEach
    void setUp() {
        testPhoto = Photo.builder()
                .id(1L)
                .filename("test.jpg")
                .fileUrl("blob:test")
                .status(PhotoStatus.UPLOADED)
                .uploadTime(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }
    
    @Test
    void createPhoto_ShouldCreatePhotoWithUploadedStatus() {
        // Arrange
        CreatePhotoRequest request = new CreatePhotoRequest("test.jpg", "blob:test");
        when(photoRepository.save(any(Photo.class))).thenReturn(testPhoto);
        
        // Act
        PhotoDTO result = photoService.createPhoto(request);
        
        // Assert
        assertNotNull(result);
        assertEquals("test.jpg", result.getFilename());
        assertEquals(PhotoStatus.UPLOADED, result.getStatus());
        
        verify(photoRepository, times(1)).save(any(Photo.class));
        verify(eventService, times(1)).logPhotoEvent(
                any(), any(), any(), eq(PhotoStatus.UPLOADED), any());
    }
    
    @Test
    void getPhotoById_WhenPhotoExists_ShouldReturnPhoto() {
        // Arrange
        when(photoRepository.findById(1L)).thenReturn(Optional.of(testPhoto));
        
        // Act
        PhotoDTO result = photoService.getPhotoById(1L);
        
        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("test.jpg", result.getFilename());
    }
    
    @Test
    void getPhotoById_WhenPhotoNotFound_ShouldThrowException() {
        // Arrange
        when(photoRepository.findById(999L)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(PhotoService.PhotoNotFoundException.class, 
                () -> photoService.getPhotoById(999L));
    }
    
    @Test
    void transitionPhotoStatus_ShouldUpdateStatusAndLogEvent() {
        // Arrange
        when(photoRepository.save(any(Photo.class))).thenReturn(testPhoto);
        
        // Act
        photoService.transitionPhotoStatus(testPhoto, PhotoStatus.QUEUED, null);
        
        // Assert
        assertEquals(PhotoStatus.QUEUED, testPhoto.getStatus());
        verify(photoRepository, times(1)).save(testPhoto);
        verify(eventService, times(1)).logPhotoEvent(
                any(), any(), eq(PhotoStatus.UPLOADED), eq(PhotoStatus.QUEUED), any());
    }
}

