package com.kemper.insurance.service;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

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
    public void sendPolicyCreatedEmail_Success_SendsCorrectMessage() {
        emailService.sendPolicyCreatedEmail("customer@email.com", "KP-000001", "John Doe");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage msg = captor.getValue();
        assertEquals("noreply@kemper-insurance.com", msg.getFrom());
        assertArrayEquals(new String[]{"customer@email.com"}, msg.getTo());
        assertTrue(msg.getSubject().contains("KP-000001"));
        assertTrue(msg.getText().contains("John Doe"));
    }

    @Test
    public void sendPolicyCreatedEmail_MailerThrows_DoesNotPropagate() {
        doThrow(new RuntimeException("SMTP error")).when(mailSender).send(any(SimpleMailMessage.class));

        emailService.sendPolicyCreatedEmail("test@email.com", "KP-000002", "Jane");
        // no exception expected — silently caught
    }

    // --------------------------------------------------------
    // sendClaimReceivedEmail
    // --------------------------------------------------------

    @Test
    public void sendClaimReceivedEmail_Success_SendsCorrectMessage() {
        emailService.sendClaimReceivedEmail("customer@email.com", "CL-000001", "KP-000001");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage msg = captor.getValue();
        assertTrue(msg.getSubject().contains("CL-000001"));
        assertTrue(msg.getText().contains("KP-000001"));
    }

    @Test
    public void sendClaimReceivedEmail_MailerThrows_DoesNotPropagate() {
        doThrow(new RuntimeException("SMTP error")).when(mailSender).send(any(SimpleMailMessage.class));

        emailService.sendClaimReceivedEmail("test@email.com", "CL-000002", "KP-000002");
    }

    // --------------------------------------------------------
    // sendClaimStatusUpdateEmail
    // --------------------------------------------------------

    @Test
    public void sendClaimStatusUpdateEmail_Success_SendsCorrectMessage() {
        emailService.sendClaimStatusUpdateEmail("customer@email.com", "CL-000001", "APPROVED");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage msg = captor.getValue();
        assertTrue(msg.getSubject().contains("CL-000001"));
        assertTrue(msg.getText().contains("APPROVED"));
    }

    @Test
    public void sendClaimStatusUpdateEmail_MailerThrows_DoesNotPropagate() {
        doThrow(new RuntimeException("SMTP error")).when(mailSender).send(any(SimpleMailMessage.class));

        emailService.sendClaimStatusUpdateEmail("test@email.com", "CL-000003", "DENIED");
    }

    // --------------------------------------------------------
    // sendPolicyExpiryReminderEmail
    // --------------------------------------------------------

    @Test
    public void sendPolicyExpiryReminderEmail_Success_SendsCorrectMessage() {
        emailService.sendPolicyExpiryReminderEmail("customer@email.com", "KP-000001", "2024-07-01");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage msg = captor.getValue();
        assertTrue(msg.getSubject().contains("KP-000001"));
        assertTrue(msg.getText().contains("2024-07-01"));
    }

    @Test
    public void sendPolicyExpiryReminderEmail_MailerThrows_DoesNotPropagate() {
        doThrow(new RuntimeException("SMTP error")).when(mailSender).send(any(SimpleMailMessage.class));

        emailService.sendPolicyExpiryReminderEmail("test@email.com", "KP-000003", "2025-01-01");
    }
}
