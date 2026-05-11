package com.kemper.insurance.service;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Unit tests for {@link EmailService}.
 *
 * Verifies that each public send method composes a SimpleMailMessage with the
 * correct subject and to/from addresses, and that send failures are swallowed.
 *
 * LEGACY: JUnit 4 + Mockito @InjectMocks.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class EmailServiceTest {

    @Mock
    private JavaMailSenderImpl mailSender;

    @InjectMocks
    private EmailService emailService;

    private static final String FROM = "noreply@kemper-insurance.com";

    private ArgumentCaptor<SimpleMailMessage> captor;

    @Before
    public void setUp() {
        captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
    }

    // --------------------------------------------------------
    // sendPolicyCreatedEmail
    // --------------------------------------------------------

    @Test
    public void sendPolicyCreatedEmail_ComposesAndSends() {
        emailService.sendPolicyCreatedEmail(
            "customer@example.com", "KP-000001", "Sarah Johnson");

        verify(mailSender, times(1)).send(captor.capture());
        SimpleMailMessage msg = captor.getValue();

        assertEquals(FROM, msg.getFrom());
        assertNotNull(msg.getTo());
        assertEquals(1, msg.getTo().length);
        assertEquals("customer@example.com", msg.getTo()[0]);
        assertTrue(msg.getSubject().contains("KP-000001"));
        assertTrue(msg.getSubject().contains("Active"));
        assertNotNull(msg.getText());
        assertTrue(msg.getText().contains("Sarah Johnson"));
        assertTrue(msg.getText().contains("KP-000001"));
    }

    // --------------------------------------------------------
    // sendClaimReceivedEmail
    // --------------------------------------------------------

    @Test
    public void sendClaimReceivedEmail_ComposesAndSends() {
        emailService.sendClaimReceivedEmail(
            "customer@example.com", "CL-000001", "KP-000001");

        verify(mailSender, times(1)).send(captor.capture());
        SimpleMailMessage msg = captor.getValue();

        assertTrue(msg.getSubject().contains("CL-000001"));
        assertTrue(msg.getSubject().contains("Received"));
        assertTrue(msg.getText().contains("CL-000001"));
        assertTrue(msg.getText().contains("KP-000001"));
    }

    // --------------------------------------------------------
    // sendClaimStatusUpdateEmail
    // --------------------------------------------------------

    @Test
    public void sendClaimStatusUpdateEmail_IncludesNewStatus() {
        emailService.sendClaimStatusUpdateEmail(
            "customer@example.com", "CL-000002", "APPROVED");

        verify(mailSender, times(1)).send(captor.capture());
        SimpleMailMessage msg = captor.getValue();

        assertTrue(msg.getSubject().contains("CL-000002"));
        assertTrue(msg.getText().contains("APPROVED"));
        assertTrue(msg.getText().contains("CL-000002"));
    }

    // --------------------------------------------------------
    // sendPolicyExpiryReminderEmail
    // --------------------------------------------------------

    @Test
    public void sendPolicyExpiryReminderEmail_IncludesExpiryDate() {
        emailService.sendPolicyExpiryReminderEmail(
            "customer@example.com", "KP-000003", "2025-01-31");

        verify(mailSender, times(1)).send(captor.capture());
        SimpleMailMessage msg = captor.getValue();

        assertTrue(msg.getSubject().contains("KP-000003"));
        assertTrue(msg.getSubject().contains("Reminder"));
        assertTrue(msg.getText().contains("2025-01-31"));
    }

    // --------------------------------------------------------
    // Failure handling — send exceptions are swallowed
    // --------------------------------------------------------

    @Test
    public void sendPolicyCreatedEmail_WhenSenderFails_DoesNotPropagate() {
        doThrow(new SimulatedMailException("smtp down"))
            .when(mailSender).send(any(SimpleMailMessage.class));

        // No exception expected
        emailService.sendPolicyCreatedEmail("x@y.com", "KP-1", "Name");

        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }

    private static SimpleMailMessage any(@SuppressWarnings("unused") Class<SimpleMailMessage> cls) {
        return org.mockito.ArgumentMatchers.any(SimpleMailMessage.class);
    }

    /** Test helper exception extending MailException (which is abstract). */
    private static class SimulatedMailException extends MailException {
        SimulatedMailException(String msg) { super(msg); }
    }
}
