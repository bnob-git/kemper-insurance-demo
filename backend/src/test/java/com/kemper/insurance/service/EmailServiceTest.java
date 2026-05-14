package com.kemper.insurance.service;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class EmailServiceTest {

    @Mock
    private JavaMailSenderImpl mailSender;

    @InjectMocks
    private EmailService emailService;

    @Test
    public void sendPolicyCreatedEmail_callsMailSender() {
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        emailService.sendPolicyCreatedEmail("user@example.com", "KP-000001", "John Doe");

        verify(mailSender).send(any(SimpleMailMessage.class));
    }

    @Test
    public void sendClaimReceivedEmail_callsMailSender() {
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        emailService.sendClaimReceivedEmail("user@example.com", "CL-000001", "KP-000001");

        verify(mailSender).send(any(SimpleMailMessage.class));
    }

    @Test
    public void sendClaimStatusUpdateEmail_callsMailSender() {
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        emailService.sendClaimStatusUpdateEmail("user@example.com", "CL-000001", "APPROVED");

        verify(mailSender).send(any(SimpleMailMessage.class));
    }

    @Test
    public void sendPolicyExpiryReminderEmail_callsMailSender() {
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        emailService.sendPolicyExpiryReminderEmail("user@example.com", "KP-000001", "2025-01-01");

        verify(mailSender).send(any(SimpleMailMessage.class));
    }

    @Test
    public void sendEmail_exceptionHandled_gracefully() {
        doThrow(new RuntimeException("SMTP error")).when(mailSender).send(any(SimpleMailMessage.class));

        emailService.sendPolicyCreatedEmail("user@example.com", "KP-000001", "John Doe");

        verify(mailSender).send(any(SimpleMailMessage.class));
    }
}
