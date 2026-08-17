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
 * LEGACY: The service depends on the JavaMailSenderImpl implementation class rather
 * than the JavaMailSender interface, so the mock is of the concrete class.
 * Migration: Inject JavaMailSender and mock the interface.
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

    @Test
    public void testSendPolicyCreatedEmail() {
        emailService.sendPolicyCreatedEmail("holder@example.com", "KP-000123", "Alice Adams");

        SimpleMailMessage message = captureSentMessage();
        assertEquals(FROM_ADDRESS, message.getFrom());
        assertNotNull(message.getTo());
        assertEquals("holder@example.com", message.getTo()[0]);
        assertEquals("Your Kemper Insurance Policy KP-000123 is Active", message.getSubject());
        assertTrue(message.getText().contains("Alice Adams"));
        assertTrue(message.getText().contains("KP-000123"));
    }

    @Test
    public void testSendClaimReceivedEmail() {
        emailService.sendClaimReceivedEmail("holder@example.com", "CL-000045", "KP-000123");

        SimpleMailMessage message = captureSentMessage();
        assertEquals("Claim CL-000045 Received - Kemper Insurance", message.getSubject());
        assertTrue(message.getText().contains("CL-000045"));
        assertTrue(message.getText().contains("KP-000123"));
    }

    @Test
    public void testSendClaimStatusUpdateEmail() {
        emailService.sendClaimStatusUpdateEmail("holder@example.com", "CL-000045", "APPROVED");

        SimpleMailMessage message = captureSentMessage();
        assertEquals("Claim CL-000045 Status Update - Kemper Insurance", message.getSubject());
        assertTrue(message.getText().contains("APPROVED"));
    }

    @Test
    public void testSendPolicyExpiryReminderEmail() {
        emailService.sendPolicyExpiryReminderEmail("holder@example.com", "KP-000123", "2025-01-01");

        SimpleMailMessage message = captureSentMessage();
        assertEquals("Policy Renewal Reminder - KP-000123", message.getSubject());
        assertTrue(message.getText().contains("2025-01-01"));
    }

    /**
     * LEGACY: Send failures are swallowed and logged rather than propagated.
     */
    @Test
    public void testSendFailureIsSwallowed() {
        doThrow(new MailSendException("SMTP unavailable")).when(mailSender).send(any(SimpleMailMessage.class));

        emailService.sendPolicyCreatedEmail("holder@example.com", "KP-000123", "Alice Adams");

        verify(mailSender).send(any(SimpleMailMessage.class));
    }

    @Test
    public void testClaimStatusUpdateFailureIsSwallowed() {
        doThrow(new RuntimeException("boom")).when(mailSender).send(any(SimpleMailMessage.class));

        emailService.sendClaimStatusUpdateEmail("holder@example.com", "CL-000045", "DENIED");

        verify(mailSender).send(any(SimpleMailMessage.class));
    }
}
