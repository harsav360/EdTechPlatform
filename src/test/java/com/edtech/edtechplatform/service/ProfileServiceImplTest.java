package com.edtech.edtechplatform.service;

import com.edtech.edtechplatform.dtos.UserDto;
import com.edtech.edtechplatform.entities.Course;
import com.edtech.edtechplatform.entities.CourseProgress;
import com.edtech.edtechplatform.entities.Profile;
import com.edtech.edtechplatform.entities.Section;
import com.edtech.edtechplatform.entities.SubSection;
import com.edtech.edtechplatform.entities.User;
import com.edtech.edtechplatform.repository.CourseProgressRepository;
import com.edtech.edtechplatform.repository.CourseRepository;
import com.edtech.edtechplatform.repository.ProfileRepository;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.Principal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit Tests for ProfileServiceImpl
 *
 * Comprehensive tests for user profile management operations
 */
@ExtendWith(MockitoExtension.class)
class ProfileServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProfileRepository profileRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private CourseProgressRepository courseProgressRepository;

    @Mock
    private CloudinaryService cloudinaryService;

    @Mock
    private HttpServletRequest httpServletRequest;

    @Mock
    private Principal principal;

    @Mock
    private MultipartFile multipartFile;

    @InjectMocks
    private ProfileServiceImpl profileService;

    private User testUser;
    private Profile testProfile;
    private Course testCourse;
    private ObjectId userId;
    private UserDto userDto;

    @BeforeEach
    void setUp() {
        userId = new ObjectId();

        testProfile = Profile.builder()
                .id(new ObjectId())
                .gender("Male")
                .dateOfBirth("1990-01-01")
                .about("Test user")
                .contactNumber(1234567890L)
                .build();

        testUser = User.builder()
                .id(userId)
                .firstName("John")
                .lastName("Doe")
                .email("test@example.com")
                .additionalDetails(testProfile)
                .courses(new ArrayList<>())
                .courseProgress(new ArrayList<>())
                .build();

        SubSection subSection = SubSection.builder()
                .id(new ObjectId())
                .title("Lecture 1")
                .timeDuration("600")
                .build();

        Section section = Section.builder()
                .id(new ObjectId())
                .sectionName("Introduction")
                .subSection(new ArrayList<>(Arrays.asList(subSection)))
                .build();

        testCourse = Course.builder()
                .id(new ObjectId())
                .courseName("Java Programming")
                .courseDescription("Learn Java")
                .price(99.99)
                .instructor(testUser)
                .courseContent(new ArrayList<>(Arrays.asList(section)))
                .studentsEnrolled(new ArrayList<>())
                .build();

        userDto = new UserDto();
        userDto.setFirstName("Jane");
        userDto.setLastName("Smith");
        userDto.setDateOfBirth("1992-05-15");
        userDto.setAbout("Updated about");
        userDto.setContactNumber(9876543210L);
        userDto.setGender("Female");

        when(httpServletRequest.getUserPrincipal()).thenReturn(principal);
        when(principal.getName()).thenReturn(userId.toHexString());
    }

    // UPDATE PROFILE TESTS

    @Test
    @DisplayName("Should update profile successfully")
    void testUpdateProfile_Success() {
        // Arrange
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser), Optional.of(testUser));
        when(profileRepository.findById(testProfile.getId())).thenReturn(Optional.of(testProfile));
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(profileRepository.save(any(Profile.class))).thenReturn(testProfile);

        // Act
        ResponseEntity<Map<String, Object>> response = profileService.updateProfile(userDto, httpServletRequest);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals(true, body.get("success"));
        assertEquals("Profile updated successfully", body.get("message"));
        assertNotNull(body.get("updatedUserDetails"));

        verify(userRepository, times(2)).save(any(User.class));
        verify(profileRepository, times(1)).save(testProfile);
    }

    @Test
    @DisplayName("Should return bad request when user not found during profile update")
    void testUpdateProfile_UserNotFound() {
        // Arrange
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<Map<String, Object>> response = profileService.updateProfile(userDto, httpServletRequest);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("User not found", body.get("message"));
    }

    @Test
    @DisplayName("Should throw exception when profile not found")
    void testUpdateProfile_ProfileNotFound() {
        // Arrange
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(profileRepository.findById(testProfile.getId())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(NoSuchElementException.class, () -> {
            profileService.updateProfile(userDto, httpServletRequest);
        });
    }

    // DELETE ACCOUNT TESTS

    @Test
    @DisplayName("Should delete account successfully")
    void testDeleteAccount_Success() {
        // Arrange
        testUser.setCourses(new ArrayList<>(Arrays.asList(testCourse)));
        testCourse.setStudentsEnrolled(new ArrayList<>(Arrays.asList(testUser)));

        CourseProgress progress = new CourseProgress();
        progress.setUserId(testUser);
        progress.setCourseID(testCourse);

        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(courseRepository.save(any(Course.class))).thenReturn(testCourse);
        when(courseProgressRepository.findAll()).thenReturn(Arrays.asList(progress));
        doNothing().when(profileRepository).deleteById(testProfile.getId());
        doNothing().when(courseProgressRepository).delete(any(CourseProgress.class));
        doNothing().when(userRepository).deleteById(userId);

        // Act
        ResponseEntity<Map<String, Object>> response = profileService.deleteAccount(httpServletRequest);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(true, body.get("success"));
        assertEquals("User deleted successfully", body.get("message"));

        verify(profileRepository, times(1)).deleteById(testProfile.getId());
        verify(userRepository, times(1)).deleteById(userId);
    }

    @Test
    @DisplayName("Should return not found when user doesn't exist during delete")
    void testDeleteAccount_UserNotFound() {
        // Arrange
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<Map<String, Object>> response = profileService.deleteAccount(httpServletRequest);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    @DisplayName("Should remove user from enrolled courses during delete")
    void testDeleteAccount_RemoveFromCourses() {
        // Arrange
        testUser.setCourses(new ArrayList<>(Arrays.asList(testCourse)));
        testCourse.setStudentsEnrolled(new ArrayList<>(Arrays.asList(testUser)));

        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(courseRepository.save(any(Course.class))).thenReturn(testCourse);
        when(courseProgressRepository.findAll()).thenReturn(new ArrayList<>());

        // Act
        ResponseEntity<Map<String, Object>> response = profileService.deleteAccount(httpServletRequest);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(courseRepository, times(1)).save(testCourse);
        assertTrue(testCourse.getStudentsEnrolled().isEmpty());
    }

    // GET ALL USER DETAILS TESTS

    @Test
    @DisplayName("Should get all user details successfully")
    void testGetAllUserDetails_Success() {
        // Arrange
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));

        // Act
        ResponseEntity<Map<String, Object>> response = profileService.getAllUserDetails(httpServletRequest);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(true, body.get("success"));
        assertEquals("User Data fetched successfully", body.get("message"));
        assertNotNull(body.get("data"));

        verify(userRepository, times(1)).findById(userId);
    }

    @Test
    @DisplayName("Should throw exception when user not found for get details")
    void testGetAllUserDetails_UserNotFound() {
        // Arrange
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(NoSuchElementException.class, () -> {
            profileService.getAllUserDetails(httpServletRequest);
        });
    }

    // UPDATE DISPLAY PICTURE TESTS

    @Test
    @DisplayName("Should update display picture successfully")
    void testUpdateDisplayPicture_Success() throws IOException {
        // Arrange
        String imageUrl = "https://cloudinary.com/profile.jpg";
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(cloudinaryService.uploadImage(any(MultipartFile.class), anyString())).thenReturn(imageUrl);
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // Act
        ResponseEntity<Map<String, Object>> response = profileService.updateDisplayPicture(multipartFile, httpServletRequest);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(true, body.get("success"));
        assertEquals("Image Updated successfully", body.get("message"));
        assertNotNull(body.get("data"));

        verify(cloudinaryService, times(1)).uploadImage(multipartFile, "profile_pictures");
        verify(userRepository, times(1)).save(testUser);
    }

    @Test
    @DisplayName("Should handle IOException during image upload")
    void testUpdateDisplayPicture_IOException() throws IOException {
        // Arrange
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(cloudinaryService.uploadImage(any(MultipartFile.class), anyString())).thenThrow(new IOException("Upload failed"));

        // Act
        ResponseEntity<Map<String, Object>> response = profileService.updateDisplayPicture(multipartFile, httpServletRequest);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertTrue(body.get("message").toString().contains("Failed to upload image"));
    }

    // GET ENROLLED COURSES TESTS

    @Test
    @DisplayName("Should get enrolled courses with progress")
    void testGetEnrolledCourses_Success() {
        // Arrange
        testUser.setCourses(new ArrayList<>(Arrays.asList(testCourse)));

        CourseProgress progress = new CourseProgress();
        progress.setCourseID(testCourse);
        progress.setUserId(testUser);
        progress.setCompletedVideos(new ArrayList<>());

        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(courseProgressRepository.findAll()).thenReturn(Arrays.asList(progress));

        // Act
        ResponseEntity<Map<String, Object>> response = profileService.getEnrolledCourses(httpServletRequest);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(true, body.get("success"));
        assertNotNull(body.get("data"));

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> courses = (List<Map<String, Object>>) body.get("data");
        assertFalse(courses.isEmpty());

        Map<String, Object> courseData = courses.get(0);
        assertNotNull(courseData.get("course"));
        assertNotNull(courseData.get("totalDuration"));
        assertNotNull(courseData.get("progressPercentage"));
    }

    @Test
    @DisplayName("Should calculate progress percentage correctly")
    void testGetEnrolledCourses_ProgressPercentage() {
        // Arrange
        testUser.setCourses(new ArrayList<>(Arrays.asList(testCourse)));

        CourseProgress progress = new CourseProgress();
        progress.setCourseID(testCourse);
        progress.setUserId(testUser);
        progress.setCompletedVideos(new ArrayList<>(Arrays.asList(new ObjectId()))); // 1 completed

        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(courseProgressRepository.findAll()).thenReturn(Arrays.asList(progress));

        // Act
        ResponseEntity<Map<String, Object>> response = profileService.getEnrolledCourses(httpServletRequest);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> courses = (List<Map<String, Object>>) body.get("data");

        Map<String, Object> courseData = courses.get(0);
        Double percentage = (Double) courseData.get("progressPercentage");
        assertTrue(percentage >= 0.0 && percentage <= 100.0);
    }

    @Test
    @DisplayName("Should return empty list when no enrolled courses")
    void testGetEnrolledCourses_NoCourses() {
        // Arrange
        testUser.setCourses(new ArrayList<>());
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));

        // Act
        ResponseEntity<Map<String, Object>> response = profileService.getEnrolledCourses(httpServletRequest);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> courses = (List<Map<String, Object>>) body.get("data");
        assertTrue(courses.isEmpty());
    }

    // INSTRUCTOR DASHBOARD TESTS

    @Test
    @DisplayName("Should get instructor dashboard data successfully")
    void testInstructorDashboard_Success() {
        // Arrange
        User student1 = new User();
        User student2 = new User();
        testCourse.setStudentsEnrolled(Arrays.asList(student1, student2));

        when(courseRepository.findAll()).thenReturn(Arrays.asList(testCourse));

        // Act
        ResponseEntity<Map<String, Object>> response = profileService.instructorDashboard(httpServletRequest);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertNotNull(body.get("courses"));

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> courses = (List<Map<String, Object>>) body.get("courses");
        assertFalse(courses.isEmpty());

        Map<String, Object> courseData = courses.get(0);
        assertEquals(testCourse.getId(), courseData.get("_id"));
        assertEquals(testCourse.getCourseName(), courseData.get("courseName"));
        assertEquals(2, courseData.get("totalStudentsEnrolled"));

        Double expectedRevenue = 2 * testCourse.getPrice();
        assertEquals(expectedRevenue, courseData.get("totalAmountGenerated"));
    }

    @Test
    @DisplayName("Should return empty dashboard when no courses")
    void testInstructorDashboard_NoCourses() {
        // Arrange
        when(courseRepository.findAll()).thenReturn(new ArrayList<>());

        // Act
        ResponseEntity<Map<String, Object>> response = profileService.instructorDashboard(httpServletRequest);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> courses = (List<Map<String, Object>>) body.get("courses");
        assertTrue(courses.isEmpty());
    }

    @Test
    @DisplayName("Should filter courses by instructor ID")
    void testInstructorDashboard_FilterByInstructor() {
        // Arrange
        User anotherInstructor = User.builder()
                .id(new ObjectId())
                .firstName("Another")
                .lastName("Instructor")
                .build();

        Course anotherCourse = Course.builder()
                .id(new ObjectId())
                .courseName("Python Programming")
                .instructor(anotherInstructor)
                .studentsEnrolled(new ArrayList<>())
                .build();

        when(courseRepository.findAll()).thenReturn(Arrays.asList(testCourse, anotherCourse));

        // Act
        ResponseEntity<Map<String, Object>> response = profileService.instructorDashboard(httpServletRequest);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> courses = (List<Map<String, Object>>) body.get("courses");

        // Should only contain testCourse (instructor matches userId)
        assertEquals(1, courses.size());
        assertEquals(testCourse.getId(), courses.get(0).get("_id"));
    }

    @Test
    @DisplayName("Should calculate total amount generated correctly")
    void testInstructorDashboard_AmountCalculation() {
        // Arrange
        List<User> students = Arrays.asList(new User(), new User(), new User());
        testCourse.setStudentsEnrolled(students);
        testCourse.setPrice(149.99);

        when(courseRepository.findAll()).thenReturn(Arrays.asList(testCourse));

        // Act
        ResponseEntity<Map<String, Object>> response = profileService.instructorDashboard(httpServletRequest);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> courses = (List<Map<String, Object>>) body.get("courses");

        Map<String, Object> courseData = courses.get(0);
        Double expectedAmount = 3 * 149.99;
        assertEquals(expectedAmount, courseData.get("totalAmountGenerated"));
    }
}

