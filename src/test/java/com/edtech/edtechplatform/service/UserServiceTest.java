package com.edtech.edtechplatform.service;

import com.edtech.edtechplatform.dtos.SignupRequestDto;
import com.edtech.edtechplatform.entities.Profile;
import com.edtech.edtechplatform.entities.User;
import com.edtech.edtechplatform.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit Tests for UserService
 *
 * Tests the user creation logic with proper mocking of dependencies
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private SignupRequestDto signupRequestDto;
    private User mockUser;

    @BeforeEach
    void setUp() {
        signupRequestDto = new SignupRequestDto();
        signupRequestDto.setFirstName("John");
        signupRequestDto.setLastName("Doe");
        signupRequestDto.setEmail("john.doe@example.com");
        signupRequestDto.setAccountType("Student");

        mockUser = new User();
        mockUser.setFirstName("John");
        mockUser.setLastName("Doe");
        mockUser.setEmail("john.doe@example.com");
        mockUser.setPassword("hashedPassword123");
        mockUser.setAccountType("Student");
        mockUser.setApproved(true);
        mockUser.setImage("");
        mockUser.setAdditionalDetails(new Profile());
    }

    @Test
    @DisplayName("Should create user successfully with all required fields")
    void testCreateUser_Success() {
        // Arrange
        String hashedPassword = "hashedPassword123";
        boolean approved = true;
        when(userRepository.save(any(User.class))).thenReturn(mockUser);

        // Act
        User result = userService.createUser(signupRequestDto, hashedPassword, approved);

        // Assert
        assertNotNull(result);
        assertEquals("John", result.getFirstName());
        assertEquals("Doe", result.getLastName());
        assertEquals("john.doe@example.com", result.getEmail());
        assertEquals("hashedPassword123", result.getPassword());
        assertEquals("Student", result.getAccountType());
        assertTrue(result.getApproved());
        assertEquals("", result.getImage());
        assertNotNull(result.getAdditionalDetails());

        // Verify repository interaction
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Should create user with approved=false when approval is false")
    void testCreateUser_NotApproved() {
        // Arrange
        String hashedPassword = "hashedPassword123";
        boolean approved = false;

        User unapprovedUser = new User();
        unapprovedUser.setFirstName("John");
        unapprovedUser.setLastName("Doe");
        unapprovedUser.setEmail("john.doe@example.com");
        unapprovedUser.setPassword("hashedPassword123");
        unapprovedUser.setAccountType("Student");
        unapprovedUser.setApproved(false);
        unapprovedUser.setImage("");
        unapprovedUser.setAdditionalDetails(new Profile());

        when(userRepository.save(any(User.class))).thenReturn(unapprovedUser);

        // Act
        User result = userService.createUser(signupRequestDto, hashedPassword, approved);

        // Assert
        assertNotNull(result);
        assertFalse(result.getApproved());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Should create user with Instructor account type")
    void testCreateUser_InstructorAccountType() {
        // Arrange
        signupRequestDto.setAccountType("Instructor");
        String hashedPassword = "hashedPassword123";
        boolean approved = false; // Instructors need approval

        User instructorUser = new User();
        instructorUser.setFirstName("John");
        instructorUser.setLastName("Doe");
        instructorUser.setEmail("john.doe@example.com");
        instructorUser.setPassword("hashedPassword123");
        instructorUser.setAccountType("Instructor");
        instructorUser.setApproved(false);
        instructorUser.setImage("");
        instructorUser.setAdditionalDetails(new Profile());

        when(userRepository.save(any(User.class))).thenReturn(instructorUser);

        // Act
        User result = userService.createUser(signupRequestDto, hashedPassword, approved);

        // Assert
        assertNotNull(result);
        assertEquals("Instructor", result.getAccountType());
        assertFalse(result.getApproved());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Should create user with empty image by default")
    void testCreateUser_DefaultImageIsEmpty() {
        // Arrange
        String hashedPassword = "hashedPassword123";
        boolean approved = true;
        when(userRepository.save(any(User.class))).thenReturn(mockUser);

        // Act
        User result = userService.createUser(signupRequestDto, hashedPassword, approved);

        // Assert
        assertNotNull(result);
        assertEquals("", result.getImage());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Should create user with new Profile object")
    void testCreateUser_ProfileCreated() {
        // Arrange
        String hashedPassword = "hashedPassword123";
        boolean approved = true;

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        when(userRepository.save(any(User.class))).thenReturn(mockUser);

        // Act
        User result = userService.createUser(signupRequestDto, hashedPassword, approved);

        // Assert
        verify(userRepository).save(userCaptor.capture());
        User capturedUser = userCaptor.getValue();
        assertNotNull(capturedUser.getAdditionalDetails());
        assertInstanceOf(Profile.class, capturedUser.getAdditionalDetails());
    }
}

