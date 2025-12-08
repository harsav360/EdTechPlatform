package com.edtech.edtechplatform.service;

import com.edtech.edtechplatform.dtos.SubSectionRequestDto;
import com.edtech.edtechplatform.entities.Section;
import com.edtech.edtechplatform.entities.SubSection;
import com.edtech.edtechplatform.repository.SectionRepository;
import com.edtech.edtechplatform.repository.SubSectionRepository;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit Tests for SubSectionService
 *
 * Tests subsection management within sections
 */
@ExtendWith(MockitoExtension.class)
class SubSectionServiceTest {

    @Mock
    private SubSectionRepository subSectionRepository;

    @Mock
    private SectionRepository sectionRepository;

    @Mock
    private CloudinaryService cloudinaryService;

    @Mock
    private MultipartFile multipartFile;

    @InjectMocks
    private SubSectionService subSectionService;

    private SubSectionRequestDto subSectionRequestDto;
    private Section testSection;
    private SubSection testSubSection;

    @BeforeEach
    void setUp() {
        subSectionRequestDto = new SubSectionRequestDto();
        subSectionRequestDto.setTitle("Lecture 1");
        subSectionRequestDto.setDescription("Introduction to the course");
        subSectionRequestDto.setTimeDuration("10:30");
        subSectionRequestDto.setSectionId(new ObjectId().toHexString());

        testSection = Section.builder()
                .id(new ObjectId())
                .sectionName("Chapter 1")
                .subSection(new ArrayList<>())
                .build();

        testSubSection = SubSection.builder()
                .id(new ObjectId())
                .title("Lecture 1")
                .description("Introduction to the course")
                .timeDuration("10:30")
                .videoUrl("https://cloudinary.com/video.mp4")
                .build();
    }

    // CREATE SUBSECTION TESTS

    @Test
    @DisplayName("Should create subsection successfully")
    void testCreateSubSection_Success() {
        // Arrange
        ObjectId sectionId = new ObjectId(subSectionRequestDto.getSectionId());
        when(sectionRepository.findById(sectionId)).thenReturn(Optional.of(testSection));
        when(subSectionRepository.save(any(SubSection.class))).thenReturn(testSubSection);
        when(sectionRepository.save(any(Section.class))).thenReturn(testSection);

        // Act
        ResponseEntity<Map<String, Object>> response = subSectionService.createSubSection(subSectionRequestDto);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals(true, body.get("success"));
        assertEquals("SubSection created successfully", body.get("message"));
        assertNotNull(body.get("data"));

        verify(sectionRepository, times(1)).findById(sectionId);
        verify(subSectionRepository, times(1)).save(any(SubSection.class));
        verify(sectionRepository, times(1)).save(testSection);
    }

    @Test
    @DisplayName("Should return bad request when title is null")
    void testCreateSubSection_NullTitle() {
        // Arrange
        subSectionRequestDto.setTitle(null);

        // Act
        ResponseEntity<Map<String, Object>> response = subSectionService.createSubSection(subSectionRequestDto);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Title is required", body.get("message"));
    }

    @Test
    @DisplayName("Should return bad request when title is empty")
    void testCreateSubSection_EmptyTitle() {
        // Arrange
        subSectionRequestDto.setTitle("   ");

        // Act
        ResponseEntity<Map<String, Object>> response = subSectionService.createSubSection(subSectionRequestDto);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Title is required", body.get("message"));
    }

    @Test
    @DisplayName("Should return bad request when section ID is null")
    void testCreateSubSection_NullSectionId() {
        // Arrange
        subSectionRequestDto.setSectionId(null);

        // Act
        ResponseEntity<Map<String, Object>> response = subSectionService.createSubSection(subSectionRequestDto);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Section ID is required", body.get("message"));
    }

    @Test
    @DisplayName("Should return bad request when description is null")
    void testCreateSubSection_NullDescription() {
        // Arrange
        subSectionRequestDto.setDescription(null);

        // Act
        ResponseEntity<Map<String, Object>> response = subSectionService.createSubSection(subSectionRequestDto);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Description is required", body.get("message"));
    }

