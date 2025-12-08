package com.edtech.edtechplatform.service;

import com.edtech.edtechplatform.dtos.SectionRequestDto;
import com.edtech.edtechplatform.entities.Course;
import com.edtech.edtechplatform.entities.Section;
import com.edtech.edtechplatform.entities.SubSection;
import com.edtech.edtechplatform.repository.CourseRepository;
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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit Tests for SectionService
 *
 * Tests section management operations within courses
 */
@ExtendWith(MockitoExtension.class)
class SectionServiceTest {

    @Mock
    private SectionRepository sectionRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private SubSectionRepository subSectionRepository;

    @InjectMocks
    private SectionService sectionService;

    private SectionRequestDto sectionRequestDto;
    private Course testCourse;
    private Section testSection;

    @BeforeEach
    void setUp() {
        sectionRequestDto = new SectionRequestDto();
        sectionRequestDto.setSectionName("Introduction");
        sectionRequestDto.setCourseId(new ObjectId().toHexString());

        testCourse = new Course();
        testCourse.setId(new ObjectId());
        testCourse.setCourseContent(new ArrayList<>());

        testSection = Section.builder()
                .id(new ObjectId())
                .sectionName("Introduction")
                .subSection(new ArrayList<>())
                .build();
    }

    // CREATE SECTION TESTS

    @Test
    @DisplayName("Should create section successfully")
    void testCreateSection_Success() {
        // Arrange
        ObjectId courseId = new ObjectId(sectionRequestDto.getCourseId());
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(testCourse));
        when(sectionRepository.save(any(Section.class))).thenReturn(testSection);
        when(courseRepository.save(any(Course.class))).thenReturn(testCourse);

        // Act
        ResponseEntity<Map<String, Object>> response = sectionService.createSection(sectionRequestDto);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals(true, body.get("success"));
        assertEquals("Section created successfully", body.get("message"));
        assertNotNull(body.get("data"));

