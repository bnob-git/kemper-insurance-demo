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
    public void sendPolicyCreatedEmail_ComposesAndSendsCorrectMessage() {
        emailService.sendPolicyCreatedEmail("customer@test.com", "KP-000001", "John Doe");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage msg = captor.getValue();
        assertEquals("customer@test.com", msg.getTo()[0]);
        assertTrue(msg.getSubject().contains("KP-000001"));
        assertTrue(msg.getText().contains("John Doe"));
        assertEquals("noreply@kemper-insurance.com", msg.getFrom());
    }

    // --------------------------------------------------------
    // sendClaimReceivedEmail
    // --------------------------------------------------------

    @Test
    public void sendClaimReceivedEmail_ComposesAndSendsCorrectMessage() {
        emailService.sendClaimReceivedEmail("customer@test.com", "CL-000001", "KP-000001");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage msg = captor.getValue();
        assertEquals("customer@test.com", msg.getTo()[0]);
        assertTrue(msg.getSubject().contains("CL-000001"));
        assertTrue(msg.getText().contains("KP-000001"));
    }

    // --------------------------------------------------------
    // sendClaimStatusUpdateEmail
    // --------------------------------------------------------

    @Test
    public void sendClaimStatusUpdateEmail_ComposesAndSendsCorrectMessage() {
        emailService.sendClaimStatusUpdateEmail("customer@test.com", "CL-000002", "APPROVED");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage msg = captor.getValue();
        assertTrue(msg.getSubject().contains("CL-000002"));
        assertTrue(msg.getText().contains("APPROVED"));
    }

    // --------------------------------------------------------
    // sendPolicyExpiryReminderEmail
    // --------------------------------------------------------

    @Test
    public void sendPolicyExpiryReminderEmail_ComposesAndSendsCorrectMessage() {
        emailService.sendPolicyExpiryReminderEmail("customer@test.com", "KP-000005", "2024-12-31");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage msg = captor.getValue();
        assertTrue(msg.getSubject().contains("KP-000005"));
        assertTrue(msg.getText().contains("2024-12-31"));
    }

    // --------------------------------------------------------
    // Error handling
    // --------------------------------------------------------

    @Test
    public void sendEmail_WhenMailSenderThrows_DoesNotPropagateException() {
        doThrow(new RuntimeException("SMTP error")).when(mailSender).send(any(SimpleMailMessage.class));

        // Should not throw
        emailService.sendPolicyCreatedEmail("fail@test.com", "KP-000001", "Name");
    }
}
