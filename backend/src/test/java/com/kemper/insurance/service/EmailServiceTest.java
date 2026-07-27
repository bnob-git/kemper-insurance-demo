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
 * The mail sender is mocked, so nothing is actually delivered — the tests assert
 * on the composed SimpleMailMessage.
 *
 * LEGACY: JUnit 4 + JavaMailSenderImpl (implementation class, not the interface).
 * Migration: JUnit 5 + JavaMailSender interface + @Async sending.
 */
@RunWith(MockitoJUnitRunner.class)
public class EmailServiceTest {

    private static final String FROM_ADDRESS = "noreply@kemper-insurance.com";

    @Mock
    private JavaMailSenderImpl mailSender;

    @InjectMocks
    private EmailService emailService;

    @Test
    public void sendPolicyCreatedEmail_ComposesExpectedMessage() {
        emailService.sendPolicyCreatedEmail("holder@example.com", "KP-000123", "Alice Nguyen");

        SimpleMailMessage message = captureSentMessage();
        assertEquals(FROM_ADDRESS, message.getFrom());
        assertNotNull(message.getTo());
        assertEquals("holder@example.com", message.getTo()[0]);
        assertEquals("Your Kemper Insurance Policy KP-000123 is Active", message.getSubject());
        assertTrue(message.getText().contains("Dear Alice Nguyen,"));
        assertTrue(message.getText().contains("KP-000123"));
    }

    @Test
    public void sendClaimReceivedEmail_ComposesExpectedMessage() {
        emailService.sendClaimReceivedEmail("holder@example.com", "CL-000042", "KP-000123");

        SimpleMailMessage message = captureSentMessage();
        assertEquals("Claim CL-000042 Received - Kemper Insurance", message.getSubject());
        assertTrue(message.getText().contains("CL-000042"));
        assertTrue(message.getText().contains("KP-000123"));
    }

    @Test
    public void sendClaimStatusUpdateEmail_IncludesNewStatus() {
        emailService.sendClaimStatusUpdateEmail("holder@example.com", "CL-000042", "APPROVED");

        SimpleMailMessage message = captureSentMessage();
        assertEquals("Claim CL-000042 Status Update - Kemper Insurance", message.getSubject());
        assertTrue(message.getText().contains("APPROVED"));
    }

    @Test
    public void sendPolicyExpiryReminderEmail_IncludesExpiryDate() {
        emailService.sendPolicyExpiryReminderEmail("holder@example.com", "KP-000123", "2024-12-31");

        SimpleMailMessage message = captureSentMessage();
        assertEquals("Policy Renewal Reminder - KP-000123", message.getSubject());
        assertTrue(message.getText().contains("2024-12-31"));
    }

    @Test
    public void sendEmail_WhenMailSenderThrows_SwallowsExceptionSoCallerIsUnaffected() {
        doThrow(new MailSendException("SMTP server unreachable"))
            .when(mailSender).send(any(SimpleMailMessage.class));

        // LEGACY: failures are logged and swallowed — no exception should escape.
        emailService.sendPolicyCreatedEmail("holder@example.com", "KP-000123", "Alice Nguyen");

        verify(mailSender).send(any(SimpleMailMessage.class));
    }

    private SimpleMailMessage captureSentMessage() {
        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());
        return captor.getValue();
    }
}
