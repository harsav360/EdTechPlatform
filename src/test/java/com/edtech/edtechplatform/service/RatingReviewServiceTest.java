package com.edtech.edtechplatform.service;

import com.edtech.edtechplatform.dtos.RatingRequestDto;
import com.edtech.edtechplatform.entities.Course;
import com.edtech.edtechplatform.entities.RatingAndReview;
import com.edtech.edtechplatform.entities.User;
import com.edtech.edtechplatform.repository.CourseRepository;
import com.edtech.edtechplatform.repository.RatingAndReviewRepository;
import com.edtech.edtechplatform.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit Tests for RatingReviewService
 *
 * Tests rating and review management for courses
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class RatingReviewServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private RatingAndReviewRepository ratingReviewRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private HttpServletRequest httpServletRequest;

    @InjectMocks
    private RatingReviewService ratingReviewService;

    private RatingRequestDto ratingRequestDto;
    private User testUser;
    private Course testCourse;
    private RatingAndReview testReview;
    private ObjectId userId;
    private ObjectId courseId;

    @BeforeEach
    void setUp() {
        userId = new ObjectId();
        courseId = new ObjectId();

        ratingRequestDto = new RatingRequestDto();
        ratingRequestDto.setCourseId(courseId.toHexString());
        ratingRequestDto.setRating(5);
        ratingRequestDto.setReview("Excellent course!");

        testUser = new User();
        testUser.setId(userId);
        testUser.setEmail("student@example.com");
        testUser.setFirstName("John");
        testUser.setLastName("Doe");

        testCourse = new Course();
        testCourse.setId(courseId);
        testCourse.setCourseName("Java Programming");
        testCourse.setStudentsEnrolled(new ArrayList<>(Arrays.asList(testUser)));
        testCourse.setRatingAndReviews(new ArrayList<>());

        testReview = new RatingAndReview();
        testReview.setId(new ObjectId());
        testReview.setUser(testUser);
        testReview.setCourse(testCourse);
        testReview.setRating(5.0);
        testReview.setReview("Excellent course!");

        when(httpServletRequest.getAttribute("userId")).thenReturn(userId.toHexString());
    }

    // CREATE RATING TESTS

    @Test
    @DisplayName("Should create rating successfully")
    void testCreateRating_Success() {
        // Arrange
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(testCourse));
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(ratingReviewRepository.findAll()).thenReturn(new ArrayList<>());
        when(ratingReviewRepository.save(any(RatingAndReview.class))).thenReturn(testReview);
        when(courseRepository.save(any(Course.class))).thenReturn(testCourse);

        // Act
        ResponseEntity<Map<String, Object>> response = ratingReviewService.createRating(ratingRequestDto, httpServletRequest);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals(true, body.get("success"));
        assertEquals("Rating created successfully", body.get("message"));
        assertNotNull(body.get("data"));

        verify(courseRepository, times(1)).findById(courseId);
        verify(userRepository, times(1)).findById(userId);
        verify(ratingReviewRepository, times(1)).save(any(RatingAndReview.class));
        verify(courseRepository, times(1)).save(testCourse);
    }

    @Test
    @DisplayName("Should return 404 when course not found")
    void testCreateRating_CourseNotFound() {
        // Arrange
        when(courseRepository.findById(courseId)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<Map<String, Object>> response = ratingReviewService.createRating(ratingRequestDto, httpServletRequest);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Course not found", body.get("message"));

        verify(ratingReviewRepository, never()).save(any(RatingAndReview.class));
    }

    @Test
    @DisplayName("Should return 404 when user not found")
    void testCreateRating_UserNotFound() {
        // Arrange
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(testCourse));
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<Map<String, Object>> response = ratingReviewService.createRating(ratingRequestDto, httpServletRequest);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("User not found", body.get("message"));

        verify(ratingReviewRepository, never()).save(any(RatingAndReview.class));
    }

    @Test
    @DisplayName("Should return 404 when user not enrolled in course")
    void testCreateRating_UserNotEnrolled() {
        // Arrange
        testCourse.setStudentsEnrolled(new ArrayList<>()); // Empty enrollment list
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(testCourse));
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));

        // Act
        ResponseEntity<Map<String, Object>> response = ratingReviewService.createRating(ratingRequestDto, httpServletRequest);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Student is not enrolled in the course", body.get("message"));

        verify(ratingReviewRepository, never()).save(any(RatingAndReview.class));
    }

    @Test
    @DisplayName("Should return 403 when user already reviewed the course")
    void testCreateRating_AlreadyReviewed() {
        // Arrange
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(testCourse));
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(ratingReviewRepository.findAll()).thenReturn(Arrays.asList(testReview));

        // Act
        ResponseEntity<Map<String, Object>> response = ratingReviewService.createRating(ratingRequestDto, httpServletRequest);

        // Assert
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Course is already reviewed by the user", body.get("message"));

        verify(ratingReviewRepository, never()).save(any(RatingAndReview.class));
    }

    @Test
    @DisplayName("Should add review to course's rating and reviews list")
    void testCreateRating_AddsToCourse() {
        // Arrange
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(testCourse));
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(ratingReviewRepository.findAll()).thenReturn(new ArrayList<>());
        when(ratingReviewRepository.save(any(RatingAndReview.class))).thenReturn(testReview);
        when(courseRepository.save(any(Course.class))).thenReturn(testCourse);

        // Act
        ResponseEntity<Map<String, Object>> response = ratingReviewService.createRating(ratingRequestDto, httpServletRequest);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, testCourse.getRatingAndReviews().size());
        verify(courseRepository, times(1)).save(testCourse);
    }

    @Test
    @DisplayName("Should handle different rating values")
    void testCreateRating_DifferentRatingValues() {
        // Arrange
        ratingRequestDto.setRating(3);
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(testCourse));
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(ratingReviewRepository.findAll()).thenReturn(new ArrayList<>());
        when(ratingReviewRepository.save(any(RatingAndReview.class))).thenReturn(testReview);
        when(courseRepository.save(any(Course.class))).thenReturn(testCourse);

        // Act
        ResponseEntity<Map<String, Object>> response = ratingReviewService.createRating(ratingRequestDto, httpServletRequest);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(ratingReviewRepository, times(1)).save(any(RatingAndReview.class));
    }

    // GET AVERAGE RATING TESTS

    @Test
    @DisplayName("Should calculate average rating successfully")
    void testGetAverageRating_Success() {
        // Arrange
        RatingAndReview review1 = new RatingAndReview();
        review1.setRating(5.0);
        review1.setCourse(testCourse);

        RatingAndReview review2 = new RatingAndReview();
        review2.setRating(4.0);
        review2.setCourse(testCourse);

        RatingAndReview review3 = new RatingAndReview();
        review3.setRating(3.0);
        review3.setCourse(testCourse);

        when(courseRepository.findById(courseId)).thenReturn(Optional.of(testCourse));
        when(ratingReviewRepository.findAll()).thenReturn(Arrays.asList(review1, review2, review3));

        // Act
        ResponseEntity<Map<String, Object>> response = ratingReviewService.getAverageRating(courseId.toHexString());

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(true, body.get("success"));
        assertEquals(4.0, body.get("averageRating")); // (5+4+3)/3 = 4.0

        verify(courseRepository, times(1)).findById(courseId);
    }

    @Test
    @DisplayName("Should return 404 when course not found for average rating")
    void testGetAverageRating_CourseNotFound() {
        // Arrange
        when(courseRepository.findById(courseId)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<Map<String, Object>> response = ratingReviewService.getAverageRating(courseId.toHexString());

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Course not found", body.get("message"));
    }

    @Test
    @DisplayName("Should return 0.0 when no ratings exist")
    void testGetAverageRating_NoRatings() {
        // Arrange
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(testCourse));
        when(ratingReviewRepository.findAll()).thenReturn(new ArrayList<>());

        // Act
        ResponseEntity<Map<String, Object>> response = ratingReviewService.getAverageRating(courseId.toHexString());

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(true, body.get("success"));
        assertEquals("No ratings yet", body.get("message"));
        assertEquals(0.0, body.get("averageRating"));
    }

    @Test
    @DisplayName("Should round average rating to 2 decimal places")
    void testGetAverageRating_Rounding() {
        // Arrange
        RatingAndReview review1 = new RatingAndReview();
        review1.setRating(4.5);
        review1.setCourse(testCourse);

        RatingAndReview review2 = new RatingAndReview();
        review2.setRating(3.7);
        review2.setCourse(testCourse);

        when(courseRepository.findById(courseId)).thenReturn(Optional.of(testCourse));
        when(ratingReviewRepository.findAll()).thenReturn(Arrays.asList(review1, review2));

        // Act
        ResponseEntity<Map<String, Object>> response = ratingReviewService.getAverageRating(courseId.toHexString());

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        double averageRating = (Double) body.get("averageRating");
        assertEquals(4.1, averageRating); // (4.5+3.7)/2 = 4.1
    }

    @Test
    @DisplayName("Should filter reviews for specific course only")
    void testGetAverageRating_FiltersByCourse() {
        // Arrange
        Course otherCourse = new Course();
        otherCourse.setId(new ObjectId());

        RatingAndReview review1 = new RatingAndReview();
        review1.setRating(5.0);
        review1.setCourse(testCourse);

        RatingAndReview review2 = new RatingAndReview();
        review2.setRating(1.0);
        review2.setCourse(otherCourse); // Different course

        when(courseRepository.findById(courseId)).thenReturn(Optional.of(testCourse));
        when(ratingReviewRepository.findAll()).thenReturn(Arrays.asList(review1, review2));

        // Act
        ResponseEntity<Map<String, Object>> response = ratingReviewService.getAverageRating(courseId.toHexString());

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(5.0, body.get("averageRating")); // Only review1 should be counted
    }

    // GET ALL RATINGS TESTS

    @Test
    @DisplayName("Should get all ratings successfully")
    void testGetAllRatings_Success() {
        // Arrange
        List<RatingAndReview> allReviews = Arrays.asList(testReview, new RatingAndReview());
        when(ratingReviewRepository.findAll()).thenReturn(allReviews);

        // Act
        ResponseEntity<Map<String, Object>> response = ratingReviewService.getAllRatings();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(true, body.get("success"));
        assertNotNull(body.get("data"));

        @SuppressWarnings("unchecked")
        List<RatingAndReview> returnedReviews = (List<RatingAndReview>) body.get("data");
        assertEquals(2, returnedReviews.size());

        verify(ratingReviewRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return empty list when no ratings exist")
    void testGetAllRatings_EmptyList() {
        // Arrange
        when(ratingReviewRepository.findAll()).thenReturn(new ArrayList<>());

        // Act
        ResponseEntity<Map<String, Object>> response = ratingReviewService.getAllRatings();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(true, body.get("success"));

        @SuppressWarnings("unchecked")
        List<RatingAndReview> returnedReviews = (List<RatingAndReview>) body.get("data");
        assertTrue(returnedReviews.isEmpty());
    }
}

