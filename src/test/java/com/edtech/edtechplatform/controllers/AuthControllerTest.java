package com.edtech.edtechplatform.controllers;

import com.edtech.edtechplatform.dtos.*;
import com.edtech.edtechplatform.entities.OTP;
import com.edtech.edtechplatform.entities.User;
import com.edtech.edtechplatform.repository.OTPRepository;
import com.edtech.edtechplatform.repository.ProfileRepository;
import com.edtech.edtechplatform.repository.UserRepository;
import com.edtech.edtechplatform.service.CustomUserDetailsService;
import com.edtech.edtechplatform.service.MailService;
import com.edtech.edtechplatform.service.UserService;
import com.edtech.edtechplatform.utils.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit Tests for AuthController
 *
 * This test class demonstrates JUnit5 and Spring Boot testing best practices:
 *
 * 1. @WebMvcTest: Focuses on testing the web layer (controllers) without loading the entire context
 * 2. @AutoConfigureMockMvc: Automatically configures MockMvc for testing REST endpoints
 * 3. @MockBean: Creates mock instances of dependencies (repositories, services)
 * 4. MockMvc: Simulates HTTP requests without starting a real server
 * 5. Mockito: Framework for mocking dependencies and verifying interactions
 *
 * Test Structure (AAA Pattern):
 * - Arrange: Set up test data and mock behavior
 * - Act: Execute the method/endpoint being tested
 * - Assert: Verify the results and interactions
 */
