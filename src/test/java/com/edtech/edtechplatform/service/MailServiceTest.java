package com.edtech.edtechplatform.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit Tests for MailService
 *
 * Tests email sending functionality with proper mocking of JavaMailSender
 */
@ExtendWith(MockitoExtension.class)
class MailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @Mock
    private MimeMessage mimeMessage;

    @InjectMocks
    private MailService mailService;

    private static final String FROM_EMAIL = "noreply@studynotion.com";

    @BeforeEach
    void setUp() {
        // Set the 'from' field value using reflection since it's injected via @Value
        ReflectionTestUtils.setField(mailService, "from", FROM_EMAIL);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
    }

    @Test
    @DisplayName("Should send OTP email successfully")
    void testSendOtp_Success() throws MessagingException {
        // Arrange
        String toEmail = "test@example.com";
        String otp = "123456";

        // Act
        mailService.sendOtp(toEmail, otp);

        // Assert
        verify(mailSender, times(1)).createMimeMessage();
        verify(mailSender, times(1)).send(any(MimeMessage.class));
    }

    @Test
    @DisplayName("Should throw RuntimeException when OTP email sending fails")
    void testSendOtp_MessagingException() {
        // Arrange
        String toEmail = "test@example.com";
        String otp = "123456";
        doThrow(new RuntimeException("Failed to send email")).when(mailSender).send(any(MimeMessage.class));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            mailService.sendOtp(toEmail, otp);
        });

        assertNotNull(exception.getMessage());
        assertTrue(exception.getMessage().contains("Failed to send OTP email") ||
                   exception.getMessage().contains("Failed to send email"));
        verify(mailSender, times(1)).createMimeMessage();
    }

    @Test
    @DisplayName("Should send mail with correct parameters")
    void testSendMail_Success() throws MessagingException {
        // Arrange
        String to = "recipient@example.com";
        String subject = "Test Subject";
        String htmlBody = "<html><body><h1>Test Email</h1></body></html>";

        // Act
        mailService.sendMail(to, subject, htmlBody);

        // Assert
        verify(mailSender, times(1)).createMimeMessage();
        verify(mailSender, times(1)).send(mimeMessage);
    }

    @Test
    @DisplayName("Should throw MessagingException when mail sending fails")
    void testSendMail_MessagingException() {
        // Arrange
        String to = "recipient@example.com";
        String subject = "Test Subject";
        String htmlBody = "<html><body>Test</body></html>";
        doThrow(new RuntimeException("SMTP error")).when(mailSender).send(any(MimeMessage.class));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            mailService.sendMail(to, subject, htmlBody);
        });

        verify(mailSender, times(1)).createMimeMessage();
    }

    @Test
    @DisplayName("Should send email with HTML content")
    void testSendMail_HtmlContent() throws MessagingException {
        // Arrange
        String to = "user@example.com";
        String subject = "Welcome Email";
        String htmlBody = "<html><body><h1>Welcome!</h1><p>Thanks for signing up.</p></body></html>";

        // Act
        mailService.sendMail(to, subject, htmlBody);

        // Assert
        verify(mailSender, times(1)).createMimeMessage();
        verify(mailSender, times(1)).send(mimeMessage);
    }

    @Test
    @DisplayName("Should handle empty email address")
    void testSendMail_EmptyEmail() {
        // Arrange
        String to = "";
        String subject = "Test";
        String htmlBody = "<html><body>Test</body></html>";

        // Act & Assert - JavaMail will throw AddressException for empty email
        assertThrows(Exception.class, () -> {
            mailService.sendMail(to, subject, htmlBody);
        });
    }

    @Test
    @DisplayName("Should send OTP with 6 digits")
    void testSendOtp_SixDigitOtp() throws MessagingException {
        // Arrange
        String toEmail = "test@example.com";
        String otp = "999999";

        // Act
        mailService.sendOtp(toEmail, otp);

        // Assert
        verify(mailSender, times(1)).createMimeMessage();
        verify(mailSender, times(1)).send(any(MimeMessage.class));
    }

    @Test
    @DisplayName("Should send password reset email")
    void testSendMail_PasswordReset() throws MessagingException {
        // Arrange
        String to = "user@example.com";
        String subject = "Password Reset Request";
        String htmlBody = "<html><body><h1>Reset Your Password</h1><p>Click the link to reset</p></body></html>";

        // Act
        mailService.sendMail(to, subject, htmlBody);

        // Assert
        verify(mailSender, times(1)).createMimeMessage();
        verify(mailSender, times(1)).send(mimeMessage);
    }

    @Test
    @DisplayName("Should send payment success email")
    void testSendMail_PaymentSuccess() throws MessagingException {
        // Arrange
        String to = "customer@example.com";
        String subject = "Payment Successful";
        String htmlBody = "<html><body><h1>Payment Confirmed</h1><p>Thank you for your purchase</p></body></html>";

        // Act
        mailService.sendMail(to, subject, htmlBody);

        // Assert
        verify(mailSender, times(1)).createMimeMessage();
        verify(mailSender, times(1)).send(mimeMessage);
    }

    @Test
    @DisplayName("Should handle multiple email sends")
    void testSendMail_MultipleSends() throws MessagingException {
        // Arrange
        String to1 = "user1@example.com";
        String to2 = "user2@example.com";
        String subject = "Bulk Email";
        String htmlBody = "<html><body>Test</body></html>";

        // Act
        mailService.sendMail(to1, subject, htmlBody);
        mailService.sendMail(to2, subject, htmlBody);

        // Assert
        verify(mailSender, times(2)).createMimeMessage();
        verify(mailSender, times(2)).send(mimeMessage);
    }
}

