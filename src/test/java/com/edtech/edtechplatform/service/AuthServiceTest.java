package com.edtech.edtechplatform.service;

import com.edtech.edtechplatform.dtos.*;
import com.edtech.edtechplatform.entities.OTP;
import com.edtech.edtechplatform.entities.Profile;
import com.edtech.edtechplatform.entities.User;
import com.edtech.edtechplatform.repository.OTPRepository;
import com.edtech.edtechplatform.repository.ProfileRepository;
import com.edtech.edtechplatform.repository.UserRepository;
import com.edtech.edtechplatform.utils.JwtUtil;
import jakarta.mail.MessagingException;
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
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit Tests for AuthService
 *
 * Comprehensive tests for authentication operations including
 * OTP, signup, login, password reset, and password change
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private OTPRepository otpRepository;

    @Mock
    private ProfileRepository profileRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private MailService mailService;

    @InjectMocks
    private AuthService authService;

    private SendOtpRequestDto sendOtpRequestDto;
    private SignupRequestDto signupRequestDto;
    private LoginRequestDto loginRequestDto;
    private ResetPasswordTokenRequestDto resetPasswordTokenRequestDto;
    private ResetPasswordRequestDto resetPasswordRequestDto;
    private ChangePasswordRequestDto changePasswordRequestDto;
    private User testUser;
    private Profile testProfile;
    private OTP testOtp;

    @BeforeEach
    void setUp() {
        sendOtpRequestDto = new SendOtpRequestDto();
        sendOtpRequestDto.setEmail("test@example.com");

        signupRequestDto = new SignupRequestDto();
        signupRequestDto.setFirstName("John");
        signupRequestDto.setLastName("Doe");
        signupRequestDto.setEmail("test@example.com");
        signupRequestDto.setPassword("password123");
        signupRequestDto.setConfirmPassword("password123");
        signupRequestDto.setOtp("123456");
        signupRequestDto.setAccountType("Student");
        signupRequestDto.setContactNumber("1234567890");

        loginRequestDto = new LoginRequestDto();
        loginRequestDto.setEmail("test@example.com");
        loginRequestDto.setPassword("password123");

        resetPasswordTokenRequestDto = new ResetPasswordTokenRequestDto();
        resetPasswordTokenRequestDto.setEmail("test@example.com");

        resetPasswordRequestDto = new ResetPasswordRequestDto();
        resetPasswordRequestDto.setToken("reset-token-123");
        resetPasswordRequestDto.setPassword("newpassword123");
        resetPasswordRequestDto.setConfirmPassword("newpassword123");

        changePasswordRequestDto = new ChangePasswordRequestDto();
        changePasswordRequestDto.setOldPassword("password123");
        changePasswordRequestDto.setNewPassword("newpassword123");
        changePasswordRequestDto.setConfirmNewPassword("newpassword123");

        testProfile = Profile.builder()
                .id(new ObjectId())
                .contactNumber(1234567890L)
                .build();

        testUser = User.builder()
                .id(new ObjectId())
                .firstName("John")
                .lastName("Doe")
                .email("test@example.com")
                .password("encodedPassword")
                .accountType("Student")
                .active(true)
                .approved(true)
                .additionalDetails(testProfile)
                .courses(new ArrayList<>())
                .courseProgress(new ArrayList<>())
                .createdAt(new Date())
                .updatedAt(new Date())
                .build();

        testOtp = OTP.builder()
                .id(new ObjectId())
                .email("test@example.com")
                .otp("123456")
                .createdAt(LocalDateTime.now())
                .build();
    }

    // SEND OTP TESTS

    @Test
    @DisplayName("Should send OTP successfully")
    void testSendOTP_Success() throws MessagingException {
        // Arrange
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(otpRepository.save(any(OTP.class))).thenReturn(testOtp);
        doNothing().when(mailService).sendOtp(anyString(), anyString());

        // Act
        ResponseEntity<Map<String, Object>> response = authService.sendOTP(sendOtpRequestDto);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals(true, body.get("success"));
        assertEquals("OTP sent successfully", body.get("message"));

        verify(userRepository, times(1)).findByEmail("test@example.com");
        verify(otpRepository, times(1)).save(any(OTP.class));
        verify(mailService, times(1)).sendOtp(anyString(), anyString());
    }

    @Test
    @DisplayName("Should return bad request when email is null")
    void testSendOTP_NullEmail() {
        // Arrange
        sendOtpRequestDto.setEmail(null);

        // Act
        ResponseEntity<Map<String, Object>> response = authService.sendOTP(sendOtpRequestDto);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Email is required", body.get("message"));
    }

    @Test
    @DisplayName("Should return bad request when email is empty")
    void testSendOTP_EmptyEmail() {
        // Arrange
        sendOtpRequestDto.setEmail("   ");

        // Act
        ResponseEntity<Map<String, Object>> response = authService.sendOTP(sendOtpRequestDto);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Email is required", body.get("message"));
    }

    @Test
    @DisplayName("Should return bad request when user already exists")
    void testSendOTP_UserAlreadyExists() {
        // Arrange
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));

        // Act
        ResponseEntity<Map<String, Object>> response = authService.sendOTP(sendOtpRequestDto);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("User already exists", body.get("message"));

        verify(otpRepository, never()).save(any(OTP.class));
        verify(mailService, never()).sendOtp(anyString(), anyString());
    }

    @Test
    @DisplayName("Should handle exception during OTP send")
    void testSendOTP_Exception() throws MessagingException {
        // Arrange
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(otpRepository.save(any(OTP.class))).thenReturn(testOtp);
        doThrow(new RuntimeException("Email service error")).when(mailService).sendOtp(anyString(), anyString());

        // Act
        ResponseEntity<Map<String, Object>> response = authService.sendOTP(sendOtpRequestDto);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertTrue(body.get("message").toString().contains("Failed to send OTP"));
    }

    // SIGNUP TESTS

    @Test
    @DisplayName("Should signup successfully")
    void testSignup_Success() {
        // Arrange
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(otpRepository.findTopByEmailOrderByCreatedAtDesc(anyString())).thenReturn(Optional.of(testOtp));
        when(profileRepository.save(any(Profile.class))).thenReturn(testProfile);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(jwtUtil.generateToken(any(User.class))).thenReturn("jwt-token");
        doNothing().when(otpRepository).delete(any(OTP.class));

        // Act
        ResponseEntity<Map<String, Object>> response = authService.signup(signupRequestDto);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(true, body.get("success"));
        assertEquals("User registered successfully", body.get("message"));
        assertNotNull(body.get("token"));
        assertNotNull(body.get("user"));

        verify(profileRepository, times(1)).save(any(Profile.class));
        verify(userRepository, times(1)).save(any(User.class));
        verify(otpRepository, times(1)).delete(any(OTP.class));
    }

    @Test
    @DisplayName("Should return bad request when first name is null")
    void testSignup_NullFirstName() {
        // Arrange
        signupRequestDto.setFirstName(null);

        // Act
        ResponseEntity<Map<String, Object>> response = authService.signup(signupRequestDto);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("First name is required", body.get("message"));
    }

    @Test
    @DisplayName("Should return bad request when passwords don't match")
    void testSignup_PasswordMismatch() {
        // Arrange
        signupRequestDto.setConfirmPassword("differentpassword");

        // Act
        ResponseEntity<Map<String, Object>> response = authService.signup(signupRequestDto);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Passwords do not match", body.get("message"));
    }

    @Test
    @DisplayName("Should return bad request when user already exists during signup")
    void testSignup_UserAlreadyExists() {
        // Arrange
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));

        // Act
        ResponseEntity<Map<String, Object>> response = authService.signup(signupRequestDto);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("User already exists", body.get("message"));
    }

    @Test
    @DisplayName("Should return bad request when OTP is invalid")
    void testSignup_InvalidOTP() {
        // Arrange
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(otpRepository.findTopByEmailOrderByCreatedAtDesc(anyString())).thenReturn(Optional.empty());

        // Act
        ResponseEntity<Map<String, Object>> response = authService.signup(signupRequestDto);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Invalid OTP", body.get("message"));
    }

    @Test
    @DisplayName("Should return bad request when OTP doesn't match")
    void testSignup_OTPMismatch() {
        // Arrange
        testOtp.setOtp("999999");
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(otpRepository.findTopByEmailOrderByCreatedAtDesc(anyString())).thenReturn(Optional.of(testOtp));

        // Act
        ResponseEntity<Map<String, Object>> response = authService.signup(signupRequestDto);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Invalid OTP", body.get("message"));
    }

    @Test
    @DisplayName("Should return bad request when OTP has expired")
    void testSignup_ExpiredOTP() {
        // Arrange
        testOtp.setCreatedAt(LocalDateTime.now().minusMinutes(10));
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(otpRepository.findTopByEmailOrderByCreatedAtDesc(anyString())).thenReturn(Optional.of(testOtp));

        // Act
        ResponseEntity<Map<String, Object>> response = authService.signup(signupRequestDto);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("OTP has expired", body.get("message"));
    }

    @Test
    @DisplayName("Should handle invalid contact number format")
    void testSignup_InvalidContactNumber() {
        // Arrange
        signupRequestDto.setContactNumber("invalid");
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(otpRepository.findTopByEmailOrderByCreatedAtDesc(anyString())).thenReturn(Optional.of(testOtp));

        // Act
        ResponseEntity<Map<String, Object>> response = authService.signup(signupRequestDto);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Invalid contact number format", body.get("message"));
    }

    @Test
    @DisplayName("Should signup with null contact number")
    void testSignup_NullContactNumber() {
        // Arrange
        signupRequestDto.setContactNumber(null);
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(otpRepository.findTopByEmailOrderByCreatedAtDesc(anyString())).thenReturn(Optional.of(testOtp));
        when(profileRepository.save(any(Profile.class))).thenReturn(testProfile);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(jwtUtil.generateToken(any(User.class))).thenReturn("jwt-token");

        // Act
        ResponseEntity<Map<String, Object>> response = authService.signup(signupRequestDto);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    // LOGIN TESTS

    @Test
    @DisplayName("Should login successfully")
    void testLogin_Success() {
        // Arrange
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);
        when(jwtUtil.generateToken(any(User.class))).thenReturn("jwt-token");

        // Act
        ResponseEntity<Map<String, Object>> response = authService.login(loginRequestDto);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(true, body.get("success"));
        assertEquals("Login successful", body.get("message"));
        assertNotNull(body.get("token"));
        assertNotNull(body.get("user"));

        verify(userRepository, times(1)).findByEmail("test@example.com");
        verify(passwordEncoder, times(1)).matches(anyString(), anyString());
    }

    @Test
    @DisplayName("Should return bad request when email is null during login")
    void testLogin_NullEmail() {
        // Arrange
        loginRequestDto.setEmail(null);

        // Act
        ResponseEntity<Map<String, Object>> response = authService.login(loginRequestDto);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Email and password are required", body.get("message"));
    }

    @Test
    @DisplayName("Should return bad request when password is null during login")
    void testLogin_NullPassword() {
        // Arrange
        loginRequestDto.setPassword(null);

        // Act
        ResponseEntity<Map<String, Object>> response = authService.login(loginRequestDto);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Email and password are required", body.get("message"));
    }

    @Test
    @DisplayName("Should return bad request when user not found during login")
    void testLogin_UserNotFound() {
        // Arrange
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        // Act
        ResponseEntity<Map<String, Object>> response = authService.login(loginRequestDto);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("User not found", body.get("message"));
    }

    @Test
    @DisplayName("Should return bad request when password is incorrect")
    void testLogin_InvalidCredentials() {
        // Arrange
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        // Act
        ResponseEntity<Map<String, Object>> response = authService.login(loginRequestDto);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Invalid credentials", body.get("message"));
    }

    @Test
    @DisplayName("Should return bad request when account is deactivated")
    void testLogin_AccountDeactivated() {
        // Arrange
        testUser.setActive(false);
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);

        // Act
        ResponseEntity<Map<String, Object>> response = authService.login(loginRequestDto);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Account is deactivated", body.get("message"));
    }

    // SEND RESET PASSWORD TOKEN TESTS

    @Test
    @DisplayName("Should send reset password token successfully")
    void testSendResetPasswordToken_Success() throws MessagingException {
        // Arrange
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        doNothing().when(mailService).sendMail(anyString(), anyString(), anyString());

        // Act
        ResponseEntity<Map<String, Object>> response = authService.sendResetPasswordToken(resetPasswordTokenRequestDto);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(true, body.get("success"));
        assertEquals("Reset password link sent to your email", body.get("message"));

        verify(userRepository, times(1)).save(any(User.class));
        verify(mailService, times(1)).sendMail(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("Should return bad request when email is null for reset token")
    void testSendResetPasswordToken_NullEmail() {
        // Arrange
        resetPasswordTokenRequestDto.setEmail(null);

        // Act
        ResponseEntity<Map<String, Object>> response = authService.sendResetPasswordToken(resetPasswordTokenRequestDto);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Email is required", body.get("message"));
    }

    @Test
    @DisplayName("Should return bad request when user not found for reset token")
    void testSendResetPasswordToken_UserNotFound() {
        // Arrange
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        // Act
        ResponseEntity<Map<String, Object>> response = authService.sendResetPasswordToken(resetPasswordTokenRequestDto);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("User not found", body.get("message"));
    }

    @Test
    @DisplayName("Should handle MessagingException during reset token send")
    void testSendResetPasswordToken_MessagingException() throws MessagingException {
        // Arrange
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        doThrow(new MessagingException("Email error")).when(mailService).sendMail(anyString(), anyString(), anyString());

        // Act
        ResponseEntity<Map<String, Object>> response = authService.sendResetPasswordToken(resetPasswordTokenRequestDto);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertTrue(body.get("message").toString().contains("Failed to send email"));
    }

    // RESET PASSWORD TESTS

    @Test
    @DisplayName("Should reset password successfully")
    void testResetPassword_Success() {
        // Arrange
        testUser.setToken("reset-token-123");
        testUser.setResetPasswordExpires(new Date(System.currentTimeMillis() + 3600000));
        when(userRepository.findAll()).thenReturn(List.of(testUser));
        when(passwordEncoder.encode(anyString())).thenReturn("newEncodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // Act
        ResponseEntity<Map<String, Object>> response = authService.resetPassword(resetPasswordRequestDto);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(true, body.get("success"));
        assertEquals("Password reset successfully", body.get("message"));

        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Should return bad request when token is null")
    void testResetPassword_NullToken() {
        // Arrange
        resetPasswordRequestDto.setToken(null);

        // Act
        ResponseEntity<Map<String, Object>> response = authService.resetPassword(resetPasswordRequestDto);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("All fields are required", body.get("message"));
    }

    @Test
    @DisplayName("Should return bad request when passwords don't match during reset")
    void testResetPassword_PasswordMismatch() {
        // Arrange
        resetPasswordRequestDto.setConfirmPassword("differentpassword");

        // Act
        ResponseEntity<Map<String, Object>> response = authService.resetPassword(resetPasswordRequestDto);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Passwords do not match", body.get("message"));
    }

    @Test
    @DisplayName("Should return bad request when reset token is invalid")
    void testResetPassword_InvalidToken() {
        // Arrange
        when(userRepository.findAll()).thenReturn(List.of(testUser));

        // Act
        ResponseEntity<Map<String, Object>> response = authService.resetPassword(resetPasswordRequestDto);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Invalid reset token", body.get("message"));
    }

    @Test
    @DisplayName("Should return bad request when reset token has expired")
    void testResetPassword_ExpiredToken() {
        // Arrange
        testUser.setToken("reset-token-123");
        testUser.setResetPasswordExpires(new Date(System.currentTimeMillis() - 3600000)); // Expired
        when(userRepository.findAll()).thenReturn(List.of(testUser));

        // Act
        ResponseEntity<Map<String, Object>> response = authService.resetPassword(resetPasswordRequestDto);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Reset token has expired", body.get("message"));
    }

    // CHANGE PASSWORD TESTS

    @Test
    @DisplayName("Should change password successfully")
    void testChangePassword_Success() throws MessagingException {
        // Arrange
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);
        when(passwordEncoder.encode(anyString())).thenReturn("newEncodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        doNothing().when(mailService).sendMail(anyString(), anyString(), anyString());

        // Act
        ResponseEntity<Map<String, Object>> response = authService.changePassword(changePasswordRequestDto, "test@example.com");

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(true, body.get("success"));
        assertEquals("Password changed successfully", body.get("message"));

        verify(userRepository, times(1)).save(any(User.class));
        verify(mailService, times(1)).sendMail(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("Should return bad request when user not found during password change")
    void testChangePassword_UserNotFound() {
        // Arrange
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        // Act
        ResponseEntity<Map<String, Object>> response = authService.changePassword(changePasswordRequestDto, "test@example.com");

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("User not found", body.get("message"));
    }

    @Test
    @DisplayName("Should return bad request when old password is incorrect")
    void testChangePassword_IncorrectOldPassword() {
        // Arrange
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        // Act
        ResponseEntity<Map<String, Object>> response = authService.changePassword(changePasswordRequestDto, "test@example.com");

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Old password is incorrect", body.get("message"));
    }

    @Test
    @DisplayName("Should return bad request when new passwords don't match")
    void testChangePassword_NewPasswordMismatch() {
        // Arrange
        changePasswordRequestDto.setConfirmNewPassword("differentpassword");
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);

        // Act
        ResponseEntity<Map<String, Object>> response = authService.changePassword(changePasswordRequestDto, "test@example.com");

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("New passwords do not match", body.get("message"));
    }

    @Test
    @DisplayName("Should handle MessagingException during password change confirmation")
    void testChangePassword_MessagingException() throws MessagingException {
        // Arrange
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);
        when(passwordEncoder.encode(anyString())).thenReturn("newEncodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        doThrow(new MessagingException("Email error")).when(mailService).sendMail(anyString(), anyString(), anyString());

        // Act
        ResponseEntity<Map<String, Object>> response = authService.changePassword(changePasswordRequestDto, "test@example.com");

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertEquals(false, body.get("success"));
        assertTrue(body.get("message").toString().contains("Password changed but failed to send confirmation email"));
    }
}

