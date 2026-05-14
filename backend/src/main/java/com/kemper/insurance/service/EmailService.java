package com.kemper.insurance.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Service;

/**
 * Placeholder email notification service.
 *
 * LEGACY patterns:
 *   - Field @Autowired
 *   - Log4j 1.x
 *   - Direct use of JavaMailSenderImpl (not the JavaMailSender interface)
 *   - Hardcoded sender address
 *   - No async execution (@Async) — email sending blocks the request thread
 *
 * Migration:
 *   - Constructor injection
 *   - SLF4J logger
 *   - Spring Boot's MailSenderAutoConfiguration and spring.mail.* properties
 *   - @Async + @EnableAsync to avoid blocking the calling thread
 *   - Consider a proper transactional outbox pattern for reliability
 */
@Service
public class EmailService {

    // LEGACY: Log4j 1.x
    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    // LEGACY: Field injection; also injecting implementation class rather than interface
    @Autowired
    private JavaMailSenderImpl mailSender;

    // LEGACY: Hardcoded sender — should be @Value("${mail.from}")
    private static final String FROM_ADDRESS = "noreply@kemper-insurance.com";

    /**
     * Send a policy creation confirmation email.
     *
     * NOTE: In this demo the mailSender is configured to a non-existent SMTP server,
     * so all sends are logged but not actually delivered. This is intentional —
     * it demonstrates the legacy pattern without requiring a real SMTP server.
     */
    public void sendPolicyCreatedEmail(String toEmail, String policyNumber, String holderName) {
        logger.info("Sending policy created email to: " + toEmail);
        String subject = "Your Kemper Insurance Policy " + policyNumber + " is Active";
        String body = "Dear " + holderName + ",\n\n"
            + "Thank you for choosing Kemper Insurance.\n"
            + "Your policy " + policyNumber + " has been created.\n\n"
            + "Please log in to the portal to view your policy details.\n\n"
            + "Kemper Insurance Team";
        sendEmail(toEmail, subject, body);
    }

    /**
     * Send a claim received confirmation email.
     */
    public void sendClaimReceivedEmail(String toEmail, String claimNumber, String policyNumber) {
        logger.info("Sending claim received email to: " + toEmail);
        String subject = "Claim " + claimNumber + " Received - Kemper Insurance";
        String body = "Your claim " + claimNumber + " against policy " + policyNumber
            + " has been received and is under review.\n\n"
            + "An adjuster will be in touch within 2 business days.\n\n"
            + "Kemper Insurance Claims Department";
        sendEmail(toEmail, subject, body);
    }

    /**
     * Send a claim status update email.
     */
    public void sendClaimStatusUpdateEmail(String toEmail, String claimNumber, String newStatus) {
        logger.info("Sending claim status update email to: " + toEmail + " status=" + newStatus);
        String subject = "Claim " + claimNumber + " Status Update - Kemper Insurance";
        String body = "Your claim " + claimNumber + " has been updated to status: " + newStatus + ".\n\n"
            + "Please log in to the portal for details.\n\nKemper Insurance";
        sendEmail(toEmail, subject, body);
    }

    /**
     * Send a policy expiry reminder email.
     */
    public void sendPolicyExpiryReminderEmail(String toEmail, String policyNumber, String expiryDate) {
        logger.info("Sending expiry reminder to: " + toEmail);
        String subject = "Policy Renewal Reminder - " + policyNumber;
        String body = "Your policy " + policyNumber + " expires on " + expiryDate + ".\n"
            + "Please contact your agent to renew.\n\nKemper Insurance";
        sendEmail(toEmail, subject, body);
    }

    // --------------------------------------------------------
    // Internal helper
    // --------------------------------------------------------

    /**
     * LEGACY: Synchronous send — blocks the calling thread.
     * LEGACY: Exception is caught and logged rather than propagated or queued for retry.
     * Migration: Use @Async, or better, publish a domain event and handle
     * email sending in an @EventListener (or a messaging queue).
     */
    private void sendEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(FROM_ADDRESS);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            logger.info("Email sent to: " + to + " | Subject: " + subject);
        } catch (Exception e) {
            // LEGACY: Swallowed exception — email failure silently ignored
            logger.error("Failed to send email to " + to + ": " + e.getMessage());
        }
    }
}
