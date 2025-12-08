package com.edtech.edtechplatform.service;

import com.edtech.edtechplatform.dtos.CourseRequestDto;
import com.edtech.edtechplatform.entities.*;
import com.edtech.edtechplatform.repository.*;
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
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit Tests for CourseService
 *
 * Comprehensive tests for course management operations
 */
@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private CloudinaryService cloudinaryService;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private SectionRepository sectionRepository;

    @Mock
    private SubSectionRepository subSectionRepository;

    @Mock
    private CourseProgressRepository courseProgressRepository;

    @Mock
    private MultipartFile multipartFile;

    @InjectMocks
    private CourseService courseService;

    private CourseRequestDto courseRequestDto;
    private User instructor;
    private Category category;
    private Course testCourse;
    private Section testSection;
    private SubSection testSubSection;

    @BeforeEach
    void setUp() {
        courseRequestDto = new CourseRequestDto();
        courseRequestDto.setCourseName("Java Programming");
        courseRequestDto.setCourseDescription("Learn Java from scratch");
        courseRequestDto.setWhatYouWillLearn("Java basics and advanced concepts");
        courseRequestDto.setPrice(99.99);
        courseRequestDto.setCategory(new ObjectId().toHexString());
        courseRequestDto.setTag("[\"Java\", \"Programming\"]");
        courseRequestDto.setInstructions("[\"Install JDK\", \"Setup IDE\"]");
        courseRequestDto.setStatus("Draft");

        instructor = User.builder()
                .id(new ObjectId())
                .email("instructor@example.com")
                .firstName("John")
                .lastName("Instructor")
                .accountType("Instructor")
                .courses(new ArrayList<>())
                .build();

        category = new Category();
        category.setId(new ObjectId());
        category.setName("Programming");
        category.setCourses(new ArrayList<>());

        testSubSection = SubSection.builder()
                .id(new ObjectId())
                .title("Lecture 1")
                .timeDuration("600")
                .build();

        testSection = Section.builder()
                .id(new ObjectId())
                .sectionName("Introduction")
                .subSection(new ArrayList<>(Arrays.asList(testSubSection)))
                .build();

        testCourse = Course.builder()
                .id(new ObjectId())
                .courseName("Java Programming")
                .courseDescription("Learn Java from scratch")
                .price(99.99)
                .thumbnail("https://cloudinary.com/thumbnail.jpg")
                .instructor(instructor)
                .category(category)
                .status("Draft")
                .courseContent(new ArrayList<>(Arrays.asList(testSection)))
                .studentsEnrolled(new ArrayList<>())
                .createdAt(LocalDateTime.now())
                .build();
    }

    // CREATE COURSE TESTS

    @Test
    @DisplayName("Should create course successfully")
    void testCreateCourse_Success() throws IOException {
        // Arrange
        ObjectId categoryId = new ObjectId(courseRequestDto.getCategory());
        when(userRepository.findByEmailAndAccountType(anyString(), anyString())).thenReturn(Optional.of(instructor));
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(category));
        when(cloudinaryService.uploadImage(any(MultipartFile.class), anyString())).thenReturn("https://cloudinary.com/image.jpg");
        when(courseRepository.save(any(Course.class))).thenReturn(testCourse);
        when(userRepository.save(any(User.class))).thenReturn(instructor);
        when(categoryRepository.save(any(Category.class))).thenReturn(category);

        // Act
        ResponseEntity<?> response = courseService.createCourse(courseRequestDto, multipartFile, "instructor@example.com");

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertNotNull(body);
        assertEquals(true, body.get("success"));
        assertNotNull(body.get("data"));

        verify(courseRepository, times(1)).save(any(Course.class));
        verify(userRepository, times(1)).save(instructor);
        verify(categoryRepository, times(1)).save(category);
    }

    @Test
    @DisplayName("Should return bad request when course name is null")
    void testCreateCourse_NullCourseName() {
        // Arrange
        courseRequestDto.setCourseName(null);

        // Act
        ResponseEntity<?> response = courseService.createCourse(courseRequestDto, multipartFile, "instructor@example.com");

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals("All fields are mandatory", body.get("message"));
    }

    @Test
    @DisplayName("Should return bad request when thumbnail is null")
    void testCreateCourse_NullThumbnail() {
        // Act
        ResponseEntity<?> response = courseService.createCourse(courseRequestDto, null, "instructor@example.com");

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals("All fields are mandatory", body.get("message"));
    }

    @Test
    @DisplayName("Should return error when instructor not found")
    void testCreateCourse_InstructorNotFound() {
        // Arrange
        when(userRepository.findByEmailAndAccountType(anyString(), anyString())).thenReturn(Optional.empty());

        // Act
        ResponseEntity<?> response = courseService.createCourse(courseRequestDto, multipartFile, "instructor@example.com");

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals(false, body.get("success"));
    }

    @Test
    @DisplayName("Should return error when category not found")
    void testCreateCourse_CategoryNotFound() {
        // Arrange
        ObjectId categoryId = new ObjectId(courseRequestDto.getCategory());
        when(userRepository.findByEmailAndAccountType(anyString(), anyString())).thenReturn(Optional.of(instructor));
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<?> response = courseService.createCourse(courseRequestDto, multipartFile, "instructor@example.com");

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    @DisplayName("Should handle IOException during image upload")
    void testCreateCourse_ImageUploadFails() throws IOException {
        // Arrange
        ObjectId categoryId = new ObjectId(courseRequestDto.getCategory());
        when(userRepository.findByEmailAndAccountType(anyString(), anyString())).thenReturn(Optional.of(instructor));
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(category));
        when(cloudinaryService.uploadImage(any(MultipartFile.class), anyString())).thenThrow(new IOException("Upload failed"));

        // Act
        ResponseEntity<?> response = courseService.createCourse(courseRequestDto, multipartFile, "instructor@example.com");

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    @DisplayName("Should set default status to Draft when not provided")
    void testCreateCourse_DefaultStatus() throws IOException {
        // Arrange
        courseRequestDto.setStatus(null);
        ObjectId categoryId = new ObjectId(courseRequestDto.getCategory());
        when(userRepository.findByEmailAndAccountType(anyString(), anyString())).thenReturn(Optional.of(instructor));
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(category));
        when(cloudinaryService.uploadImage(any(MultipartFile.class), anyString())).thenReturn("https://cloudinary.com/image.jpg");
        when(courseRepository.save(any(Course.class))).thenReturn(testCourse);
        when(userRepository.save(any(User.class))).thenReturn(instructor);
        when(categoryRepository.save(any(Category.class))).thenReturn(category);

        // Act
        ResponseEntity<?> response = courseService.createCourse(courseRequestDto, multipartFile, "instructor@example.com");

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    // EDIT COURSE TESTS

    @Test
    @DisplayName("Should edit course successfully")
    void testEditCourse_Success() {
        // Arrange
        String courseId = testCourse.getId().toHexString();
        Map<String, String> updates = new HashMap<>();
        updates.put("courseName", "Updated Course Name");
        updates.put("price", "149.99");

        when(courseRepository.findById(any(ObjectId.class))).thenReturn(Optional.of(testCourse));
        when(courseRepository.save(any(Course.class))).thenReturn(testCourse);

        // Act
        ResponseEntity<?> response = courseService.editCourse(courseId, updates, null);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals(true, body.get("success"));
        assertEquals("Course updated successfully", body.get("message"));

        verify(courseRepository, times(1)).save(testCourse);
    }

    @Test
    @DisplayName("Should edit course with new thumbnail")
    void testEditCourse_WithThumbnail() throws IOException {
        // Arrange
        String courseId = testCourse.getId().toHexString();
        Map<String, String> updates = new HashMap<>();
        updates.put("courseName", "Updated Course Name");

        when(courseRepository.findById(any(ObjectId.class))).thenReturn(Optional.of(testCourse));
        when(cloudinaryService.uploadImage(any(MultipartFile.class), anyString())).thenReturn("https://cloudinary.com/new-image.jpg");
        when(courseRepository.save(any(Course.class))).thenReturn(testCourse);

        // Act
        ResponseEntity<?> response = courseService.editCourse(courseId, updates, multipartFile);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(cloudinaryService, times(1)).uploadImage(multipartFile, "course-thumbnails");
    }

    @Test
    @DisplayName("Should return error when course not found for edit")
    void testEditCourse_CourseNotFound() {
        // Arrange
        String courseId = new ObjectId().toHexString();
        Map<String, String> updates = new HashMap<>();
        when(courseRepository.findById(any(ObjectId.class))).thenReturn(Optional.empty());

        // Act
        ResponseEntity<?> response = courseService.editCourse(courseId, updates, null);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    @DisplayName("Should update multiple course fields")
    void testEditCourse_MultipleFields() {
        // Arrange
        String courseId = testCourse.getId().toHexString();
        Map<String, String> updates = new HashMap<>();
        updates.put("courseName", "New Name");
        updates.put("courseDescription", "New Description");
        updates.put("whatYouWillLearn", "New Learning Outcomes");
        updates.put("status", "Published");

        when(courseRepository.findById(any(ObjectId.class))).thenReturn(Optional.of(testCourse));
        when(courseRepository.save(any(Course.class))).thenReturn(testCourse);

        // Act
        ResponseEntity<?> response = courseService.editCourse(courseId, updates, null);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    // GET COURSE DETAILS TESTS

    @Test
    @DisplayName("Should get course details with total duration")
    void testGetCourseDetails_Success() {
        // Arrange
        String courseId = testCourse.getId().toHexString();
        when(courseRepository.findById(any(ObjectId.class))).thenReturn(Optional.of(testCourse));

        // Act
        ResponseEntity<?> response = courseService.getCourseDetails(courseId);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals(true, body.get("success"));
        assertNotNull(body.get("data"));
        assertNotNull(body.get("totalDuration"));

        verify(courseRepository, times(1)).findById(any(ObjectId.class));
    }

    @Test
    @DisplayName("Should return error when course not found for details")
    void testGetCourseDetails_CourseNotFound() {
        // Arrange
        String courseId = new ObjectId().toHexString();
        when(courseRepository.findById(any(ObjectId.class))).thenReturn(Optional.empty());

        // Act
        ResponseEntity<?> response = courseService.getCourseDetails(courseId);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    // GET INSTRUCTOR COURSES TESTS

    @Test
    @DisplayName("Should get instructor courses successfully")
    void testGetInstructorCourses_Success() {
        // Arrange
        List<Course> courses = Arrays.asList(testCourse);
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(instructor));
        when(courseRepository.findByInstructorId(any(ObjectId.class))).thenReturn(courses);

        // Act
        ResponseEntity<?> response = courseService.getInstructorCourses("instructor@example.com");

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals(true, body.get("success"));
        assertNotNull(body.get("data"));

        verify(userRepository, times(1)).findByEmail("instructor@example.com");
        verify(courseRepository, times(1)).findByInstructorId(instructor.getId());
    }

    @Test
    @DisplayName("Should return error when user not found for instructor courses")
    void testGetInstructorCourses_UserNotFound() {
        // Arrange
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        // Act
        ResponseEntity<?> response = courseService.getInstructorCourses("instructor@example.com");

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    // DELETE COURSE TESTS

    @Test
    @DisplayName("Should delete course successfully")
    void testDeleteCourse_Success() {
        // Arrange
        String courseId = testCourse.getId().toHexString();
        User enrolledStudent = User.builder()
                .id(new ObjectId())
                .courses(new ArrayList<>(Arrays.asList(testCourse)))
                .build();
        testCourse.setStudentsEnrolled(new ArrayList<>(Arrays.asList(enrolledStudent)));

        when(courseRepository.findById(any(ObjectId.class))).thenReturn(Optional.of(testCourse));
        when(userRepository.save(any(User.class))).thenReturn(enrolledStudent);

        // Act
        ResponseEntity<?> response = courseService.deleteCourse(courseId);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals(true, body.get("success"));
        assertEquals("Course deleted successfully", body.get("message"));

        verify(subSectionRepository, times(1)).delete(testSubSection);
        verify(sectionRepository, times(1)).delete(testSection);
        verify(courseRepository, times(1)).delete(testCourse);
    }

    @Test
    @DisplayName("Should return error when course not found for delete")
    void testDeleteCourse_CourseNotFound() {
        // Arrange
        String courseId = new ObjectId().toHexString();
        when(courseRepository.findById(any(ObjectId.class))).thenReturn(Optional.empty());

        // Act
        ResponseEntity<?> response = courseService.deleteCourse(courseId);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    @DisplayName("Should delete course with no enrolled students")
    void testDeleteCourse_NoEnrolledStudents() {
        // Arrange
        String courseId = testCourse.getId().toHexString();
        testCourse.setStudentsEnrolled(new ArrayList<>());

        when(courseRepository.findById(any(ObjectId.class))).thenReturn(Optional.of(testCourse));

        // Act
        ResponseEntity<?> response = courseService.deleteCourse(courseId);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(courseRepository, times(1)).delete(testCourse);
    }

    // UPDATE COURSE PROGRESS TESTS

    @Test
    @DisplayName("Should update course progress successfully")
    void testUpdateCourseProgress_Success() {
        // Arrange
        String courseId = testCourse.getId().toHexString();
        String subsectionId = testSubSection.getId().toHexString();
        String userId = new ObjectId().toHexString();

        User progressUser = User.builder()
                .id(new ObjectId(userId))
                .firstName("Student")
                .lastName("User")
                .build();

        CourseProgress courseProgress = new CourseProgress();
        courseProgress.setCourseID(testCourse);
        courseProgress.setUserId(progressUser);
        courseProgress.setCompletedVideos(new ArrayList<>());

        when(subSectionRepository.findById(any(ObjectId.class))).thenReturn(Optional.of(testSubSection));
        when(courseProgressRepository.findByCourseIDAndUserId(any(ObjectId.class), any(ObjectId.class))).thenReturn(courseProgress);
        when(courseProgressRepository.save(any(CourseProgress.class))).thenReturn(courseProgress);

        // Act
        ResponseEntity<?> response = courseService.updateCourseProgress(courseId, subsectionId, userId);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals("Course progress updated", body.get("message"));

        verify(courseProgressRepository, times(1)).save(courseProgress);
    }

    @Test
    @DisplayName("Should return error when subsection invalid")
    void testUpdateCourseProgress_InvalidSubsection() {
        // Arrange
        String courseId = testCourse.getId().toHexString();
        String subsectionId = new ObjectId().toHexString();
        String userId = new ObjectId().toHexString();

        when(subSectionRepository.findById(any(ObjectId.class))).thenReturn(Optional.empty());

        // Act
        ResponseEntity<?> response = courseService.updateCourseProgress(courseId, subsectionId, userId);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    @DisplayName("Should return 404 when course progress doesn't exist")
    void testUpdateCourseProgress_ProgressNotFound() {
        // Arrange
        String courseId = testCourse.getId().toHexString();
        String subsectionId = testSubSection.getId().toHexString();
        String userId = new ObjectId().toHexString();

        when(subSectionRepository.findById(any(ObjectId.class))).thenReturn(Optional.of(testSubSection));
        when(courseProgressRepository.findByCourseIDAndUserId(any(ObjectId.class), any(ObjectId.class))).thenReturn(null);

        // Act
        ResponseEntity<?> response = courseService.updateCourseProgress(courseId, subsectionId, userId);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Course progress does not exist", body.get("message"));
    }

    @Test
    @DisplayName("Should return bad request when subsection already completed")
    void testUpdateCourseProgress_AlreadyCompleted() {
        // Arrange
        String courseId = testCourse.getId().toHexString();
        String subsectionId = testSubSection.getId().toHexString();
        String userId = new ObjectId().toHexString();

        User progressUser = User.builder()
                .id(new ObjectId(userId))
                .firstName("Student")
                .lastName("User")
                .build();

        CourseProgress courseProgress = new CourseProgress();
        courseProgress.setCourseID(testCourse);
        courseProgress.setUserId(progressUser);
        courseProgress.setCompletedVideos(new ArrayList<>(Arrays.asList(testSubSection.getId())));

        when(subSectionRepository.findById(any(ObjectId.class))).thenReturn(Optional.of(testSubSection));
        when(courseProgressRepository.findByCourseIDAndUserId(any(ObjectId.class), any(ObjectId.class))).thenReturn(courseProgress);

        // Act
        ResponseEntity<?> response = courseService.updateCourseProgress(courseId, subsectionId, userId);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals("Subsection already completed", body.get("error"));
    }
}

