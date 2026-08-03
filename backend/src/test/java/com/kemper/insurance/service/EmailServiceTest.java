package com.kemper.insurance.service;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

/**
 * Unit tests for EmailService.
 *
 * The mail sender is mocked, so no SMTP server is required and the tests stay
 * deterministic. Each assertion inspects the SimpleMailMessage handed to the sender.
 *
 * LEGACY: JUnit 4 + Mockito runner; the service depends on JavaMailSenderImpl
 * (implementation, not the JavaMailSender interface) and swallows send failures.
 * Migration: JUnit 5, JavaMailSender interface, @Async sends.
 */
@RunWith(MockitoJUnitRunner.class)
public class EmailServiceTest {

    private static final String FROM_ADDRESS = "noreply@kemper-insurance.com";

    @Mock
    private JavaMailSenderImpl mailSender;

    @InjectMocks
    private EmailService emailService;

    private SimpleMailMessage captureSentMessage() {
        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());
        return captor.getValue();
    }

    // --------------------------------------------------------
    // sendPolicyCreatedEmail
    // --------------------------------------------------------

    @Test
    public void sendPolicyCreatedEmail_SendsMessageWithPolicyDetails() {
        emailService.sendPolicyCreatedEmail("sarah.johnson@email.com", "KP-000001", "Sarah Johnson");

        SimpleMailMessage message = captureSentMessage();
        assertEquals(FROM_ADDRESS, message.getFrom());
        assertNotNull(message.getTo());
        assertEquals(1, message.getTo().length);
        assertEquals("sarah.johnson@email.com", message.getTo()[0]);
        assertEquals("Your Kemper Insurance Policy KP-000001 is Active", message.getSubject());
        assertTrue(message.getText().contains("Dear Sarah Johnson,"));
        assertTrue(message.getText().contains("Your policy KP-000001 has been created."));
    }

    // --------------------------------------------------------
    // sendClaimReceivedEmail
    // --------------------------------------------------------

    @Test
    public void sendClaimReceivedEmail_SendsMessageWithClaimAndPolicyNumbers() {
        emailService.sendClaimReceivedEmail("sarah.johnson@email.com", "CL-000005", "KP-000001");

        SimpleMailMessage message = captureSentMessage();
        assertEquals(FROM_ADDRESS, message.getFrom());
        assertEquals("Claim CL-000005 Received - Kemper Insurance", message.getSubject());
        assertTrue(message.getText().contains("CL-000005"));
        assertTrue(message.getText().contains("KP-000001"));
        assertTrue(message.getText().contains("2 business days"));
    }

    // --------------------------------------------------------
    // sendClaimStatusUpdateEmail
    // --------------------------------------------------------

    @Test
    public void sendClaimStatusUpdateEmail_SendsMessageWithNewStatus() {
        emailService.sendClaimStatusUpdateEmail("sarah.johnson@email.com", "CL-000005", "APPROVED");

        SimpleMailMessage message = captureSentMessage();
        assertEquals("Claim CL-000005 Status Update - Kemper Insurance", message.getSubject());
        assertTrue(message.getText().contains("updated to status: APPROVED"));
    }

    // --------------------------------------------------------
    // sendPolicyExpiryReminderEmail
    // --------------------------------------------------------

    @Test
    public void sendPolicyExpiryReminderEmail_SendsMessageWithExpiryDate() {
        emailService.sendPolicyExpiryReminderEmail("sarah.johnson@email.com", "KP-000001", "2024-07-01");

        SimpleMailMessage message = captureSentMessage();
        assertEquals("Policy Renewal Reminder - KP-000001", message.getSubject());
        assertTrue(message.getText().contains("expires on 2024-07-01"));
    }

    // --------------------------------------------------------
    // Failure handling
    // --------------------------------------------------------

    @Test
    public void sendPolicyCreatedEmail_WhenSenderFails_DoesNotPropagate() {
        doThrow(new MailSendException("SMTP host unreachable"))
            .when(mailSender).send(any(SimpleMailMessage.class));

        emailService.sendPolicyCreatedEmail("sarah.johnson@email.com", "KP-000001", "Sarah Johnson");

        verify(mailSender).send(any(SimpleMailMessage.class));
    }

    @Test
    public void sendClaimStatusUpdateEmail_WhenSenderFails_DoesNotPropagate() {
        doThrow(new MailSendException("SMTP host unreachable"))
            .when(mailSender).send(any(SimpleMailMessage.class));

        emailService.sendClaimStatusUpdateEmail("sarah.johnson@email.com", "CL-000005", "DENIED");

        verify(mailSender).send(any(SimpleMailMessage.class));
    }

    @Test
    public void sendPolicyExpiryReminderEmail_WithNullRecipient_DoesNotPropagate() {
        emailService.sendPolicyExpiryReminderEmail(null, "KP-000001", "2024-07-01");

        verify(mailSender).send(any(SimpleMailMessage.class));
    }
}
