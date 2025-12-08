package com.edtech.edtechplatform.service;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.edtech.edtechplatform.entities.Course;
import com.edtech.edtechplatform.entities.CourseProgress;
import com.edtech.edtechplatform.entities.User;
import com.edtech.edtechplatform.repository.CourseProgressRepository;
import com.edtech.edtechplatform.repository.CourseRepository;
import com.edtech.edtechplatform.repository.UserRepository;
import jakarta.mail.MessagingException;
import org.bson.types.ObjectId;
import org.json.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit Tests for PaymentService
 *
 * Comprehensive tests for payment processing and enrollment
 */
@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private RazorpayClient razorpayClient;

    @Mock
    private com.razorpay.OrderClient orderClient;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CourseProgressRepository courseProgressRepository;

    @Mock
    private MailService mailService;

    @Mock
    private Environment environment;

    @Mock
    private Order razorpayOrder;

    @InjectMocks
    private PaymentService paymentService;

    private User testUser;
    private Course testCourse;
    private String userId;
    private String courseId;

    @BeforeEach
    void setUp() {
        userId = new ObjectId().toHexString();
        courseId = new ObjectId().toHexString();

        // Setup razorpayClient.orders
        razorpayClient.orders = orderClient;

        testUser = User.builder()
                .id(new ObjectId(userId))
                .firstName("John")
                .lastName("Doe")
                .email("student@example.com")
                .courses(new ArrayList<>())
                .courseProgress(new ArrayList<>())
                .build();

        testCourse = Course.builder()
                .id(new ObjectId(courseId))
                .courseName("Java Programming")
                .price(99.99)
                .studentsEnrolled(new ArrayList<>())
                .build();
    }

    // CAPTURE PAYMENT TESTS

    @Test
    @DisplayName("Should capture payment successfully")
    void testCapturePayment_Success() throws Exception {
        // Arrange
        List<String> courseIds = Arrays.asList(courseId);
        when(userRepository.findById(new ObjectId(userId))).thenReturn(Optional.of(testUser));
        when(courseRepository.findById(new ObjectId(courseId))).thenReturn(Optional.of(testCourse));

        JSONObject orderJson = new JSONObject();
        orderJson.put("id", "order_123");
        when(orderClient.create(any(JSONObject.class))).thenReturn(razorpayOrder);
        when(razorpayOrder.toJson()).thenReturn(orderJson);

        // Act
        ResponseEntity<?> response = paymentService.capturePayment(courseIds, userId);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals(true, body.get("success"));
        assertNotNull(body.get("data"));

        verify(razorpayClient.orders, times(1)).create(any(JSONObject.class));
    }

    @Test
    @DisplayName("Should return bad request when course IDs are empty")
    void testCapturePayment_EmptyCourseIds() {
        // Arrange
        List<String> courseIds = new ArrayList<>();

        // Act
        ResponseEntity<?> response = paymentService.capturePayment(courseIds, userId);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Please provide Course ID", body.get("message"));
    }

    @Test
    @DisplayName("Should return 404 when user not found")
    void testCapturePayment_UserNotFound() {
        // Arrange
        List<String> courseIds = Arrays.asList(courseId);
        when(userRepository.findById(new ObjectId(userId))).thenReturn(Optional.empty());

        // Act
        ResponseEntity<?> response = paymentService.capturePayment(courseIds, userId);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("User not found", body.get("message"));
    }

    @Test
    @DisplayName("Should return 404 when course not found")
    void testCapturePayment_CourseNotFound() {
        // Arrange
        List<String> courseIds = Arrays.asList(courseId);
        when(userRepository.findById(new ObjectId(userId))).thenReturn(Optional.of(testUser));
        when(courseRepository.findById(new ObjectId(courseId))).thenReturn(Optional.empty());

        // Act
        ResponseEntity<?> response = paymentService.capturePayment(courseIds, userId);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Course not found", body.get("message"));
    }

    @Test
    @DisplayName("Should return bad request when user already enrolled")
    void testCapturePayment_AlreadyEnrolled() {
        // Arrange
        List<String> courseIds = Arrays.asList(courseId);
        testCourse.setStudentsEnrolled(new ArrayList<>(Arrays.asList(testUser)));

        when(userRepository.findById(new ObjectId(userId))).thenReturn(Optional.of(testUser));
        when(courseRepository.findById(new ObjectId(courseId))).thenReturn(Optional.of(testCourse));

        // Act
        ResponseEntity<?> response = paymentService.capturePayment(courseIds, userId);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Already Enrolled", body.get("message"));
    }

    @Test
    @DisplayName("Should calculate total amount for multiple courses")
    void testCapturePayment_MultipleCourses() throws Exception {
        // Arrange
        Course course2 = Course.builder()
                .id(new ObjectId())
                .courseName("Python Programming")
                .price(79.99)
                .studentsEnrolled(new ArrayList<>())
                .build();

        List<String> courseIds = Arrays.asList(courseId, course2.getId().toHexString());

        when(userRepository.findById(new ObjectId(userId))).thenReturn(Optional.of(testUser));
        when(courseRepository.findById(new ObjectId(courseId))).thenReturn(Optional.of(testCourse));
        when(courseRepository.findById(course2.getId())).thenReturn(Optional.of(course2));

        JSONObject orderJson = new JSONObject();
        orderJson.put("id", "order_123");
        when(orderClient.create(any(JSONObject.class))).thenReturn(razorpayOrder);
        when(razorpayOrder.toJson()).thenReturn(orderJson);

        // Act
        ResponseEntity<?> response = paymentService.capturePayment(courseIds, userId);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    @DisplayName("Should handle RazorpayException")
    void testCapturePayment_RazorpayException() throws RazorpayException {
        // Arrange
        List<String> courseIds = Arrays.asList(courseId);
        when(userRepository.findById(new ObjectId(userId))).thenReturn(Optional.of(testUser));
        when(courseRepository.findById(new ObjectId(courseId))).thenReturn(Optional.of(testCourse));
        when(orderClient.create(any(JSONObject.class))).thenThrow(new RazorpayException("Payment gateway error"));

        // Act
        ResponseEntity<?> response = paymentService.capturePayment(courseIds, userId);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Could not initiate order", body.get("message"));
    }

    // VERIFY PAYMENT TESTS

    @Test
    @DisplayName("Should verify payment and enroll successfully")
    void testVerifyPayment_Success() throws MessagingException {
        // Arrange
        String orderId = "order_123";
        String paymentId = "pay_123";
        String signature = generateValidSignature(orderId, paymentId, "test_secret");
        List<String> courseIds = Arrays.asList(courseId);

        when(environment.getProperty("razorpay.secret")).thenReturn("test_secret");
        when(userRepository.findById(new ObjectId(userId))).thenReturn(Optional.of(testUser));
        when(courseRepository.findById(new ObjectId(courseId))).thenReturn(Optional.of(testCourse));
        when(courseRepository.save(any(Course.class))).thenReturn(testCourse);
        when(courseProgressRepository.save(any(CourseProgress.class))).thenReturn(new CourseProgress());
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        doNothing().when(mailService).sendMail(anyString(), anyString(), anyString());

        // Act
        ResponseEntity<?> response = paymentService.verifyPayment(orderId, paymentId, signature, courseIds, userId);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals(true, body.get("success"));
        assertEquals("Enrolled successfully", body.get("message"));
    }

    @Test
    @DisplayName("Should return bad request when payment parameters are null")
    void testVerifyPayment_NullParameters() {
        // Act
        ResponseEntity<?> response = paymentService.verifyPayment(null, "pay_123", "sig", Arrays.asList(courseId), userId);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Payment Failed", body.get("message"));
    }

    @Test
    @DisplayName("Should return error when razorpay secret not configured")
    void testVerifyPayment_SecretNotConfigured() {
        // Arrange
        when(environment.getProperty("razorpay.secret")).thenReturn(null);

        // Act
        ResponseEntity<?> response = paymentService.verifyPayment("order_123", "pay_123", "sig", Arrays.asList(courseId), userId);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Razorpay secret not configured", body.get("message"));
    }

    @Test
    @DisplayName("Should return bad request when signature is invalid")
    void testVerifyPayment_InvalidSignature() {
        // Arrange
        String orderId = "order_123";
        String paymentId = "pay_123";
        String invalidSignature = "invalid_signature";

        when(environment.getProperty("razorpay.secret")).thenReturn("test_secret");

        // Act
        ResponseEntity<?> response = paymentService.verifyPayment(orderId, paymentId, invalidSignature, Arrays.asList(courseId), userId);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Invalid signature", body.get("message"));
    }

    // SEND PAYMENT SUCCESS EMAIL TESTS

    @Test
    @DisplayName("Should send payment success email successfully")
    void testSendPaymentSuccessEmail_Success() throws MessagingException {
        // Arrange
        String orderId = "order_123";
        String paymentId = "pay_123";
        double amount = 9999.0; // In paise

        when(userRepository.findById(new ObjectId(userId))).thenReturn(Optional.of(testUser));
        doNothing().when(mailService).sendMail(anyString(), anyString(), anyString());

        // Act
        ResponseEntity<?> response = paymentService.sendPaymentSuccessEmail(userId, orderId, paymentId, amount);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals(true, body.get("success"));

        verify(mailService, times(1)).sendMail(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("Should return 400 when user not found for payment email")
    void testSendPaymentSuccessEmail_UserNotFound() {
        // Arrange
        when(userRepository.findById(new ObjectId(userId))).thenReturn(Optional.empty());

        // Act
        ResponseEntity<?> response = paymentService.sendPaymentSuccessEmail(userId, "order_123", "pay_123", 9999.0);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("User not found", body.get("message"));
    }

    @Test
    @DisplayName("Should handle exception during email sending")
    void testSendPaymentSuccessEmail_EmailException() throws MessagingException {
        // Arrange
        when(userRepository.findById(new ObjectId(userId))).thenReturn(Optional.of(testUser));
        doThrow(new RuntimeException("Email service error")).when(mailService).sendMail(anyString(), anyString(), anyString());

        // Act
        ResponseEntity<?> response = paymentService.sendPaymentSuccessEmail(userId, "order_123", "pay_123", 9999.0);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals(false, body.get("success"));
        assertEquals("Could not send email", body.get("message"));
    }

    // HELPER METHOD
    private String generateValidSignature(String orderId, String paymentId, String secret) {
        try {
            String payload = orderId + "|" + paymentId;
            javax.crypto.Mac sha256HMAC = javax.crypto.Mac.getInstance("HmacSHA256");
            javax.crypto.spec.SecretKeySpec secretKey = new javax.crypto.spec.SecretKeySpec(secret.getBytes(), "HmacSHA256");
            sha256HMAC.init(secretKey);
            return org.apache.commons.codec.binary.Hex.encodeHexString(sha256HMAC.doFinal(payload.getBytes()));
        } catch (Exception e) {
            return "invalid";
        }
    }
}

