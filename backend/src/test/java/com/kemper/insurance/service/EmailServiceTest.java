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
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Unit tests for EmailService.
 *
 * LEGACY: JUnit 4 — see PolicyServiceTest for JUnit 5 migration notes.
 * The service swallows send failures, so tests assert on the composed message
 * and on the fact that failures do not propagate to the caller.
 */
@RunWith(MockitoJUnitRunner.class)
public class EmailServiceTest {

    private static final String FROM_ADDRESS = "noreply@kemper-insurance.com";

    @Mock
    private JavaMailSenderImpl mailSender;

    @InjectMocks
    private EmailService emailService;

    // --------------------------------------------------------
    // sendPolicyCreatedEmail
    // --------------------------------------------------------

    @Test
    public void sendPolicyCreatedEmail_SendsMessageWithPolicyDetails() {
        emailService.sendPolicyCreatedEmail("sarah.johnson@email.com", "KP-000001", "Sarah Johnson");

        SimpleMailMessage message = captureSentMessage();
        assertEquals(FROM_ADDRESS, message.getFrom());
        assertNotNull(message.getTo());
        assertEquals("sarah.johnson@email.com", message.getTo()[0]);
        assertEquals("Your Kemper Insurance Policy KP-000001 is Active", message.getSubject());
        assertTrue(message.getText().contains("Dear Sarah Johnson"));
        assertTrue(message.getText().contains("KP-000001"));
    }

    // --------------------------------------------------------
    // sendClaimReceivedEmail
    // --------------------------------------------------------

    @Test
    public void sendClaimReceivedEmail_SendsMessageWithClaimAndPolicyNumbers() {
        emailService.sendClaimReceivedEmail("sarah.johnson@email.com", "CL-000001", "KP-000001");

        SimpleMailMessage message = captureSentMessage();
        assertEquals("Claim CL-000001 Received - Kemper Insurance", message.getSubject());
        assertTrue(message.getText().contains("CL-000001"));
        assertTrue(message.getText().contains("KP-000001"));
    }

    // --------------------------------------------------------
    // sendClaimStatusUpdateEmail
    // --------------------------------------------------------

    @Test
    public void sendClaimStatusUpdateEmail_SendsMessageWithNewStatus() {
        emailService.sendClaimStatusUpdateEmail("sarah.johnson@email.com", "CL-000001", "APPROVED");

        SimpleMailMessage message = captureSentMessage();
        assertEquals("Claim CL-000001 Status Update - Kemper Insurance", message.getSubject());
        assertTrue(message.getText().contains("APPROVED"));
    }

    // --------------------------------------------------------
    // sendPolicyExpiryReminderEmail
    // --------------------------------------------------------

    @Test
    public void sendPolicyExpiryReminderEmail_SendsMessageWithExpiryDate() {
        emailService.sendPolicyExpiryReminderEmail("sarah.johnson@email.com", "KP-000001", "2024-07-01");

        SimpleMailMessage message = captureSentMessage();
        assertEquals("Policy Renewal Reminder - KP-000001", message.getSubject());
        assertTrue(message.getText().contains("2024-07-01"));
    }

    // --------------------------------------------------------
    // Failure handling
    // --------------------------------------------------------

    @Test
    public void sendPolicyCreatedEmail_WhenSendFails_SwallowsException() {
        doThrow(new MailSendException("SMTP unreachable"))
            .when(mailSender).send(any(SimpleMailMessage.class));

        emailService.sendPolicyCreatedEmail("sarah.johnson@email.com", "KP-000001", "Sarah Johnson");

        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }

    // --------------------------------------------------------
    // Helpers
    // --------------------------------------------------------

    private SimpleMailMessage captureSentMessage() {
        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender, times(1)).send(captor.capture());
        return captor.getValue();
    }
}
