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
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Unit tests for {@link EmailService}.
 *
 * The demo mailSender is not connected to a real SMTP server, so these tests
 * mock {@link JavaMailSenderImpl} and assert the composed {@link SimpleMailMessage}.
 *
 * LEGACY: JUnit 4 + Mockito. Migration: JUnit 5 (Jupiter).
 */
@RunWith(MockitoJUnitRunner.class)
public class EmailServiceTest {

    @Mock
    private JavaMailSenderImpl mailSender;

    @InjectMocks
    private EmailService emailService;

    private static final String FROM = "noreply@kemper-insurance.com";

    @Test
    public void sendPolicyCreatedEmail_SendsMessageWithPolicyDetails() {
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        emailService.sendPolicyCreatedEmail("holder@email.com", "KP-000001", "Sarah Johnson");

        SimpleMailMessage sent = captureSentMessage();
        assertEquals(FROM, sent.getFrom());
        assertNotNull(sent.getTo());
        assertEquals("holder@email.com", sent.getTo()[0]);
        assertTrue(sent.getSubject().contains("KP-000001"));
        assertTrue(sent.getText().contains("Sarah Johnson"));
        assertTrue(sent.getText().contains("KP-000001"));
    }

    @Test
    public void sendClaimReceivedEmail_SendsMessageWithClaimAndPolicy() {
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        emailService.sendClaimReceivedEmail("holder@email.com", "CL-000001", "KP-000001");

        SimpleMailMessage sent = captureSentMessage();
        assertTrue(sent.getSubject().contains("CL-000001"));
        assertTrue(sent.getText().contains("CL-000001"));
        assertTrue(sent.getText().contains("KP-000001"));
    }

    @Test
    public void sendClaimStatusUpdateEmail_SendsMessageWithNewStatus() {
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        emailService.sendClaimStatusUpdateEmail("holder@email.com", "CL-000001", "APPROVED");

        SimpleMailMessage sent = captureSentMessage();
        assertTrue(sent.getSubject().contains("CL-000001"));
        assertTrue(sent.getText().contains("APPROVED"));
    }

    @Test
    public void sendPolicyExpiryReminderEmail_SendsMessageWithExpiryDate() {
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        emailService.sendPolicyExpiryReminderEmail("holder@email.com", "KP-000001", "2025-01-01");

        SimpleMailMessage sent = captureSentMessage();
        assertTrue(sent.getSubject().contains("KP-000001"));
        assertTrue(sent.getText().contains("2025-01-01"));
    }

    @Test
    public void sendEmail_WhenMailSenderThrows_SwallowsExceptionAndDoesNotPropagate() {
        // LEGACY: send failures are caught and logged, never propagated.
        doThrow(new MailSendException("SMTP unreachable"))
            .when(mailSender).send(any(SimpleMailMessage.class));

        // Should NOT throw
        emailService.sendPolicyCreatedEmail("holder@email.com", "KP-000001", "Sarah Johnson");

        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }

    private SimpleMailMessage captureSentMessage() {
        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender, times(1)).send(captor.capture());
        return captor.getValue();
    }
}
