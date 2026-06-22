package com.kemper.insurance.service;

import org.junit.Before;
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
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

/**
 * Unit tests for EmailService.
 */
@RunWith(MockitoJUnitRunner.class)
public class EmailServiceTest {

    @Mock
    private JavaMailSenderImpl mailSender;

    @InjectMocks
    private EmailService emailService;

    // --------------------------------------------------------
    // sendPolicyCreatedEmail
    // --------------------------------------------------------

    @Test
    public void sendPolicyCreatedEmail_SendsCorrectEmail() {
        emailService.sendPolicyCreatedEmail("customer@email.com", "KP-000001", "John Doe");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage message = captor.getValue();
        assertEquals("customer@email.com", message.getTo()[0]);
        assertTrue(message.getSubject().contains("KP-000001"));
        assertTrue(message.getText().contains("John Doe"));
        assertEquals("noreply@kemper-insurance.com", message.getFrom());
    }

    // --------------------------------------------------------
    // sendClaimReceivedEmail
    // --------------------------------------------------------

    @Test
    public void sendClaimReceivedEmail_SendsCorrectEmail() {
        emailService.sendClaimReceivedEmail("customer@email.com", "CL-000001", "KP-000001");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage message = captor.getValue();
        assertEquals("customer@email.com", message.getTo()[0]);
        assertTrue(message.getSubject().contains("CL-000001"));
        assertTrue(message.getText().contains("KP-000001"));
    }

    // --------------------------------------------------------
    // sendClaimStatusUpdateEmail
    // --------------------------------------------------------

    @Test
    public void sendClaimStatusUpdateEmail_SendsCorrectEmail() {
        emailService.sendClaimStatusUpdateEmail("customer@email.com", "CL-000002", "APPROVED");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage message = captor.getValue();
        assertEquals("customer@email.com", message.getTo()[0]);
        assertTrue(message.getSubject().contains("CL-000002"));
        assertTrue(message.getText().contains("APPROVED"));
    }

    // --------------------------------------------------------
    // sendPolicyExpiryReminderEmail
    // --------------------------------------------------------

    @Test
    public void sendPolicyExpiryReminderEmail_SendsCorrectEmail() {
        emailService.sendPolicyExpiryReminderEmail("customer@email.com", "KP-000005", "2024-07-01");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage message = captor.getValue();
        assertEquals("customer@email.com", message.getTo()[0]);
        assertTrue(message.getSubject().contains("KP-000005"));
        assertTrue(message.getText().contains("2024-07-01"));
    }

    // --------------------------------------------------------
    // Error handling - email send failure
    // --------------------------------------------------------

    @Test
    public void sendEmail_WhenMailSenderThrows_DoesNotPropagate() {
        doThrow(new MailSendException("SMTP unavailable"))
            .when(mailSender).send(any(SimpleMailMessage.class));

        // Should not throw - the exception is caught and logged
        emailService.sendPolicyCreatedEmail("customer@email.com", "KP-000001", "John Doe");
    }
}