    @Test
    @DisplayName("Should return bad request when time duration is null")
    void testCreateSubSection_NullTimeDuration() {
        // Arrange
        subSectionRequestDto.setTimeDuration(null);

        // Act
        ResponseEntity<Map<String, Object>> response = subSectionService.createSubSection(subSectionRequestDto);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Time duration is required", body.get("message"));
    }

    @Test
    @DisplayName("Should return 404 when section not found")
    void testCreateSubSection_SectionNotFound() {
        // Arrange
        ObjectId sectionId = new ObjectId(subSectionRequestDto.getSectionId());
        when(sectionRepository.findById(sectionId)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<Map<String, Object>> response = subSectionService.createSubSection(subSectionRequestDto);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Section not found", body.get("message"));
    }

    @Test
    @DisplayName("Should initialize subsection list if null")
    void testCreateSubSection_InitializeSubSectionList() {
        // Arrange
        testSection.setSubSection(null);
        ObjectId sectionId = new ObjectId(subSectionRequestDto.getSectionId());
        when(sectionRepository.findById(sectionId)).thenReturn(Optional.of(testSection));
        when(subSectionRepository.save(any(SubSection.class))).thenReturn(testSubSection);
        when(sectionRepository.save(any(Section.class))).thenReturn(testSection);

        // Act
        ResponseEntity<Map<String, Object>> response = subSectionService.createSubSection(subSectionRequestDto);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(testSection.getSubSection());
        assertEquals(1, testSection.getSubSection().size());
    }

    // UPDATE SUBSECTION TESTS

    @Test
    @DisplayName("Should update subsection successfully")
    void testUpdateSubSection_Success() {
        // Arrange
        subSectionRequestDto.setSubSectionId(testSubSection.getId().toHexString());
        when(subSectionRepository.findById(testSubSection.getId())).thenReturn(Optional.of(testSubSection));
        when(subSectionRepository.save(any(SubSection.class))).thenReturn(testSubSection);

        // Act
        ResponseEntity<Map<String, Object>> response = subSectionService.updateSubSection(subSectionRequestDto);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(true, body.get("success"));
        assertEquals("SubSection updated successfully", body.get("message"));

        verify(subSectionRepository, times(1)).findById(testSubSection.getId());
        verify(subSectionRepository, times(1)).save(testSubSection);
    }

    @Test
    @DisplayName("Should return bad request when subsection ID is null during update")
    void testUpdateSubSection_NullSubSectionId() {
        // Arrange
        subSectionRequestDto.setSubSectionId(null);

        // Act
        ResponseEntity<Map<String, Object>> response = subSectionService.updateSubSection(subSectionRequestDto);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("SubSection ID is required", body.get("message"));
    }

    @Test
    @DisplayName("Should return 404 when subsection not found during update")
    void testUpdateSubSection_SubSectionNotFound() {
        // Arrange
        ObjectId subSectionId = new ObjectId();
        subSectionRequestDto.setSubSectionId(subSectionId.toHexString());
        when(subSectionRepository.findById(subSectionId)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<Map<String, Object>> response = subSectionService.updateSubSection(subSectionRequestDto);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("SubSection not found", body.get("message"));
    }

    @Test
    @DisplayName("Should update only provided fields")
    void testUpdateSubSection_PartialUpdate() {
        // Arrange
        subSectionRequestDto.setSubSectionId(testSubSection.getId().toHexString());
        subSectionRequestDto.setTitle("Updated Title");
        subSectionRequestDto.setDescription(null); // Not updating description
        subSectionRequestDto.setTimeDuration(null); // Not updating duration

        when(subSectionRepository.findById(testSubSection.getId())).thenReturn(Optional.of(testSubSection));
        when(subSectionRepository.save(any(SubSection.class))).thenReturn(testSubSection);

        // Act
        ResponseEntity<Map<String, Object>> response = subSectionService.updateSubSection(subSectionRequestDto);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(subSectionRepository, times(1)).save(testSubSection);
    }

    // DELETE SUBSECTION TESTS

    @Test
    @DisplayName("Should delete subsection successfully")
    void testDeleteSubSection_Success() {
        // Arrange
        subSectionRequestDto.setSubSectionId(testSubSection.getId().toHexString());
        testSection.setSubSection(new ArrayList<>(Arrays.asList(testSubSection)));

        ObjectId sectionId = new ObjectId(subSectionRequestDto.getSectionId());
        when(subSectionRepository.findById(testSubSection.getId())).thenReturn(Optional.of(testSubSection));
        when(sectionRepository.findById(sectionId)).thenReturn(Optional.of(testSection));
        when(sectionRepository.save(any(Section.class))).thenReturn(testSection);

        // Act
        ResponseEntity<Map<String, Object>> response = subSectionService.deleteSubSection(subSectionRequestDto);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(true, body.get("success"));
        assertEquals("SubSection deleted successfully", body.get("message"));

        verify(subSectionRepository, times(1)).delete(testSubSection);
        verify(sectionRepository, times(1)).save(testSection);
    }

    @Test
    @DisplayName("Should return bad request when subsection ID is null during delete")
    void testDeleteSubSection_NullSubSectionId() {
        // Arrange
        subSectionRequestDto.setSubSectionId(null);

        // Act
        ResponseEntity<Map<String, Object>> response = subSectionService.deleteSubSection(subSectionRequestDto);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("SubSection ID is required", body.get("message"));
    }

    @Test
    @DisplayName("Should return bad request when section ID is null during delete")
    void testDeleteSubSection_NullSectionId() {
        // Arrange
        subSectionRequestDto.setSubSectionId(testSubSection.getId().toHexString());
        subSectionRequestDto.setSectionId(null);

        // Act
        ResponseEntity<Map<String, Object>> response = subSectionService.deleteSubSection(subSectionRequestDto);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Section ID is required", body.get("message"));
    }

    @Test
    @DisplayName("Should return 404 when subsection not found during delete")
    void testDeleteSubSection_SubSectionNotFound() {
        // Arrange
        ObjectId subSectionId = new ObjectId();
        subSectionRequestDto.setSubSectionId(subSectionId.toHexString());
        when(subSectionRepository.findById(subSectionId)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<Map<String, Object>> response = subSectionService.deleteSubSection(subSectionRequestDto);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("SubSection not found", body.get("message"));
    }

    @Test
    @DisplayName("Should return 404 when section not found during delete")
    void testDeleteSubSection_SectionNotFound() {
        // Arrange
        subSectionRequestDto.setSubSectionId(testSubSection.getId().toHexString());
        ObjectId sectionId = new ObjectId(subSectionRequestDto.getSectionId());

        when(subSectionRepository.findById(testSubSection.getId())).thenReturn(Optional.of(testSubSection));
        when(sectionRepository.findById(sectionId)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<Map<String, Object>> response = subSectionService.deleteSubSection(subSectionRequestDto);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Section not found", body.get("message"));
    }

    // UPLOAD VIDEO TESTS

    @Test
    @DisplayName("Should upload video successfully")
    void testUploadVideo_Success() throws IOException {
        // Arrange
        String subSectionId = testSubSection.getId().toHexString();
        String videoUrl = "https://cloudinary.com/uploaded-video.mp4";

        when(multipartFile.isEmpty()).thenReturn(false);
        when(subSectionRepository.findById(testSubSection.getId())).thenReturn(Optional.of(testSubSection));
        when(cloudinaryService.uploadImage(any(MultipartFile.class), anyString())).thenReturn(videoUrl);
        when(subSectionRepository.save(any(SubSection.class))).thenReturn(testSubSection);

        // Act
        ResponseEntity<Map<String, Object>> response = subSectionService.uploadVideo(multipartFile, subSectionId);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(true, body.get("success"));
        assertEquals("Video uploaded successfully", body.get("message"));

        verify(cloudinaryService, times(1)).uploadImage(multipartFile, "course_videos");
        verify(subSectionRepository, times(1)).save(testSubSection);
    }

    @Test
    @DisplayName("Should return bad request when video is null")
    void testUploadVideo_NullVideo() {
        // Arrange
        String subSectionId = testSubSection.getId().toHexString();

        // Act
        ResponseEntity<Map<String, Object>> response = subSectionService.uploadVideo(null, subSectionId);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Video file is required", body.get("message"));
    }

    @Test
    @DisplayName("Should return bad request when video is empty")
    void testUploadVideo_EmptyVideo() {
        // Arrange
        String subSectionId = testSubSection.getId().toHexString();
        when(multipartFile.isEmpty()).thenReturn(true);

        // Act
        ResponseEntity<Map<String, Object>> response = subSectionService.uploadVideo(multipartFile, subSectionId);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Video file is required", body.get("message"));
    }

    @Test
    @DisplayName("Should return bad request when subsection ID is null during video upload")
    void testUploadVideo_NullSubSectionId() {
        // Arrange
        when(multipartFile.isEmpty()).thenReturn(false);

        // Act
        ResponseEntity<Map<String, Object>> response = subSectionService.uploadVideo(multipartFile, null);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("SubSection ID is required", body.get("message"));
    }

    @Test
    @DisplayName("Should return 404 when subsection not found during video upload")
    void testUploadVideo_SubSectionNotFound() {
        // Arrange
        ObjectId subSectionId = new ObjectId();
        when(multipartFile.isEmpty()).thenReturn(false);
        when(subSectionRepository.findById(subSectionId)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<Map<String, Object>> response = subSectionService.uploadVideo(multipartFile, subSectionId.toHexString());

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("SubSection not found", body.get("message"));
    }

    @Test
    @DisplayName("Should handle IOException during video upload")
    void testUploadVideo_IOException() throws IOException {
        // Arrange
        String subSectionId = testSubSection.getId().toHexString();
        when(multipartFile.isEmpty()).thenReturn(false);
        when(subSectionRepository.findById(testSubSection.getId())).thenReturn(Optional.of(testSubSection));
        when(cloudinaryService.uploadImage(any(MultipartFile.class), anyString())).thenThrow(new IOException("Upload failed"));

        // Act
        ResponseEntity<Map<String, Object>> response = subSectionService.uploadVideo(multipartFile, subSectionId);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertTrue(body.get("message").toString().contains("Failed to upload video"));
    }

    // GET SUBSECTION TESTS

    @Test
    @DisplayName("Should get subsection successfully")
    void testGetSubSection_Success() {
        // Arrange
        String subSectionId = testSubSection.getId().toHexString();
        when(subSectionRepository.findById(testSubSection.getId())).thenReturn(Optional.of(testSubSection));

        // Act
        ResponseEntity<Map<String, Object>> response = subSectionService.getSubSection(subSectionId);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(true, body.get("success"));
        assertNotNull(body.get("data"));

        verify(subSectionRepository, times(1)).findById(testSubSection.getId());
    }

    @Test
    @DisplayName("Should return bad request when subsection ID is null during get")
    void testGetSubSection_NullSubSectionId() {
        // Act
        ResponseEntity<Map<String, Object>> response = subSectionService.getSubSection(null);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("SubSection ID is required", body.get("message"));
    }

    @Test
    @DisplayName("Should return 404 when subsection not found during get")
    void testGetSubSection_SubSectionNotFound() {
        // Arrange
        ObjectId subSectionId = new ObjectId();
        when(subSectionRepository.findById(subSectionId)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<Map<String, Object>> response = subSectionService.getSubSection(subSectionId.toHexString());

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("SubSection not found", body.get("message"));
    }
}

