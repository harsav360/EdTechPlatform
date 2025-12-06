package com.edtech.edtechplatform.service;

import com.edtech.edtechplatform.utils.EmailTemplates;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:noreply@studynotion.com}")
    private String from;

    public void sendOtp(String email, String otp) {
        try {
            String subject = "Verify Your Email - StudyNotion OTP";
            String htmlBody = EmailTemplates.buildOtpEmailTemplate(otp);
            sendMail(email, subject, htmlBody);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send OTP email to: " + email, e);
        }
    }

    public void sendMail(String to, String subject, String htmlBody) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);
        helper.setFrom(from);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(htmlBody, true);
        mailSender.send(message);
    }

}
