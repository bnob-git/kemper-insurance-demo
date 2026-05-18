package com.kemper.insurance.service;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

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
    public void sendPolicyCreatedEmail_SendsEmailWithCorrectSubjectAndBody() {
        emailService.sendPolicyCreatedEmail("holder@test.com", "KP-000123", "John Doe");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage msg = captor.getValue();
        assertEquals("holder@test.com", msg.getTo()[0]);
        assertTrue(msg.getSubject().contains("KP-000123"));
        assertTrue(msg.getText().contains("John Doe"));
    }

    // --------------------------------------------------------
    // sendClaimReceivedEmail
    // --------------------------------------------------------

    @Test
    public void sendClaimReceivedEmail_SendsEmailWithClaimAndPolicyNumbers() {
        emailService.sendClaimReceivedEmail("holder@test.com", "CL-000456", "KP-000123");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage msg = captor.getValue();
        assertTrue(msg.getSubject().contains("CL-000456"));
        assertTrue(msg.getText().contains("KP-000123"));
    }

    // --------------------------------------------------------
    // sendClaimStatusUpdateEmail
    // --------------------------------------------------------

    @Test
    public void sendClaimStatusUpdateEmail_SendsEmailWithNewStatus() {
        emailService.sendClaimStatusUpdateEmail("holder@test.com", "CL-000456", "APPROVED");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage msg = captor.getValue();
        assertTrue(msg.getSubject().contains("CL-000456"));
        assertTrue(msg.getText().contains("APPROVED"));
    }

    // --------------------------------------------------------
    // sendPolicyExpiryReminderEmail
    // --------------------------------------------------------

    @Test
    public void sendPolicyExpiryReminderEmail_SendsEmailWithExpiryDate() {
        emailService.sendPolicyExpiryReminderEmail("holder@test.com", "KP-000123", "2025-01-01");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage msg = captor.getValue();
        assertTrue(msg.getSubject().contains("KP-000123"));
        assertTrue(msg.getText().contains("2025-01-01"));
    }

    // --------------------------------------------------------
    // Error handling
    // --------------------------------------------------------

    @Test
    public void sendEmail_WhenSendFails_DoesNotThrow() {
        doThrow(new RuntimeException("SMTP error")).when(mailSender).send(any(SimpleMailMessage.class));

        emailService.sendPolicyCreatedEmail("holder@test.com", "KP-000123", "John Doe");
        // No exception should propagate
    }
}