        verify(courseRepository, times(1)).findById(courseId);
        verify(sectionRepository, times(1)).save(any(Section.class));
        verify(courseRepository, times(1)).save(testCourse);
    }

    @Test
    @DisplayName("Should return bad request when section name is null")
    void testCreateSection_NullSectionName() {
        // Arrange
        sectionRequestDto.setSectionName(null);

        // Act
        ResponseEntity<Map<String, Object>> response = sectionService.createSection(sectionRequestDto);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals(false, body.get("success"));
        assertEquals("Section name is required", body.get("message"));

        verify(sectionRepository, never()).save(any(Section.class));
    }

    @Test
    @DisplayName("Should return bad request when section name is empty")
    void testCreateSection_EmptySectionName() {
        // Arrange
        sectionRequestDto.setSectionName("   ");

        // Act
        ResponseEntity<Map<String, Object>> response = sectionService.createSection(sectionRequestDto);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals(false, body.get("success"));
        assertEquals("Section name is required", body.get("message"));
    }

    @Test
    @DisplayName("Should return bad request when course ID is null")
    void testCreateSection_NullCourseId() {
        // Arrange
        sectionRequestDto.setCourseId(null);

        // Act
        ResponseEntity<Map<String, Object>> response = sectionService.createSection(sectionRequestDto);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals(false, body.get("success"));
        assertEquals("Course ID is required", body.get("message"));
    }

    @Test
    @DisplayName("Should return 404 when course not found")
    void testCreateSection_CourseNotFound() {
        // Arrange
        ObjectId courseId = new ObjectId(sectionRequestDto.getCourseId());
        when(courseRepository.findById(courseId)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<Map<String, Object>> response = sectionService.createSection(sectionRequestDto);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals(false, body.get("success"));
        assertEquals("Course not found", body.get("message"));

        verify(sectionRepository, never()).save(any(Section.class));
    }

    @Test
    @DisplayName("Should initialize course content if null")
    void testCreateSection_InitializeCourseContent() {
        // Arrange
        testCourse.setCourseContent(null);
        ObjectId courseId = new ObjectId(sectionRequestDto.getCourseId());
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(testCourse));
        when(sectionRepository.save(any(Section.class))).thenReturn(testSection);
        when(courseRepository.save(any(Course.class))).thenReturn(testCourse);

        // Act
        ResponseEntity<Map<String, Object>> response = sectionService.createSection(sectionRequestDto);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(testCourse.getCourseContent());
        assertEquals(1, testCourse.getCourseContent().size());
    }

    // UPDATE SECTION TESTS

    @Test
    @DisplayName("Should update section successfully")
    void testUpdateSection_Success() {
        // Arrange
        sectionRequestDto.setSectionId(testSection.getId().toHexString());
        when(sectionRepository.findById(testSection.getId())).thenReturn(Optional.of(testSection));
        when(sectionRepository.save(any(Section.class))).thenReturn(testSection);

        // Act
        ResponseEntity<Map<String, Object>> response = sectionService.updateSection(sectionRequestDto);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals(true, body.get("success"));
        assertEquals("Section updated successfully", body.get("message"));

        verify(sectionRepository, times(1)).findById(testSection.getId());
        verify(sectionRepository, times(1)).save(testSection);
    }

    @Test
    @DisplayName("Should return bad request when section ID is null during update")
    void testUpdateSection_NullSectionId() {
        // Arrange
        sectionRequestDto.setSectionId(null);

        // Act
        ResponseEntity<Map<String, Object>> response = sectionService.updateSection(sectionRequestDto);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Section ID is required", body.get("message"));
    }

    @Test
    @DisplayName("Should return bad request when section name is null during update")
    void testUpdateSection_NullSectionName() {
        // Arrange
        sectionRequestDto.setSectionId(testSection.getId().toHexString());
        sectionRequestDto.setSectionName(null);

        // Act
        ResponseEntity<Map<String, Object>> response = sectionService.updateSection(sectionRequestDto);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Section name is required", body.get("message"));
    }

    @Test
    @DisplayName("Should return 404 when section not found during update")
    void testUpdateSection_SectionNotFound() {
        // Arrange
        ObjectId sectionId = new ObjectId();
        sectionRequestDto.setSectionId(sectionId.toHexString());
        when(sectionRepository.findById(sectionId)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<Map<String, Object>> response = sectionService.updateSection(sectionRequestDto);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Section not found", body.get("message"));
    }

    // DELETE SECTION TESTS

    @Test
    @DisplayName("Should delete section successfully")
    void testDeleteSection_Success() {
        // Arrange
        sectionRequestDto.setSectionId(testSection.getId().toHexString());
        ObjectId courseId = new ObjectId(sectionRequestDto.getCourseId());
        testCourse.setCourseContent(new ArrayList<>(Arrays.asList(testSection)));

        when(sectionRepository.findById(testSection.getId())).thenReturn(Optional.of(testSection));
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(testCourse));
        when(courseRepository.save(any(Course.class))).thenReturn(testCourse);

        // Act
        ResponseEntity<Map<String, Object>> response = sectionService.deleteSection(sectionRequestDto);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(true, body.get("success"));
        assertEquals("Section deleted successfully", body.get("message"));

        verify(sectionRepository, times(1)).delete(testSection);
        verify(courseRepository, times(1)).save(testCourse);
    }

    @Test
    @DisplayName("Should delete section with subsections")
    void testDeleteSection_WithSubSections() {
        // Arrange
        SubSection subSection1 = new SubSection();
        SubSection subSection2 = new SubSection();
        testSection.setSubSection(Arrays.asList(subSection1, subSection2));

        sectionRequestDto.setSectionId(testSection.getId().toHexString());
        ObjectId courseId = new ObjectId(sectionRequestDto.getCourseId());
        testCourse.setCourseContent(new ArrayList<>(Arrays.asList(testSection)));

        when(sectionRepository.findById(testSection.getId())).thenReturn(Optional.of(testSection));
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(testCourse));

        // Act
        ResponseEntity<Map<String, Object>> response = sectionService.deleteSection(sectionRequestDto);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(subSectionRepository, times(2)).delete(any(SubSection.class));
        verify(sectionRepository, times(1)).delete(testSection);
    }

    @Test
    @DisplayName("Should return bad request when section ID is null during delete")
    void testDeleteSection_NullSectionId() {
        // Arrange
        sectionRequestDto.setSectionId(null);

        // Act
        ResponseEntity<Map<String, Object>> response = sectionService.deleteSection(sectionRequestDto);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Section ID is required", body.get("message"));
    }

    @Test
    @DisplayName("Should return bad request when course ID is null during delete")
    void testDeleteSection_NullCourseId() {
        // Arrange
        sectionRequestDto.setSectionId(testSection.getId().toHexString());
        sectionRequestDto.setCourseId(null);

        // Act
        ResponseEntity<Map<String, Object>> response = sectionService.deleteSection(sectionRequestDto);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Course ID is required", body.get("message"));
    }

    @Test
    @DisplayName("Should return 404 when section not found during delete")
    void testDeleteSection_SectionNotFound() {
        // Arrange
        ObjectId sectionId = new ObjectId();
        sectionRequestDto.setSectionId(sectionId.toHexString());
        when(sectionRepository.findById(sectionId)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<Map<String, Object>> response = sectionService.deleteSection(sectionRequestDto);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Section not found", body.get("message"));
    }

    @Test
    @DisplayName("Should return 404 when course not found during delete")
    void testDeleteSection_CourseNotFound() {
        // Arrange
        sectionRequestDto.setSectionId(testSection.getId().toHexString());
        ObjectId courseId = new ObjectId(sectionRequestDto.getCourseId());

        when(sectionRepository.findById(testSection.getId())).thenReturn(Optional.of(testSection));
        when(courseRepository.findById(courseId)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<Map<String, Object>> response = sectionService.deleteSection(sectionRequestDto);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Course not found", body.get("message"));
    }

    @Test
    @DisplayName("Should handle exception during create")
    void testCreateSection_Exception() {
        // Arrange
        ObjectId courseId = new ObjectId(sectionRequestDto.getCourseId());
        when(courseRepository.findById(courseId)).thenThrow(new RuntimeException("Database error"));

        // Act
        ResponseEntity<Map<String, Object>> response = sectionService.createSection(sectionRequestDto);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertTrue(body.get("message").toString().contains("Failed to create section"));
    }
}

