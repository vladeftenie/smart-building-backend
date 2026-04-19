package com.smartbuilding.service;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);
    private final JavaMailSender mailSender;

    @Async
    public void sendAlertNotification(String toEmail, String userName, String alertMessage, String severity, String deviceName) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("noreply@smartbuilding.com");
            message.setTo(toEmail);
            message.setSubject("[Smart Building] Alert: " + severity + " - " + deviceName);
            message.setText(String.format(
                    "Hello %s,\n\n" +
                    "A new alert has been created:\n\n" +
                    "Device: %s\n" +
                    "Severity: %s\n" +
                    "Message: %s\n\n" +
                    "Please check the Smart Building platform for more details.\n\n" +
                    "Best regards,\n" +
                    "Smart Building System",
                    userName, deviceName, severity, alertMessage
            ));
            mailSender.send(message);
            logger.info("Alert email sent to {}", toEmail);
        } catch (Exception e) {
            logger.error("Failed to send alert email to {}: {}", toEmail, e.getMessage());
        }
    }
}