@WebMvcTest(controllers = AuthController.class)
@AutoConfigureMockMvc(addFilters = false) // Disable security filters for testing
@ExtendWith(MockitoExtension.class)
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc; // Used to perform HTTP requests in tests

    @Autowired
    private ObjectMapper objectMapper; // Converts objects to JSON and vice versa

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private OTPRepository otpRepository;

    @MockBean
    private PasswordEncoder passwordEncoder;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private MailService mailService;

    @MockBean
    private UserService userService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @MockBean
    private ProfileRepository profileRepository;

    private SignupRequestDto validSignupRequest;
    private LoginRequestDto validLoginRequest;
    private SendOtpRequestDto sendOtpRequest;
    private ChangePasswordRequestDto changePasswordRequest;
    private User testUser;
    private OTP testOtp;

    /**
     * setUp() runs before each test method
     * Initializes common test data to avoid repetition
     */
    @BeforeEach
    void setUp() {
        // Arrange: Create test data objects
        validSignupRequest = new SignupRequestDto();
        validSignupRequest.setFirstName("John");
        validSignupRequest.setLastName("Doe");
        validSignupRequest.setEmail("john.doe@example.com");
        validSignupRequest.setPassword("Password123");
        validSignupRequest.setConfirmPassword("Password123");
        validSignupRequest.setOtp("123456");
        validSignupRequest.setAccountType("Student");

        validLoginRequest = new LoginRequestDto();
        validLoginRequest.setEmail("john.doe@example.com");
        validLoginRequest.setPassword("Password123");

        sendOtpRequest = new SendOtpRequestDto();
        sendOtpRequest.setEmail("john.doe@example.com");

        changePasswordRequest = new ChangePasswordRequestDto();
        changePasswordRequest.setOldPassword("Password123");
        changePasswordRequest.setNewPassword("NewPassword123");

        testUser = User.builder()
                .id(new ObjectId())
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .password("hashedPassword")
                .accountType("Student")
                .approved(true)
                .active(true)
                .build();

        testOtp = OTP.builder()
                .id(new ObjectId())
                .email("john.doe@example.com")
                .otp("123456")
                .createdAt(LocalDateTime.now())
                .build();
    }

    // ==================== SIGNUP TESTS ====================

    @Test
    @DisplayName("Signup - Success: Should register user successfully with valid data")
    void testSignup_Success() throws Exception {
        // Arrange: Mock the behavior of dependencies
        when(userRepository.findByEmail(validSignupRequest.getEmail())).thenReturn(Optional.empty());
        when(otpRepository.findTopByEmailOrderByCreatedAtDesc(validSignupRequest.getEmail()))
                .thenReturn(Optional.of(testOtp));
        when(passwordEncoder.encode(validSignupRequest.getPassword())).thenReturn("hashedPassword");
        when(userService.createUser(any(SignupRequestDto.class), anyString(), anyBoolean()))
                .thenReturn(testUser);

        // Act: Perform POST request to /api/auth/signup
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validSignupRequest)))
                // Assert: Verify response
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("User registered successfully"))
                .andExpect(jsonPath("$.user.email").value("john.doe@example.com"));

        // Verify: Check that dependencies were called correctly
        verify(userRepository, times(1)).findByEmail(validSignupRequest.getEmail());
        verify(otpRepository, times(1)).findTopByEmailOrderByCreatedAtDesc(validSignupRequest.getEmail());
        verify(passwordEncoder, times(1)).encode(validSignupRequest.getPassword());
        verify(userService, times(1)).createUser(any(SignupRequestDto.class), anyString(), anyBoolean());
    }

    @Test
    @DisplayName("Signup - Failure: Should fail when passwords don't match")
    void testSignup_PasswordMismatch() throws Exception {
        // Arrange: Modify request to have mismatched passwords
        validSignupRequest.setConfirmPassword("DifferentPassword");

        // Act & Assert
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validSignupRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Password and Confirm Password do not match. Please try again."));

        // Verify: No database operations should occur
        verify(userRepository, never()).findByEmail(anyString());
        verify(userService, never()).createUser(any(), anyString(), anyBoolean());
    }

    @Test
    @DisplayName("Signup - Failure: Should fail when user already exists")
    void testSignup_UserAlreadyExists() throws Exception {
        // Arrange: Mock that user already exists
        when(userRepository.findByEmail(validSignupRequest.getEmail())).thenReturn(Optional.of(testUser));

        // Act & Assert
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validSignupRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("User already exists. Please sign in to continue."));

        // Verify
        verify(userRepository, times(1)).findByEmail(validSignupRequest.getEmail());
        verify(userService, never()).createUser(any(), anyString(), anyBoolean());
    }

    @Test
    @DisplayName("Signup - Failure: Should fail when OTP is invalid")
    void testSignup_InvalidOtp() throws Exception {
        // Arrange: Mock invalid OTP
        when(userRepository.findByEmail(validSignupRequest.getEmail())).thenReturn(Optional.empty());
        when(otpRepository.findTopByEmailOrderByCreatedAtDesc(validSignupRequest.getEmail()))
                .thenReturn(Optional.empty()); // No OTP found

        // Act & Assert
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validSignupRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("The OTP is not valid"));

        // Verify
        verify(userService, never()).createUser(any(), anyString(), anyBoolean());
    }

    @Test
    @DisplayName("Signup - Failure: Should fail when OTP doesn't match")
    void testSignup_OtpMismatch() throws Exception {
        // Arrange: Mock OTP with different value
        OTP wrongOtp = OTP.builder()
                .email("john.doe@example.com")
                .otp("654321") // Different OTP
                .createdAt(LocalDateTime.now())
                .build();

        when(userRepository.findByEmail(validSignupRequest.getEmail())).thenReturn(Optional.empty());
        when(otpRepository.findTopByEmailOrderByCreatedAtDesc(validSignupRequest.getEmail()))
                .thenReturn(Optional.of(wrongOtp));

        // Act & Assert
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validSignupRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("The OTP is not valid"));
    }

    @Test
    @DisplayName("Signup - Instructor Account: Should set approved=false for Instructor")
    void testSignup_InstructorNotApproved() throws Exception {
        // Arrange: Change account type to Instructor
        validSignupRequest.setAccountType("Instructor");
        User instructorUser = User.builder()
                .id(new ObjectId())
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .password("hashedPassword")
                .accountType("Instructor")
                .approved(false) // Instructors need approval
                .active(true)
                .build();

        when(userRepository.findByEmail(validSignupRequest.getEmail())).thenReturn(Optional.empty());
        when(otpRepository.findTopByEmailOrderByCreatedAtDesc(validSignupRequest.getEmail()))
                .thenReturn(Optional.of(testOtp));
        when(passwordEncoder.encode(validSignupRequest.getPassword())).thenReturn("hashedPassword");
        when(userService.createUser(any(SignupRequestDto.class), anyString(), eq(false)))
                .thenReturn(instructorUser);

        // Act & Assert
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validSignupRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // Verify that approved was set to false
        verify(userService, times(1)).createUser(any(SignupRequestDto.class), anyString(), eq(false));
    }

    // ==================== LOGIN TESTS ====================

    @Test
    @DisplayName("Login - Success: Should login user with valid credentials")
    void testLogin_Success() throws Exception {
        // Arrange
        when(userRepository.findByEmail(validLoginRequest.getEmail())).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(validLoginRequest.getPassword(), testUser.getPassword())).thenReturn(true);
        when(jwtUtil.generateToken(testUser)).thenReturn("mock-jwt-token");

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validLoginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("User Login Success"))
                .andExpect(jsonPath("$.token").value("mock-jwt-token"))
                .andExpect(jsonPath("$.user.email").value("john.doe@example.com"))
                .andExpect(jsonPath("$.user.password").doesNotExist()); // Password should be hidden

        // Verify
        verify(userRepository, times(1)).findByEmail(validLoginRequest.getEmail());
        verify(passwordEncoder, times(1)).matches(validLoginRequest.getPassword(), testUser.getPassword());
        verify(jwtUtil, times(1)).generateToken(testUser);
    }

    @Test
    @DisplayName("Login - Failure: Should fail when user doesn't exist")
    void testLogin_UserNotFound() throws Exception {
        // Arrange: Mock user not found
        when(userRepository.findByEmail(validLoginRequest.getEmail())).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validLoginRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("User is not Registered with Us Please SignUp to Continue"));

        // Verify
        verify(userRepository, times(1)).findByEmail(validLoginRequest.getEmail());
        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(jwtUtil, never()).generateToken(any());
    }

    @Test
    @DisplayName("Login - Failure: Should fail with incorrect password")
    void testLogin_IncorrectPassword() throws Exception {
        // Arrange: Mock password doesn't match
        when(userRepository.findByEmail(validLoginRequest.getEmail())).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(validLoginRequest.getPassword(), testUser.getPassword())).thenReturn(false);

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validLoginRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Password is incorrect"));

        // Verify
        verify(userRepository, times(1)).findByEmail(validLoginRequest.getEmail());
        verify(passwordEncoder, times(1)).matches(validLoginRequest.getPassword(), testUser.getPassword());
        verify(jwtUtil, never()).generateToken(any());
    }

    // ==================== SEND OTP TESTS ====================

    @Test
    @DisplayName("Send OTP - Success: Should generate and send OTP")
    void testSendOtp_Success() throws Exception {
        // Arrange: Mock OTP save and email send
        when(otpRepository.findByOtp(anyString())).thenReturn(Optional.empty()); // OTP is unique
        when(otpRepository.save(any(OTP.class))).thenReturn(testOtp);
        doNothing().when(mailService).sendOtp(anyString(), anyString());

        // Act & Assert
        mockMvc.perform(post("/api/auth/send-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sendOtpRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("OTP Sent Successfully, Please check your mail!"));

        // Verify
        verify(otpRepository, times(1)).save(any(OTP.class));
        verify(mailService, times(1)).sendOtp(eq("john.doe@example.com"), anyString());
    }

    @Test
    @DisplayName("Send OTP - Success: Should generate unique OTP if collision occurs")
    void testSendOtp_OtpCollision() throws Exception {
        // Arrange: Simulate OTP collision on first attempt
        when(otpRepository.findByOtp(anyString()))
                .thenReturn(Optional.of(testOtp)) // First OTP exists
                .thenReturn(Optional.empty());     // Second OTP is unique
        when(otpRepository.save(any(OTP.class))).thenReturn(testOtp);
        doNothing().when(mailService).sendOtp(anyString(), anyString());

        // Act & Assert
        mockMvc.perform(post("/api/auth/send-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sendOtpRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // Verify: findByOtp should be called at least twice due to collision
        verify(otpRepository, atLeast(2)).findByOtp(anyString());
        verify(otpRepository, times(1)).save(any(OTP.class));
    }

    // ==================== CHANGE PASSWORD TESTS ====================

    @Test
    @DisplayName("Change Password - Success: Should update password with valid old password")
    void testChangePassword_Success() throws Exception {
        // Arrange
        String userId = testUser.getId().toString();
        when(userRepository.findById(any(ObjectId.class))).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(changePasswordRequest.getOldPassword(), testUser.getPassword()))
                .thenReturn(true);
        when(passwordEncoder.encode(changePasswordRequest.getNewPassword())).thenReturn("newHashedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // Act & Assert
        mockMvc.perform(post("/api/auth/change-password")
                        .header("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(changePasswordRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Password updated successfully"));

        // Verify
        verify(userRepository, times(1)).findById(any(ObjectId.class));
        verify(passwordEncoder, times(1)).matches(changePasswordRequest.getOldPassword(), testUser.getPassword());
        verify(passwordEncoder, times(1)).encode(changePasswordRequest.getNewPassword());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Change Password - Failure: Should fail when user not found")
    void testChangePassword_UserNotFound() throws Exception {
        // Arrange: Mock user not found
        String userId = "507f1f77bcf86cd799439011"; // Non-existent ID
        when(userRepository.findById(any(ObjectId.class))).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(post("/api/auth/change-password")
                        .header("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(changePasswordRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("User not found"));

        // Verify
        verify(userRepository, times(1)).findById(any(ObjectId.class));
        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Change Password - Failure: Should fail when old password is incorrect")
    void testChangePassword_IncorrectOldPassword() throws Exception {
        // Arrange: Mock incorrect old password
        String userId = testUser.getId().toString();
        when(userRepository.findById(any(ObjectId.class))).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(changePasswordRequest.getOldPassword(), testUser.getPassword()))
                .thenReturn(false);

        // Act & Assert
        mockMvc.perform(post("/api/auth/change-password")
                        .header("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(changePasswordRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("The password is incorrect"));

        // Verify
        verify(userRepository, times(1)).findById(any(ObjectId.class));
        verify(passwordEncoder, times(1)).matches(changePasswordRequest.getOldPassword(), testUser.getPassword());
        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).save(any(User.class));
    }
}

