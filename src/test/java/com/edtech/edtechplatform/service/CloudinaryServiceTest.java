package com.edtech.edtechplatform.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.Uploader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit Tests for CloudinaryService
 *
 * Tests the image upload functionality to Cloudinary with proper mocking
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CloudinaryServiceTest {

    @Mock
    private Cloudinary cloudinary;

    @Mock
    private Uploader uploader;

    @Mock
    private MultipartFile multipartFile;

    @InjectMocks
    private CloudinaryService cloudinaryService;

    @BeforeEach
    void setUp() {
        when(cloudinary.uploader()).thenReturn(uploader);
    }

    @Test
    @DisplayName("Should upload image successfully and return secure URL")
    void testUploadImage_Success() throws IOException {
        // Arrange
        String folder = "course-thumbnails";
        String expectedUrl = "https://res.cloudinary.com/demo/image/upload/v1234567890/course-thumbnails/test.jpg";

        when(multipartFile.getOriginalFilename()).thenReturn("test.jpg");

        Map<String, Object> uploadResult = new HashMap<>();
        uploadResult.put("secure_url", expectedUrl);
        uploadResult.put("public_id", "course-thumbnails/test");

        when(uploader.upload(any(File.class), anyMap())).thenReturn(uploadResult);

        // Act
        String result = cloudinaryService.uploadImage(multipartFile, folder);

        // Assert
        assertNotNull(result);
        assertEquals(expectedUrl, result);
        verify(cloudinary, times(1)).uploader();
        verify(uploader, times(1)).upload(any(File.class), anyMap());
    }

    @Test
    @DisplayName("Should handle IOException when file transfer fails")
    void testUploadImage_FileTransferFails() throws IOException {
        // Arrange
        String folder = "profile-images";
        when(multipartFile.getOriginalFilename()).thenReturn("profile.jpg");
        doThrow(new IOException("Failed to transfer file")).when(multipartFile).transferTo(any(File.class));

        // Act & Assert
        assertThrows(IOException.class, () -> {
            cloudinaryService.uploadImage(multipartFile, folder);
        });
    }

    @Test
    @DisplayName("Should handle IOException when Cloudinary upload fails")
    void testUploadImage_CloudinaryUploadFails() throws IOException {
        // Arrange
        String folder = "video-content";
        when(multipartFile.getOriginalFilename()).thenReturn("video.mp4");
        when(uploader.upload(any(File.class), anyMap())).thenThrow(new IOException("Cloudinary service error"));

        // Act & Assert
        assertThrows(IOException.class, () -> {
            cloudinaryService.uploadImage(multipartFile, folder);
        });
        verify(uploader, times(1)).upload(any(File.class), anyMap());
    }

    @Test
    @DisplayName("Should upload with correct folder parameter")
    void testUploadImage_CorrectFolderParameter() throws IOException {
        // Arrange
        String folder = "instructor-profiles";
        String expectedUrl = "https://res.cloudinary.com/demo/image/upload/v1234567890/instructor-profiles/image.png";

        when(multipartFile.getOriginalFilename()).thenReturn("image.png");

        Map<String, Object> uploadResult = new HashMap<>();
        uploadResult.put("secure_url", expectedUrl);

        when(uploader.upload(any(File.class), anyMap())).thenReturn(uploadResult);

        // Act
        String result = cloudinaryService.uploadImage(multipartFile, folder);

        // Assert
        assertEquals(expectedUrl, result);
        assertTrue(result.contains("instructor-profiles"));
    }

    @Test
    @DisplayName("Should handle null original filename")
    void testUploadImage_NullFilename() throws IOException {
        // Arrange
        String folder = "documents";
        when(multipartFile.getOriginalFilename()).thenReturn(null);

        // Act & Assert
        assertThrows(Exception.class, () -> {
            cloudinaryService.uploadImage(multipartFile, folder);
        });
    }

    @Test
    @DisplayName("Should successfully upload different file types")
    void testUploadImage_DifferentFileTypes() throws IOException {
        // Arrange
        String folder = "mixed-content";
        String expectedUrl = "https://res.cloudinary.com/demo/video/upload/v1234567890/mixed-content/video.mp4";

        when(multipartFile.getOriginalFilename()).thenReturn("video.mp4");

        Map<String, Object> uploadResult = new HashMap<>();
        uploadResult.put("secure_url", expectedUrl);
        uploadResult.put("resource_type", "video");

        when(uploader.upload(any(File.class), anyMap())).thenReturn(uploadResult);

        // Act
        String result = cloudinaryService.uploadImage(multipartFile, folder);

        // Assert
        assertNotNull(result);
        assertEquals(expectedUrl, result);
    }
}

