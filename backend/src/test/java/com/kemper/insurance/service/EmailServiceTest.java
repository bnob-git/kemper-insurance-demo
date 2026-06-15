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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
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
    public void sendPolicyCreatedEmail_SendsCorrectMessage() {
        emailService.sendPolicyCreatedEmail("user@test.com", "KP-000001", "Jane Doe");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage msg = captor.getValue();
        assertEquals("user@test.com", msg.getTo()[0]);
        assertTrue(msg.getSubject().contains("KP-000001"));
        assertTrue(msg.getText().contains("Jane Doe"));
        assertEquals("noreply@kemper-insurance.com", msg.getFrom());
    }

    // --------------------------------------------------------
    // sendClaimReceivedEmail
    // --------------------------------------------------------

    @Test
    public void sendClaimReceivedEmail_SendsCorrectMessage() {
        emailService.sendClaimReceivedEmail("user@test.com", "CL-000001", "KP-000001");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage msg = captor.getValue();
        assertEquals("user@test.com", msg.getTo()[0]);
        assertTrue(msg.getSubject().contains("CL-000001"));
        assertTrue(msg.getText().contains("KP-000001"));
    }

    // --------------------------------------------------------
    // sendClaimStatusUpdateEmail
    // --------------------------------------------------------

    @Test
    public void sendClaimStatusUpdateEmail_SendsCorrectMessage() {
        emailService.sendClaimStatusUpdateEmail("user@test.com", "CL-000001", "APPROVED");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage msg = captor.getValue();
        assertTrue(msg.getSubject().contains("CL-000001"));
        assertTrue(msg.getText().contains("APPROVED"));
    }

    // --------------------------------------------------------
    // sendPolicyExpiryReminderEmail
    // --------------------------------------------------------

    @Test
    public void sendPolicyExpiryReminderEmail_SendsCorrectMessage() {
        emailService.sendPolicyExpiryReminderEmail("user@test.com", "KP-000001", "2024-12-31");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage msg = captor.getValue();
        assertTrue(msg.getSubject().contains("KP-000001"));
        assertTrue(msg.getText().contains("2024-12-31"));
    }

    // --------------------------------------------------------
    // Exception handling
    // --------------------------------------------------------

    @Test
    public void sendEmail_WhenMailSenderThrows_DoesNotPropagate() {
        doThrow(new RuntimeException("SMTP connection failed"))
            .when(mailSender).send(any(SimpleMailMessage.class));

        // Should not throw — exception is caught and logged
        emailService.sendPolicyCreatedEmail("user@test.com", "KP-000001", "Jane Doe");
    }
}
