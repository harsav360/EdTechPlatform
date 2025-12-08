package com.edtech.edtechplatform.service;

import com.edtech.edtechplatform.utils.EmailTemplates;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class MailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:noreply@studynotion.com}")
    private String from;

    public void sendOtp(String email, String otp) {
        try {
            log.info("Preparing to send OTP email to: {}", email);
            String subject = "Verify Your Email - Edtech OTP";
            String htmlBody = EmailTemplates.buildOtpEmailTemplate(otp);
            sendMail(email, subject, htmlBody);
            log.info("OTP email sent successfully to: {}", email);
        } catch (MessagingException e) {
            log.error("Failed to send OTP email to: {}. Error: {}", email, e.getMessage(), e);
            throw new RuntimeException("Failed to send OTP email to: " + email, e);
        }
    }

    public void sendMail(String to, String subject, String htmlBody) throws MessagingException {
        log.debug("Creating MIME message for recipient: {}", to);
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);
        helper.setFrom(from);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(htmlBody, true);
        log.debug("Sending email to: {} with subject: {}", to, subject);
        mailSender.send(message);
        log.info("Email sent successfully to: {}", to);
    }

}
