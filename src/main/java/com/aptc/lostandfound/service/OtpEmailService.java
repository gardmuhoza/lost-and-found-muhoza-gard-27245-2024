/*
 * Author: Gard Rwanda Muhozi
 */
package com.aptc.lostandfound.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Sends account OTPs through Brevo's SMTP relay. */
@Service
public class OtpEmailService {

    private static final Logger logger = LoggerFactory.getLogger(OtpEmailService.class);

    private final JavaMailSender mailSender;

    @Value("${spring.mail.password:}")
    private String smtpPassword;

    @Value("${app.mail.from:}")
    private String fromAddress;

    public OtpEmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendVerificationCode(String recipient, String code) {
        send(recipient, code, "Lost and Found account verification", "account verification");
    }

    public void sendLoginCode(String recipient, String code) {
        send(recipient, code, "Your Lost and Found sign-in code", "sign-in");
    }

    private void send(String recipient, String code, String subject, String purpose) {
        if (fromAddress == null || fromAddress.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Email delivery is not configured. Set the Brevo sender address.");
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(recipient);
        message.setSubject(subject);
        message.setText("Your " + purpose + " code is " + code
                + ". It expires in 15 minutes. If you did not request this code, ignore this email.");

        try {
            mailSender.send(message);
        } catch (MailException exception) {
            Throwable cause = exception;
            while (cause.getCause() != null && cause.getCause() != cause) {
                cause = cause.getCause();
            }
            String diagnostic = cause.getMessage() == null ? "no provider message" : cause.getMessage();
            if (smtpPassword != null && !smtpPassword.isBlank()) {
                diagnostic = diagnostic.replace(smtpPassword, "[redacted]");
            }
            logger.warn("Brevo SMTP delivery failed ({}): {}", cause.getClass().getSimpleName(), diagnostic);

            // Keep credentials, recipient addresses, and provider internals out of API responses.
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "The email provider could not send the OTP. Check the Brevo SMTP login, key, and verified sender.");
        }
    }
}
